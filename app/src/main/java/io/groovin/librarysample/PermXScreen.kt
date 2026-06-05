package io.groovin.librarysample

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.groovin.permx.rememberPermX
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private sealed class PermissionStatus {
    data object NotChecked : PermissionStatus()
    data object Granted : PermissionStatus()
    data object Denied : PermissionStatus()
    data object PermanentlyDenied : PermissionStatus()
}

private sealed class LocationState {
    data object Idle : LocationState()
    data object Loading : LocationState()
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val accuracy: Float,
        val provider: String
    ) : LocationState()
    data class Error(val message: String) : LocationState()
    data object PermissionDenied : LocationState()
}

@SuppressLint("MissingPermission")
private suspend fun fetchLocation(context: Context): Location? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)

    // Try last known location first (instant)
    for (provider in providers) {
        if (lm.isProviderEnabled(provider)) {
            lm.getLastKnownLocation(provider)?.let { return it }
        }
    }

    // Request a fresh single update (timeout 8s)
    val activeProvider = providers.firstOrNull { lm.isProviderEnabled(it) } ?: return null
    return withTimeoutOrNull(8_000) {
        suspendCancellableCoroutine { cont ->
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    if (cont.isActive) cont.resume(location)
                }
            }
            @Suppress("DEPRECATION")
            lm.requestSingleUpdate(activeProvider, listener, Looper.getMainLooper())
            cont.invokeOnCancellation { lm.removeUpdates(listener) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermXScreen(onBack: () -> Unit) {
    val permX = rememberPermX()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var permissionStatus by remember { mutableStateOf<PermissionStatus>(PermissionStatus.NotChecked) }
    var locationState by remember { mutableStateOf<LocationState>(LocationState.Idle) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PermX") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // 1. Ask Location button
            Button(
                onClick = {
                    scope.launch {
                        val result = permX.requestPermission(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                        permissionStatus = when {
                            result.isAllGranted() -> PermissionStatus.Granted
                            result.shouldShowRequestPermissionRationale() -> PermissionStatus.Denied
                            else -> PermissionStatus.PermanentlyDenied
                        }

                        if (result.isAllGranted()) {
                            locationState = LocationState.Loading
                            val location = fetchLocation(context)
                            locationState = if (location != null) {
                                LocationState.Success(
                                    latitude = location.latitude,
                                    longitude = location.longitude,
                                    accuracy = location.accuracy,
                                    provider = location.provider ?: "unknown"
                                )
                            } else {
                                LocationState.Error("Unable to retrieve location.\nMake sure GPS or Network is enabled.")
                            }
                        } else {
                            locationState = LocationState.PermissionDenied
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ask Location")
            }

            // 2. Permission Status section
            PermissionStatusSection(permissionStatus)

            // 3. Location Info section
            if (locationState !is LocationState.Idle) {
                LocationInfoSection(locationState)
            }
        }
    }
}

@Composable
private fun PermissionStatusSection(status: PermissionStatus) {
    val (containerColor, label, description) = when (status) {
        PermissionStatus.NotChecked -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            "Not Checked",
            "Permission has not been requested yet."
        )
        PermissionStatus.Granted -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            "Granted",
            "Location permission is granted."
        )
        PermissionStatus.Denied -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            "Denied",
            "Permission was denied. You may be asked again."
        )
        PermissionStatus.PermanentlyDenied -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            "Permanently Denied",
            "Permission is permanently denied.\nPlease enable it in Settings."
        )
    }

    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Permission Status",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(text = description, fontSize = 14.sp)
        }
    }
}

@Composable
private fun LocationInfoSection(state: LocationState) {
    Surface(
        color = when (state) {
            is LocationState.Success -> MaterialTheme.colorScheme.secondaryContainer
            is LocationState.Error, is LocationState.PermissionDenied -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Location Info",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
            Spacer(Modifier.height(10.dp))

            when (state) {
                is LocationState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Fetching location...", fontSize = 14.sp)
                    }
                }
                is LocationState.Success -> {
                    LocationRow("Latitude", "%.6f°".format(state.latitude))
                    LocationRow("Longitude", "%.6f°".format(state.longitude))
                    LocationRow("Accuracy", "±%.1f m".format(state.accuracy))
                    LocationRow("Provider", state.provider)
                }
                is LocationState.Error -> {
                    Text(
                        text = state.message,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is LocationState.PermissionDenied -> {
                    Text(
                        text = "Location unavailable.\nPermission was not granted.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> Box(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun LocationRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
