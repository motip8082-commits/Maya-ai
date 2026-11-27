package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.model.WeatherSnapshot
import com.example.ui.components.MayaGlassCard
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaEmeraldSuccess
import com.example.ui.theme.MayaErrorRed
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletGlow

@Composable
fun LocationScreen(
    weather: WeatherSnapshot,
    onRefreshLocationWeather: () -> Unit,
    onOpenNearbySearch: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            onRefreshLocationWeather()
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission && !weather.isAvailable && !weather.isLoading) {
            onRefreshLocationWeather()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MayaTextPrimary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Location & Weather", style = MaterialTheme.typography.headlineSmall, color = MayaTextPrimary)
                }

                if (hasLocationPermission) {
                    IconButton(onClick = onRefreshLocationWeather, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh GPS & Weather", tint = MayaElectricBlue)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Permission & Current Location Status
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = if (hasLocationPermission) MayaEmeraldSuccess else MayaVioletGlow
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasLocationPermission) "Location Status: Active" else "Location Permission Needed",
                            style = MaterialTheme.typography.titleMedium,
                            color = MayaTextPrimary
                        )
                        Text(
                            text = if (hasLocationPermission) weather.locationName else "Grant location access for real GPS coordinates & live local weather.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MayaTextSecondary
                        )
                    }
                }

                if (weather.latitude != null && weather.longitude != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Coordinates: %.4f, %.4f".format(weather.latitude, weather.longitude),
                        style = MaterialTheme.typography.labelMedium,
                        color = MayaCyberCyan
                    )
                }

                if (!hasLocationPermission) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("grant_location_button")
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Enable Location & Weather")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Real Weather Card
            MayaGlassCard(borderColor = MayaElectricBlue.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WbSunny, contentDescription = null, tint = MayaElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Live Weather (Open-Meteo)", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                when {
                    weather.isLoading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = MayaElectricBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Fetching live GPS weather...", color = MayaTextSecondary)
                        }
                    }
                    !weather.errorMessage.isNullOrBlank() -> {
                        Text(weather.errorMessage, color = MayaErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                    weather.isAvailable -> {
                        Text(
                            text = "${weather.temperatureC?.let { "%.1f°C".format(it) } ?: "--"} • ${weather.conditionLabel}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MayaElectricBlue
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Humidity: ${weather.humidityPercent ?: "--"}%  |  Wind: ${weather.windSpeedKmh ?: "--"} km/h",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MayaTextSecondary
                        )
                    }
                    else -> {
                        Text(
                            text = "Enable location above to fetch real-time local temperature, humidity, and wind.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MayaTextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Nearby Services Launchers
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Nearby Services", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Opens real map results around your location", style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onOpenNearbySearch("hospitals near me") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hospitals")
                    }
                    OutlinedButton(onClick = { onOpenNearbySearch("restaurants near me") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Food")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onOpenNearbySearch("pharmacies near me") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.LocalPharmacy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pharmacy")
                    }
                    OutlinedButton(onClick = { onOpenNearbySearch("transit stations near me") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Train, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Transit")
                    }
                }
            }
        }
    }
}
