package com.example.data

import android.content.Context
import com.example.utils.LocationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class NearbyDoctor(
    val id: String,
    val name: String,
    val speciality: String,
    val address: String,
    val areaName: String,
    val phone: String,
    val openingHours: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val isDoctorOrClinic: Boolean,
    val isGovernment: Boolean,
    val estimatedFeeInr: Int
)

data class NearbyDoctorsResult(
    val doctors: List<NearbyDoctor>,
    val fromCache: Boolean,
    val radiusKm: Int,
    val errorMessage: String? = null
)

/**
 * Fetches real nearby doctors, clinics, and hospitals around the user's current GPS
 * coordinates using the public OpenStreetMap Overpass API (zero API key required).
 * Never injects hardcoded demo doctors from unrelated cities.
 */
object NearbyDoctorsRepository {

    private const val PREF_NAME = "velacare_live_doctors_cache"
    private const val KEY_JSON = "cached_doctors_json"
    private const val KEY_LAT = "cached_lat"
    private const val KEY_LNG = "cached_lng"
    private const val KEY_RADIUS = "cached_radius_km"

    private val ENDPOINTS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    fun loadNearbyCache(
        context: Context,
        userLat: Double,
        userLng: Double,
        radiusKm: Int
    ): List<NearbyDoctor> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val cachedLat = prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: return emptyList()
        val cachedLng = prefs.getString(KEY_LNG, null)?.toDoubleOrNull() ?: return emptyList()
        // Only reuse cache if user is still within 10 km of the cached GPS coordinates
        if (LocationUtils.haversineDistanceKm(userLat, userLng, cachedLat, cachedLng) > 10.0) {
            return emptyList()
        }
        val raw = prefs.getString(KEY_JSON, null) ?: return emptyList()
        return decodeDoctors(raw)
            .map { doc ->
                doc.copy(distanceKm = LocationUtils.haversineDistanceKm(userLat, userLng, doc.latitude, doc.longitude))
            }
            .filter { it.distanceKm <= radiusKm }
            .sortedWith(compareBy<NearbyDoctor> { it.distanceKm }.thenByDescending { it.isDoctorOrClinic })
    }

    suspend fun fetchNearbyDoctors(
        context: Context,
        latitude: Double,
        longitude: Double,
        areaName: String,
        radiusKm: Int = 10
    ): NearbyDoctorsResult = withContext(Dispatchers.IO) {
        val radiusMeters = (radiusKm.coerceIn(2, 50)) * 1_000
        val fetched = queryOverpass(latitude, longitude, areaName, radiusMeters)
        if (fetched != null) {
            val filtered = fetched
                .filter { it.distanceKm <= radiusKm + 0.2 }
                .sortedWith(compareBy<NearbyDoctor> { it.distanceKm }.thenByDescending { it.isDoctorOrClinic })
                .take(60)
            saveCache(context, filtered, latitude, longitude, radiusKm)
            NearbyDoctorsResult(
                doctors = filtered,
                fromCache = false,
                radiusKm = radiusKm
            )
        } else {
            val cached = loadNearbyCache(context, latitude, longitude, radiusKm)
            NearbyDoctorsResult(
                doctors = cached,
                fromCache = cached.isNotEmpty(),
                radiusKm = radiusKm,
                errorMessage = "Live server temporarily unavailable"
            )
        }
    }

    private fun queryOverpass(
        lat: Double,
        lng: Double,
        areaName: String,
        radiusMeters: Int
    ): List<NearbyDoctor>? {
        val overpassQuery = """
            [out:json][timeout:14];
            (
              nwr["amenity"="doctors"](around:$radiusMeters,$lat,$lng);
              nwr["healthcare"="doctor"](around:$radiusMeters,$lat,$lng);
              nwr["amenity"="clinic"](around:$radiusMeters,$lat,$lng);
              nwr["amenity"="hospital"](around:$radiusMeters,$lat,$lng);
            );
            out center 90;
        """.trimIndent()

        val postBody = "data=" + URLEncoder.encode(overpassQuery, "UTF-8")

        for (endpoint in ENDPOINTS) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 9_000
                    readTimeout = 13_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    setRequestProperty("User-Agent", "VelaCareHealthApp/1.0")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(postBody)
                    writer.flush()
                }
                if (conn.responseCode !in 200..299) {
                    continue
                }
                val responseText = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                    it.readText()
                }
                return parseOverpassJson(responseText, lat, lng, areaName)
            } catch (_: Throwable) {
                // Try fallback Overpass mirror
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    private fun parseOverpassJson(
        jsonText: String,
        userLat: Double,
        userLng: Double,
        fallbackArea: String
    ): List<NearbyDoctor> {
        val root = JSONObject(jsonText)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val results = mutableListOf<NearbyDoctor>()
        val seenKeys = mutableSetOf<String>()

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue
            val name = tags.optString("name").ifBlank {
                tags.optString("name:en").ifBlank { tags.optString("operator") }
            }.trim()
            if (name.length < 2) continue

            val center = el.optJSONObject("center")
            val itemLat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: Double.NaN
            val itemLng = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: Double.NaN
            if (itemLat.isNaN() || itemLng.isNaN()) continue

            val amenity = tags.optString("amenity").lowercase(Locale.US)
            val healthcare = tags.optString("healthcare").lowercase(Locale.US)
            val lowerName = name.lowercase(Locale.US)

            // Skip pharmacies/diagnostic labs that are not doctor consultation points
            if (amenity == "pharmacy" || healthcare == "pharmacy" || healthcare == "laboratory") continue

            val isDoctorOrClinic = amenity == "doctors" || healthcare == "doctor" || amenity == "clinic" ||
                lowerName.startsWith("dr.") || lowerName.startsWith("dr ") || lowerName.contains("clinic")

            val isGovt = lowerName.contains("govt") ||
                lowerName.contains("government") ||
                lowerName.contains("primary health") ||
                lowerName.contains("phc") ||
                lowerName.contains("area hospital") ||
                lowerName.contains("district hospital") ||
                tags.optString("operator:type").equals("government", ignoreCase = true)

            val dedupKey = "${name.lowercase(Locale.US)}_${(itemLat * 1000).toInt()}_${(itemLng * 1000).toInt()}"
            if (!seenKeys.add(dedupKey)) continue

            val rawSpec = tags.optString("healthcare:speciality").ifBlank {
                tags.optString("speciality").ifBlank { tags.optString("medical_specialty") }
            }.trim()
            val speciality = formatSpeciality(rawSpec, isDoctorOrClinic, isGovt)

            val phone = tags.optString("phone").ifBlank {
                tags.optString("contact:phone").ifBlank { tags.optString("contact:mobile") }
            }.trim().substringBefore(";").trim()

            val street = tags.optString("addr:street")
            val suburb = tags.optString("addr:suburb").ifBlank { tags.optString("addr:locality") }
            val city = tags.optString("addr:city").ifBlank { tags.optString("addr:district") }
            val areaLabel = city.ifBlank { suburb }.ifBlank { fallbackArea.ifBlank { "Nearby" } }
            val addressParts = listOf(street, suburb, city).filter { it.isNotBlank() }
            val fullAddress = if (addressParts.isNotEmpty()) {
                addressParts.joinToString(", ")
            } else {
                areaLabel
            }

            val openingHours = tags.optString("opening_hours").trim().take(40)
            val distKm = LocationUtils.haversineDistanceKm(userLat, userLng, itemLat, itemLng)
            val idPrefix = el.optString("type", "n").firstOrNull() ?: 'n'
            val elId = el.optLong("id", i.toLong())

            val estFee = when {
                isGovt -> 0
                isDoctorOrClinic -> 300
                else -> 400
            }

            results.add(
                NearbyDoctor(
                    id = "osm_doc_${idPrefix}_$elId",
                    name = name,
                    speciality = speciality,
                    address = fullAddress,
                    areaName = areaLabel,
                    phone = phone,
                    openingHours = openingHours,
                    latitude = itemLat,
                    longitude = itemLng,
                    distanceKm = distKm,
                    isDoctorOrClinic = isDoctorOrClinic,
                    isGovernment = isGovt,
                    estimatedFeeInr = estFee
                )
            )
        }
        return results
    }

    private fun formatSpeciality(raw: String, isDoctorOrClinic: Boolean, isGovt: Boolean): String {
        if (raw.isNotBlank()) {
            return raw.split(";", ",").first().trim()
                .replace('_', ' ')
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
        }
        return when {
            isGovt -> "Government Hospital / PHC"
            isDoctorOrClinic -> "Doctor / Clinic"
            else -> "Hospital Consultation"
        }
    }

    private fun saveCache(
        context: Context,
        doctors: List<NearbyDoctor>,
        lat: Double,
        lng: Double,
        radiusKm: Int
    ) {
        val arr = JSONArray()
        doctors.forEach { d ->
            arr.put(
                JSONObject()
                    .put("id", d.id)
                    .put("name", d.name)
                    .put("speciality", d.speciality)
                    .put("address", d.address)
                    .put("areaName", d.areaName)
                    .put("phone", d.phone)
                    .put("openingHours", d.openingHours)
                    .put("latitude", d.latitude)
                    .put("longitude", d.longitude)
                    .put("distanceKm", d.distanceKm)
                    .put("isDoctorOrClinic", d.isDoctorOrClinic)
                    .put("isGovernment", d.isGovernment)
                    .put("estimatedFeeInr", d.estimatedFeeInr)
            )
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_JSON, arr.toString())
            .putString(KEY_LAT, lat.toString())
            .putString(KEY_LNG, lng.toString())
            .putInt(KEY_RADIUS, radiusKm)
            .apply()
    }

    private fun decodeDoctors(raw: String): List<NearbyDoctor> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val lat = obj.optDouble("latitude", Double.NaN)
                val lng = obj.optDouble("longitude", Double.NaN)
                if (lat.isNaN() || lng.isNaN()) continue
                add(
                    NearbyDoctor(
                        id = obj.optString("id", "osm_doc_cached_$i"),
                        name = obj.optString("name"),
                        speciality = obj.optString("speciality", "Doctor / Clinic"),
                        address = obj.optString("address"),
                        areaName = obj.optString("areaName"),
                        phone = obj.optString("phone"),
                        openingHours = obj.optString("openingHours"),
                        latitude = lat,
                        longitude = lng,
                        distanceKm = obj.optDouble("distanceKm", 0.0),
                        isDoctorOrClinic = obj.optBoolean("isDoctorOrClinic", true),
                        isGovernment = obj.optBoolean("isGovernment", false),
                        estimatedFeeInr = obj.optInt("estimatedFeeInr", 300)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
