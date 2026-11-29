package com.example.androidautomotiveapi.presentation


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.androidautomotiveapi.domain.VehicleState

@Composable
fun VehicleScreen(
    state: VehicleState
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "AAOS Vehicle Monitor",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = if (state.isConnected) {
                "CarService Connected"
            } else {
                "CarService Disconnected"
            },

            color = if (state.isConnected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Vehicle Speed",
            style = MaterialTheme.typography.titleLarge
        )

        val speedKmh = state.speed?.times(1f)

        Text(
            text = speedKmh?.let {
                "%.1f km/h".format(it)
            } ?: "-- km/h",

            style = MaterialTheme.typography.displayMedium
        )

        if (state.dataIsStale) {

            Text(
                text = "Last known value - Data may be stale",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        state.errorMessage?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (state.isLoading) {

            CircularProgressIndicator()
        }
    }
}