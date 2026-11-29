package com.example.androidautomotiveapi.data

import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.car.VehiclePropertyIds
import android.util.Log
import com.example.androidautomotiveapi.domain.VehicleState


import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class VehicleRepository(
    private val connectionManager: CarConnectionManager
) {

    companion object {
        private const val TAG = "VehicleRepository"

        private const val SPEED_PROPERTY =
            VehiclePropertyIds.PERF_VEHICLE_SPEED
    }

    private val _vehicleState =
        MutableStateFlow(VehicleState())

    val vehicleState: StateFlow<VehicleState> =
        _vehicleState.asStateFlow()

    private var propertyManager:
            CarPropertyManager? = null

    private val speedCallback =
        object : CarPropertyManager.CarPropertyEventCallback {

            override fun onChangeEvent(
                value: CarPropertyValue<*>
            ) {

                if (value.propertyId == SPEED_PROPERTY) {

                    if (value.status !=
                        CarPropertyValue.STATUS_AVAILABLE
                    ) {
                        Log.w(TAG, "Speed property unavailable")
                        return
                    }

                    val speed =
                        value.value as? Float ?: return

                    updateSpeed(speed)
                }
            }

            override fun onErrorEvent(
                propertyId: Int,
                areaId: Int
            ) {

                Log.e(
                    TAG,
                    "Property error: $propertyId"
                )
            }
        }

    init {

        connectionManager.setConnectionListener {

                manager ->

            if (manager == null) {

                onServiceDisconnected()

            } else {

                onServiceConnected(manager)
            }
        }
    }

    fun connect() {

        connectionManager.connect()
    }

    private fun onServiceConnected(
        manager: CarPropertyManager
    ) {

        Log.d(TAG, "Repository: Service connected")

        propertyManager = manager

        _vehicleState.update {

            it.copy(
                isConnected = true,
                isLoading = true,
                errorMessage = null,
                dataIsStale = true
            )
        }

        registerSpeedListener(manager)

        readCurrentSpeed(manager)
    }

    private fun onServiceDisconnected() {

        Log.e(TAG, "Repository: Service disconnected")

        propertyManager = null

        _vehicleState.update {

            it.copy(
                isConnected = false,
                isLoading = false,
                errorMessage = "CarService disconnected",
                dataIsStale = true
            )
        }
    }

    private fun registerSpeedListener(
        manager: CarPropertyManager
    ) {

        try {

            val registered = manager.registerCallback(
                speedCallback,
                SPEED_PROPERTY,
                CarPropertyManager.SENSOR_RATE_UI
            )

            if (registered) {

                Log.d(TAG, "Speed listener registered")

            } else {

                Log.e(TAG, "Speed listener registration failed")
            }

        } catch (exception: SecurityException) {

            Log.e(TAG, "Missing speed permission", exception)

            _vehicleState.update {

                it.copy(
                    errorMessage = "Speed permission not granted"
                )
            }

        } catch (exception: Exception) {

            Log.e(TAG, "Listener registration failed", exception)
        }
    }

    private fun readCurrentSpeed(
        manager: CarPropertyManager
    ) {

        try {

            val speed = manager.getProperty(
                Float::class.javaPrimitiveType!!,
                SPEED_PROPERTY,
                0
            )

            if (speed != null &&
                speed.status == CarPropertyValue.STATUS_AVAILABLE
            ) {

                updateSpeed(speed.value)
            }

        } catch (exception: SecurityException) {

            Log.e(TAG, "Speed permission denied", exception)

        } catch (exception: Exception) {

            Log.e(TAG, "Unable to read vehicle speed", exception)
        }
    }

    private fun updateSpeed(speed: Float) {

        Log.d(TAG, "Vehicle speed: $speed m/s")

        _vehicleState.update {

            it.copy(
                speed = speed,
                isConnected = true,
                isLoading = false,
                errorMessage = null,
                lastUpdated = System.currentTimeMillis(),
                dataIsStale = false
            )
        }
    }

    fun disconnect() {

        propertyManager?.let {

            try {
                it.unregisterCallback(speedCallback)
            } catch (exception: Exception) {
                Log.w(TAG, "Unable to unregister callback", exception)
            }
        }

        propertyManager = null

        connectionManager.disconnect()
    }
}