package com.example.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.ClinicFilterMode
import com.example.data.ClinicItem
import com.example.data.ClinicType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class DetectedLocation(
    val latitude: Double,
    val longitude: Double,
    val areaName: String
)

data class ResolvedClinic(
    val item: ClinicItem,
    val computedDistanceKm: Double,
    val isLiveDistance: Boolean,
    val matchesAreaName: Boolean
)

object LocationUtils {

    private const val EARTH_RADIUS_KM = 6371.0

    fun hasCoarseLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

    fun hasFineLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    fun isDeviceLocationEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { manager.isLocationEnabled }.getOrDefault(false)
        } else {
            runCatching {
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }.getOrDefault(false)
        }
    }

    /** Exact great-circle distance in km (rounded to 1 decimal). */
    fun haversineDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((EARTH_RADIUS_KM * c) * 10.0).roundToInt() / 10.0
    }

    /** Returns true if [phone] looks like an Indian 10-digit mobile number suitable for WhatsApp. */
    fun isMobileNumber(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        if (digits.isEmpty()) return false
        val tenDigit = when {
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            digits.length == 10 -> digits
            else -> return false
        }
        // Exclude known landline STD prefixes so WhatsApp button appears only on mobile numbers
        val landlinePrefixes = listOf("8743", "8745", "8022", "8682", "8689", "8684", "8644", "8632", "8662", "8742", "8912", "8772")
        if (landlinePrefixes.any { tenDigit.startsWith(it) }) return false
        return tenDigit[0] in listOf('6', '7', '8', '9')
    }

    fun toWhatsAppNumber(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.substring(1)}"
            else -> digits
        }
    }

    /** Formats a clean Telugu tele-order message including saved medicines when available. */
    fun buildTeleOrderMessage(
        storeName: String,
        patientName: String,
        areaName: String,
        medicinesSummary: String
    ): String {
        val cleanName = patientName.trim()
        val cleanArea = areaName.trim()
        return buildString {
            append("నమస్తే $storeName గారు 🙏")
            if (cleanName.isNotEmpty()) append("\n👤 పేరు: $cleanName")
            if (cleanArea.isNotEmpty()) append("\n📍 ప్రాంతం: $cleanArea")
            append("\n\n💊 నాకు ఈ మందులు రీఫిల్ కావాలి (VelaCare):")
            if (medicinesSummary.isNotBlank()) {
                append("\n$medicinesSummary")
            } else {
                append("\nదయచేసి అందుబాటులో ఉన్నాయో లేదో తెలియజేయండి.")
            }
            append("\n\n🚚 హోమ్ డెలివరీ లేదా పికప్ వివరాలు & ధర చెప్పగలరు. ధన్యవాదాలు!")
        }
    }

    /**
     * Filters and sorts hospitals / medical stores by live GPS coordinates when available,
     * falling back cleanly to area/village text matching and stored distance.
     */
    fun resolveClinicsForLocation(
        clinics: List<ClinicItem>,
        userLat: Double?,
        userLng: Double?,
        detectedAreaName: String = "",
        searchQuery: String = "",
        filterMode: ClinicFilterMode = ClinicFilterMode.ALL
    ): List<ResolvedClinic> {
        val cleanQuery = searchQuery.trim().lowercase(Locale.US)
        val cleanArea = detectedAreaName.trim().lowercase(Locale.US)

        return clinics
            .filter { item ->
                when (filterMode) {
                    ClinicFilterMode.ALL -> true
                    ClinicFilterMode.HOSPITALS -> item.type != ClinicType.PHARMACY && !item.isLab
                    ClinicFilterMode.PHARMACIES -> item.type == ClinicType.PHARMACY
                    ClinicFilterMode.LABS -> item.isLab
                }
            }
            .filter { item ->
                if (cleanQuery.isBlank()) true else {
                    val normalizedQuery = when {
                        cleanQuery.contains("కొత్తగూడెం") -> "kothagudem"
                        cleanQuery.contains("పాల్వంచ") -> "palwancha"
                        cleanQuery.contains("ఇల్లందు") -> "yellandu"
                        cleanQuery.contains("భద్రాచలం") -> "bhadrachalam"
                        else -> cleanQuery
                    }
                    item.village.lowercase(Locale.US).contains(normalizedQuery) ||
                        item.name.lowercase(Locale.US).contains(normalizedQuery) ||
                        item.address.lowercase(Locale.US).contains(normalizedQuery)
                }
            }
            .map { item ->
                val hasCoords = userLat != null && userLng != null &&
                    item.latitude != null && item.longitude != null
                val dist = if (hasCoords) {
                    haversineDistanceKm(userLat!!, userLng!!, item.latitude!!, item.longitude!!)
                } else {
                    item.distanceKm
                }
                val areaMatch = cleanArea.isNotBlank() && (
                    item.village.lowercase(Locale.US).contains(cleanArea) ||
                        cleanArea.contains(item.village.lowercase(Locale.US)) ||
                        item.address.lowercase(Locale.US).contains(cleanArea)
                    )
                ResolvedClinic(
                    item = item,
                    computedDistanceKm = dist,
                    isLiveDistance = hasCoords,
                    matchesAreaName = areaMatch
                )
            }
            .sortedWith(
                if (userLat != null && userLng != null && cleanQuery.isBlank()) {
                    compareByDescending<ResolvedClinic> { it.isLiveDistance && it.computedDistanceKm <= 25.0 }
                        .thenByDescending { it.matchesAreaName }
                        .thenBy { it.computedDistanceKm }
                } else {
                    compareByDescending<ResolvedClinic> { it.matchesAreaName }
                        .thenByDescending { it.isLiveDistance }
                        .thenBy { it.computedDistanceKm }
                }
            )
    }

    /**
     * Reads the device's current location by checking cached fixes across all providers
     * and racing fresh fixes from fused/GPS/network providers so indoor devices and emulators
     * both resolve reliably.
     */
    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): DetectedLocation? {
        if (!hasCoarseLocationPermission(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

        val allKnownLocations = runCatching {
            val providerNames = buildSet {
                addAll(manager.allProviders)
                add(LocationManager.GPS_PROVIDER)
                add(LocationManager.NETWORK_PROVIDER)
                add(LocationManager.PASSIVE_PROVIDER)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(LocationManager.FUSED_PROVIDER)
                }
            }
            providerNames.mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
        }.getOrDefault(emptyList())

        val now = System.currentTimeMillis()
        val bestFreshKnown = allKnownLocations
            .filter { (now - it.time) in 0L..(2 * 60_000L) && it.accuracy <= 150f }
            .minByOrNull { it.accuracy }

        val bestAnyKnown = allKnownLocations
            .maxByOrNull { it.time }

        val finalLoc: Location = bestFreshKnown
            ?: requestFreshLocationFromProviders(context, manager)
            ?: bestAnyKnown
            ?: return null

        val area = reverseGeocodeAreaName(context, finalLoc.latitude, finalLoc.longitude)
        return DetectedLocation(
            latitude = finalLoc.latitude,
            longitude = finalLoc.longitude,
            areaName = area
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocationFromProviders(
        context: Context,
        manager: LocationManager
    ): Location? = withTimeoutOrNull(8_000L) {
        val candidateProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                runCatching { manager.isProviderEnabled(LocationManager.FUSED_PROVIDER) }.getOrDefault(false)
            ) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }
        if (candidateProviders.isEmpty()) return@withTimeoutOrNull null

        suspendCancellableCoroutine { cont ->
            val finished = java.util.concurrent.atomic.AtomicBoolean(false)
            val remaining = java.util.concurrent.atomic.AtomicInteger(candidateProviders.size)
            val signals = mutableListOf<android.os.CancellationSignal>()
            val listeners = mutableListOf<android.location.LocationListener>()

            fun finishWith(loc: Location?) {
                if (finished.compareAndSet(false, true)) {
                    signals.forEach { runCatching { it.cancel() } }
                    listeners.forEach { runCatching { manager.removeUpdates(it) } }
                    if (cont.isActive) cont.resume(loc)
                }
            }

            fun onProviderDoneNull() {
                if (remaining.decrementAndGet() <= 0 && !finished.get()) {
                    finishWith(null)
                }
            }

            cont.invokeOnCancellation {
                signals.forEach { runCatching { it.cancel() } }
                listeners.forEach { runCatching { manager.removeUpdates(it) } }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val mainExec = ContextCompat.getMainExecutor(context)
                candidateProviders.forEach { provider ->
                    val sig = android.os.CancellationSignal()
                    signals.add(sig)
                    val launched = runCatching {
                        manager.getCurrentLocation(provider, sig, mainExec) { loc ->
                            if (loc != null) {
                                finishWith(loc)
                            } else {
                                onProviderDoneNull()
                            }
                        }
                    }.isSuccess
                    if (!launched) {
                        onProviderDoneNull()
                    }
                }
            } else {
                val looper = android.os.Looper.getMainLooper()
                candidateProviders.forEach { provider ->
                    val listener = object : android.location.LocationListener {
                        override fun onLocationChanged(location: Location) {
                            finishWith(location)
                        }
                        override fun onProviderDisabled(providerName: String) {
                            onProviderDoneNull()
                        }
                        override fun onProviderEnabled(providerName: String) = Unit
                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(providerName: String?, status: Int, extras: android.os.Bundle?) = Unit
                    }
                    listeners.add(listener)
                    val ok = runCatching {
                        manager.requestLocationUpdates(provider, 0L, 0f, listener, looper)
                    }.isSuccess
                    if (!ok) {
                        onProviderDoneNull()
                    }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeAreaName(
        context: Context,
        lat: Double,
        lng: Double
    ): String = withTimeoutOrNull(2_500L) {
        withContext(Dispatchers.IO) {
            runCatching {
                if (!Geocoder.isPresent()) return@runCatching ""
                val geocoder = Geocoder(context, Locale.US)
                val list = geocoder.getFromLocation(lat, lng, 1)
                val first = list?.firstOrNull() ?: return@runCatching ""
                first.locality ?: first.subAdminArea ?: first.adminArea.orEmpty()
            }.getOrDefault("")
        }
    }.orEmpty()
}
