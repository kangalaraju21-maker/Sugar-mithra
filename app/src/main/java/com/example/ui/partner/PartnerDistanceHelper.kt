package com.example.ui.partner

import android.content.Context
import android.location.Geocoder
import com.example.utils.DetectedLocation
import com.example.utils.LocationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

enum class NearbyPartnerTab {
    DOCTORS,
    MEDICAL_STORES,
    DIAGNOSTIC_CENTERS
}

data class PartnerCoords(
    val latitude: Double,
    val longitude: Double
)

object PartnerDistanceHelper {
    private val geocodeCache = ConcurrentHashMap<String, PartnerCoords?>()
    private val NO_COORDS = PartnerCoords(Double.NaN, Double.NaN)

    @Suppress("DEPRECATION")
    suspend fun geocodePartnerAddress(
        context: Context,
        address: String,
        city: String,
        countryCode: String
    ): PartnerCoords? {
        val cleanCity = city.trim()
        val cleanAddress = address.trim()
        if (cleanCity.isBlank() && cleanAddress.isBlank()) return null
        val cacheKey = "${countryCode.uppercase(Locale.US)}|${cleanCity.lowercase(Locale.US)}|${cleanAddress.lowercase(Locale.US)}"
        val cached = geocodeCache[cacheKey]
        if (cached != null) {
            return if (cached.latitude.isNaN()) null else cached
        }
        val queryCandidates = buildList {
            if (cleanAddress.isNotBlank() && cleanCity.isNotBlank()) {
                add("$cleanAddress, $cleanCity, $countryCode")
            }
            if (cleanCity.isNotBlank()) {
                add("$cleanCity, $countryCode")
            } else if (cleanAddress.isNotBlank()) {
                add("$cleanAddress, $countryCode")
            }
        }
        val resolved = withTimeoutOrNull(2_000L) {
            withContext(Dispatchers.IO) {
                if (!Geocoder.isPresent()) return@withContext null
                val geocoder = Geocoder(context.applicationContext, Locale.US)
                for (q in queryCandidates) {
                    val found = runCatching {
                        geocoder.getFromLocationName(q, 1)?.firstOrNull()
                    }.getOrNull()
                    if (found != null) {
                        return@withContext PartnerCoords(found.latitude, found.longitude)
                    }
                }
                null
            }
        }
        geocodeCache[cacheKey] = resolved ?: NO_COORDS
        return resolved
    }

    fun distanceFrom(userLocation: DetectedLocation?, coords: PartnerCoords?): Double? {
        if (userLocation == null || coords == null) return null
        if (coords.latitude.isNaN() || coords.longitude.isNaN()) return null
        return LocationUtils.haversineDistanceKm(
            userLocation.latitude,
            userLocation.longitude,
            coords.latitude,
            coords.longitude
        )
    }

    fun formatDistanceKm(km: Double): String =
        if (km < 1.0) "${(km * 1000).roundToInt()} m" else String.format(Locale.US, "%.1f km", km)

    fun cityMatches(partnerCity: String, partnerAddress: String, targetCity: String): Boolean {
        val cleanTarget = targetCity.trim().lowercase(Locale.US)
        if (cleanTarget.isBlank()) return false
        return partnerCity.trim().lowercase(Locale.US).contains(cleanTarget) ||
            cleanTarget.contains(partnerCity.trim().lowercase(Locale.US).ifBlank { "\u0000" }) ||
            partnerAddress.trim().lowercase(Locale.US).contains(cleanTarget)
    }
}
