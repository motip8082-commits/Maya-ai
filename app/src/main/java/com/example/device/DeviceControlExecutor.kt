package com.example.device

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Geocoder
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.example.data.remote.WeatherClient
import com.example.domain.model.DeviceEnergyStatus
import com.example.domain.model.WeatherSnapshot
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

private const val DEVICE_TAG = "DeviceControlExecutor"

class DeviceControlExecutor(private val context: Context) {

    fun readDeviceEnergyStatus(aiReady: Boolean): DeviceEnergyStatus {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val label = buildString {
            append(if (charging) "Charging" else "Battery")
            if (percent > 0) append(" $percent%")
            append(if (aiReady) " • AI Core Ready" else " • Offline Mode")
        }
        return DeviceEnergyStatus(
            batteryPercent = percent,
            isCharging = charging,
            aiReady = aiReady,
            statusText = label
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchLiveLocationAndWeather(): WeatherSnapshot = withContext(Dispatchers.IO) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            val location = client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .await()
                ?: client.lastLocation.await()

            if (location == null) {
                return@withContext WeatherSnapshot(
                    isAvailable = false,
                    conditionLabel = "Location unavailable yet",
                    errorMessage = "Could not acquire GPS fix. Ensure device location is enabled."
                )
            }

            val cityName = resolveCityName(location.latitude, location.longitude)
            val weatherResp = WeatherClient.api.getCurrentWeather(
                latitude = location.latitude,
                longitude = location.longitude
            )
            val current = weatherResp.current
            WeatherSnapshot(
                locationName = cityName,
                latitude = location.latitude,
                longitude = location.longitude,
                temperatureC = current?.temperature2m,
                humidityPercent = current?.relativeHumidity2m,
                windSpeedKmh = current?.windSpeed10m,
                conditionLabel = WeatherClient.weatherCodeToLabel(current?.weatherCode),
                isAvailable = true
            )
        } catch (e: Exception) {
            Log.e(DEVICE_TAG, "Location/Weather fetch failed", e)
            WeatherSnapshot(
                isAvailable = false,
                conditionLabel = "Weather unavailable",
                errorMessage = e.localizedMessage ?: "Failed to fetch live weather."
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveCityName(lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val list = geocoder.getFromLocation(lat, lon, 1)
                val addr = list?.firstOrNull()
                listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.adminArea)
                    .joinToString(", ")
                    .ifBlank { "%.3f, %.3f".format(lat, lon) }
            } else {
                val list = geocoder.getFromLocation(lat, lon, 1)
                val addr = list?.firstOrNull()
                listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.adminArea)
                    .joinToString(", ")
                    .ifBlank { "%.3f, %.3f".format(lat, lon) }
            }
        } catch (_: Exception) {
            "%.3f, %.3f".format(lat, lon)
        }
    }

    fun openSystemSettings(section: String = "main"): Result<String> {
        val action = when (section.lowercase()) {
            "wifi", "wi-fi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "location" -> Settings.ACTION_LOCATION_SOURCE_SETTINGS
            "sound", "audio" -> Settings.ACTION_SOUND_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        return launchIntent(Intent(action), "Opened system settings")
    }

    fun openYouTube(query: String): Result<String> {
        val clean = query.trim()
        val uri = if (clean.isNotBlank() && !clean.equals("youtube", ignoreCase = true)) {
            Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(clean)}")
        } else {
            Uri.parse("https://www.youtube.com")
        }
        return launchIntent(Intent(Intent.ACTION_VIEW, uri), "Opened YouTube")
    }

    fun openGoogleSearch(query: String): Result<String> {
        val clean = query.trim().ifBlank { "Google" }
        val uri = Uri.parse("https://www.google.com/search?q=${Uri.encode(clean)}")
        return launchIntent(Intent(Intent.ACTION_VIEW, uri), "Opened Google Search for '$clean'")
    }

    fun dialPhone(numberOrQuery: String): Result<String> {
        val digits = numberOrQuery.filter { it.isDigit() || it == '+' }
        val uri = Uri.parse("tel:$digits")
        return launchIntent(Intent(Intent.ACTION_DIAL, uri), "Opened Phone dialer")
    }

    fun composeSms(recipient: String, body: String): Result<String> {
        val digits = recipient.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$digits")).apply {
            putExtra("sms_body", body)
        }
        return launchIntent(intent, "Opened Messages composer")
    }

    fun openMusicPlayer(): Result<String> {
        val musicIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
        }
        val firstTry = launchIntent(musicIntent, "Opened Music app")
        if (firstTry.isSuccess) return firstTry
        return openYouTube("music mix")
    }

    fun openNearbyInMaps(query: String): Result<String> {
        val uri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        val mapsIntent = Intent(Intent.ACTION_VIEW, uri)
        val first = launchIntent(mapsIntent, "Opened Maps for $query")
        if (first.isSuccess) return first
        return openGoogleSearch("$query near me")
    }

    fun openAppByName(appName: String): Result<String> {
        val lower = appName.lowercase()
        return when {
            "youtube" in lower -> openYouTube("")
            "setting" in lower -> openSystemSettings("main")
            "wifi" in lower -> openSystemSettings("wifi")
            "bluetooth" in lower -> openSystemSettings("bluetooth")
            "music" in lower || "spotify" in lower -> openMusicPlayer()
            "map" in lower -> openNearbyInMaps("nearby")
            "google" in lower || "chrome" in lower -> openGoogleSearch("")
            else -> {
                val pm = context.packageManager
                val launchable = pm.getLaunchIntentForPackage(appName)
                if (launchable != null) {
                    launchIntent(launchable, "Launched $appName")
                } else {
                    openGoogleSearch(appName)
                }
            }
        }
    }

    fun shareAppText(text: String) {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(share, "Share Maya AI").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun launchIntent(intent: Intent, successMessage: String): Result<String> {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result.success(successMessage)
        } catch (e: Exception) {
            Log.e(DEVICE_TAG, "Failed to launch intent $intent", e)
            Result.failure(IllegalStateException("No compatible app found on device for this action."))
        }
    }
}
