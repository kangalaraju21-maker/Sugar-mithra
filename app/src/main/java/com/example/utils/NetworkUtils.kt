package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build

object NetworkUtils {
    fun isDeviceOnline(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val active = cm.activeNetwork ?: return false
                val caps = cm.getNetworkCapabilities(active) ?: return false
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
            } else {
                @Suppress("DEPRECATION")
                cm.activeNetworkInfo?.isConnected == true
            }
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Tries to open maps directions for [query].
     * Returns true if a maps or browser app was launched, false if offline or none is available.
     */
    fun openDirectionsIfOnline(context: Context, query: String): Boolean {
        if (!isDeviceOnline(context)) return false
        val encoded = Uri.encode(query)
        val addNewTask = context !is android.app.Activity

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        ).apply {
            if (addNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(webIntent) }.isSuccess) {
            return true
        }

        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded")).apply {
            if (addNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(geoIntent) }.isSuccess
    }

    /**
     * Opens live Google Maps searching for nearby [categoryQuery] (e.g. hospitals, pharmacies, diagnostic labs).
     * Works worldwide without requiring any Maps API key.
     */
    fun openNearbyOnMap(
        context: Context,
        categoryQuery: String,
        latitude: Double? = null,
        longitude: Double? = null,
        areaHint: String = ""
    ): Boolean {
        if (!isDeviceOnline(context)) return false
        val cleanArea = areaHint.trim()
        val addNewTask = context !is android.app.Activity

        val encodedCategory = Uri.encode(categoryQuery)
        val webUri = if (latitude != null && longitude != null) {
            Uri.parse("https://www.google.com/maps/search/$encodedCategory/@$latitude,$longitude,14z")
        } else {
            val fullQuery = if (cleanArea.isNotBlank()) "$categoryQuery in $cleanArea" else "$categoryQuery near me"
            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(fullQuery)}")
        }
        val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
            if (addNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(webIntent) }.isSuccess) {
            return true
        }

        val geoUri = if (latitude != null && longitude != null) {
            Uri.parse("geo:$latitude,$longitude?q=$encodedCategory")
        } else {
            val q = if (cleanArea.isNotBlank()) "$categoryQuery in $cleanArea" else categoryQuery
            Uri.parse("geo:0,0?q=${Uri.encode(q)}")
        }
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            if (addNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(geoIntent) }.isSuccess
    }
}
