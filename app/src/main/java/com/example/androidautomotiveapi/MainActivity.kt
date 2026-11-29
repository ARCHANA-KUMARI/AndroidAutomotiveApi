package com.example.androidautomotiveapi

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.androidautomotiveapi.data.CarConnectionManager
import com.example.androidautomotiveapi.data.VehicleRepository
import com.example.androidautomotiveapi.presentation.VehicleScreen
import com.example.androidautomotiveapi.presentation.VehicleViewModel
import com.example.androidautomotiveapi.presentation.VehicleViewModelFactory
import com.example.androidautomotiveapi.ui.theme.AndroidAutomotiveApiTheme
import kotlin.toString

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: VehicleViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val connectionManager =
            CarConnectionManager(applicationContext)

        val repository =
            VehicleRepository(connectionManager)

        viewModel = ViewModelProvider(
            this,
            VehicleViewModelFactory(repository)
        )[VehicleViewModel::class.java]

        setContent {
            AndroidAutomotiveApiTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android automotive",
                        modifier = Modifier.padding(innerPadding)
                    )
                }


                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->

                        if (granted) {
                            viewModel.start()
                        }
                    }

                val hasPermission =
                    ContextCompat.checkSelfPermission(
                        this,
                        "android.car.permission.CAR_SPEED"
                    ) == PackageManager.PERMISSION_GRANTED

                LaunchedEffect(Unit) {

                    if (hasPermission) {

                        viewModel.start()

                    } else {

                        permissionLauncher.launch(
                            "android.car.permission.CAR_SPEED"
                        )
                    }
                }


                val state by viewModel.vehicleState.collectAsState()
                VehicleScreen(state)

            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AndroidAutomotiveApiTheme {
        Greeting("Android automotive")
    }
}