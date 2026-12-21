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

data class NearbyLiveResult(
    val places: List<ClinicItem>,
    val fromCache: Boolean,
    val radiusKm: Int,
    val errorMessage: String? = null
)

/**
 * Fetches real nearby Hospitals, Medical Stores (Pharmacies), and Diagnostic Labs
 * worldwide using the public OpenStreetMap Overpass API — zero API key required.
 * Caches the last fetched set in SharedPreferences for offline reuse.
 */
object NearbyLivePlacesRepository {

    private const val PREF_NAME = "sahayam_live_osm_cache"
    private const val KEY_PLACES_JSON = "cached_places_json"
    private const val KEY_AREA_NAME = "cached_area_name"
    private const val KEY_LAT = "cached_lat"
    private const val KEY_LNG = "cached_lng"

    private val ENDPOINTS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    fun loadCachedPlaces(context: Context): List<ClinicItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PLACES_JSON, null) ?: return emptyList()
        return decodePlaces(raw)
    }

    suspend fun fetchNearbyPlaces(
        context: Context,
        latitude: Double,
        longitude: Double,
        areaName: String
    ): NearbyLiveResult = withContext(Dispatchers.IO) {
        val firstAttempt = queryOverpass(latitude, longitude, areaName, radiusMeters = 5_000)
        val bestList = if (firstAttempt != null && firstAttempt.size >= 6) {
            firstAttempt
        } else {
            val widerAttempt = queryOverpass(latitude, longitude, areaName, radiusMeters = 10_000)
            if (widerAttempt != null && widerAttempt.size >= (firstAttempt?.size ?: 0)) {
                widerAttempt
            } else {
                firstAttempt
            }
        }

        if (bestList != null) {
            val sorted = bestList
                .sortedBy { it.distanceKm }
                .take(80)
            saveCache(context, sorted, areaName, latitude, longitude)
            NearbyLiveResult(
                places = sorted,
                fromCache = false,
                radiusKm = if (sorted.any { it.distanceKm > 5.0 }) 10 else 5
            )
        } else {
            val cached = loadCachedPlaces(context)
            NearbyLiveResult(
                places = cached,
                fromCache = true,
                radiusKm = 5,
                errorMessage = "లైవ్ సర్వర్ తాత్కాలికంగా అందుబాటులో లేదు"
            )
        }
    }

    private fun queryOverpass(
        lat: Double,
        lng: Double,
        areaName: String,
        radiusMeters: Int
    ): List<ClinicItem>? {
        val overpassQuery = """
            [out:json][timeout:12];
            (
              nwr["amenity"="hospital"](around:$radiusMeters,$lat,$lng);
              nwr["amenity"="clinic"](around:$radiusMeters,$lat,$lng);
              nwr["amenity"="pharmacy"](around:$radiusMeters,$lat,$lng);
              nwr["healthcare"="laboratory"](around:$radiusMeters,$lat,$lng);
              nwr["healthcare"="diagnostic"](around:$radiusMeters,$lat,$lng);
              nwr["name"~"diagnostic|pathology|blood.?test|scan.?cent|clinical.?lab",i](around:$radiusMeters,$lat,$lng);
            );
            out center 100;
        """.trimIndent()

        val postBody = "data=" + URLEncoder.encode(overpassQuery, "UTF-8")

        for (endpoint in ENDPOINTS) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 9_000
                    readTimeout = 12_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    setRequestProperty("User-Agent", "SahayamHealthApp/1.0")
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
                // Try next mirror endpoint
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
    ): List<ClinicItem> {
        val root = JSONObject(jsonText)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val results = mutableListOf<ClinicItem>()
        val seenKeys = mutableSetOf<String>()

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue
            val name = tags.optString("name").ifBlank {
                tags.optString("name:en").ifBlank { tags.optString("brand") }
            }.trim()
            if (name.length < 2) continue

            val center = el.optJSONObject("center")
            val itemLat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: Double.NaN
            val itemLng = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: Double.NaN
            if (itemLat.isNaN() || itemLng.isNaN()) continue

            val amenity = tags.optString("amenity").lowercase(Locale.US)
            val healthcare = tags.optString("healthcare").lowercase(Locale.US)
            val lowerName = name.lowercase(Locale.US)

            val isLab = healthcare == "laboratory" ||
                healthcare == "diagnostic" ||
                lowerName.contains("diagnostic") ||
                lowerName.contains("pathology") ||
                lowerName.contains("blood test") ||
                lowerName.contains("scan") ||
                lowerName.contains(" lab") ||
                lowerName.endsWith("lab") ||
                lowerName.contains("labs")

            val isPharmacy = !isLab && amenity == "pharmacy"
            val isGovt = lowerName.contains("govt") ||
                lowerName.contains("government") ||
                lowerName.contains("primary health") ||
                lowerName.contains("area hospital") ||
                lowerName.contains("district hospital") ||
                tags.optString("operator:type").equals("government", ignoreCase = true)

            val clinicType = when {
                isPharmacy -> ClinicType.PHARMACY
                isLab -> ClinicType.PRIVATE
                isGovt -> ClinicType.GOVT
                else -> ClinicType.PRIVATE
            }

            val dedupKey = "${name.lowercase(Locale.US)}_${clinicType.code}_${isLab}"
            if (!seenKeys.add(dedupKey)) continue

            val phone = tags.optString("phone").ifBlank {
                tags.optString("contact:phone").ifBlank {
                    tags.optString("contact:mobile")
                }
            }.trim().substringBefore(";").trim()

            val street = tags.optString("addr:street")
            val suburb = tags.optString("addr:suburb").ifBlank { tags.optString("addr:locality") }
            val city = tags.optString("addr:city").ifBlank { tags.optString("addr:district") }
            val villageLabel = city.ifBlank { suburb }.ifBlank { fallbackArea.ifBlank { "Nearby" } }

            val addressParts = listOf(street, suburb, city).filter { it.isNotBlank() }
            val fullAddress = if (addressParts.isNotEmpty()) {
                addressParts.joinToString(", ")
            } else {
                "$name, $villageLabel"
            }

            val openingHours = tags.optString("opening_hours").trim()
            val open24h = openingHours.contains("24/7") || tags.optString("emergency").equals("yes", ignoreCase = true)
            val distKm = LocationUtils.haversineDistanceKm(userLat, userLng, itemLat, itemLng)
            val idPrefix = el.optString("type", "n").firstOrNull() ?: 'n'
            val elId = el.optLong("id", i.toLong())

            results.add(
                ClinicItem(
                    id = "osm_${idPrefix}_$elId",
                    name = name,
                    type = clinicType,
                    village = villageLabel,
                    distanceKm = distKm,
                    phone = phone,
                    open24Hours = open24h,
                    address = fullAddress,
                    latitude = itemLat,
                    longitude = itemLng,
                    supportsTeleOrder = isPharmacy,
                    openTimeText = when {
                        open24h && openingHours.isBlank() -> "24 Hours"
                        openingHours.isNotBlank() -> openingHours.take(28)
                        else -> ""
                    },
                    isLab = isLab,
                    isLiveOsm = true
                )
            )
        }
        return results
    }

    private fun saveCache(
        context: Context,
        places: List<ClinicItem>,
        areaName: String,
        lat: Double,
        lng: Double
    ) {
        val arr = JSONArray()
        places.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("name", item.name)
                .put("type", item.type.code)
                .put("village", item.village)
                .put("distanceKm", item.distanceKm)
                .put("phone", item.phone)
                .put("open24Hours", item.open24Hours)
                .put("address", item.address)
                .put("latitude", item.latitude ?: Double.NaN)
                .put("longitude", item.longitude ?: Double.NaN)
                .put("openTimeText", item.openTimeText)
                .put("isLab", item.isLab)
            arr.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_PLACES_JSON, arr.toString())
            .putString(KEY_AREA_NAME, areaName)
            .putString(KEY_LAT, lat.toString())
            .putString(KEY_LNG, lng.toString())
            .apply()
    }

    private fun decodePlaces(raw: String): List<ClinicItem> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val type = ClinicType.fromCode(obj.optString("type", "PRIVATE"))
                val lat = obj.optDouble("latitude", Double.NaN).takeIf { !it.isNaN() }
                val lng = obj.optDouble("longitude", Double.NaN).takeIf { !it.isNaN() }
                val isLab = obj.optBoolean("isLab", false)
                add(
                    ClinicItem(
                        id = obj.optString("id", "osm_cached_$i"),
                        name = obj.optString("name"),
                        type = type,
                        village = obj.optString("village"),
                        distanceKm = obj.optDouble("distanceKm", 0.0),
                        phone = obj.optString("phone"),
                        open24Hours = obj.optBoolean("open24Hours", false),
                        address = obj.optString("address"),
                        latitude = lat,
                        longitude = lng,
                        supportsTeleOrder = type == ClinicType.PHARMACY,
                        openTimeText = obj.optString("openTimeText"),
                        isLab = isLab,
                        isLiveOsm = true
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
