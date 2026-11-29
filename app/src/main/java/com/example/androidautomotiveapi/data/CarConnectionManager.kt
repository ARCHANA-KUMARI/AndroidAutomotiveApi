package com.example.androidautomotiveapi.data

import android.car.Car
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log

class CarConnectionManager(
    context: Context
) {

    companion object {
        private const val TAG = "CarConnectionManager"
    }

    private val appContext = context.applicationContext

    private val mainHandler = Handler(Looper.getMainLooper())

    private var car: Car? = null

    private var propertyManager: CarPropertyManager? = null

    private var connectionListener:
            ((CarPropertyManager?) -> Unit)? = null

    fun setConnectionListener(
        listener: (CarPropertyManager?) -> Unit
    ) {
        connectionListener = listener
    }

    fun connect() {

        if (car != null) {
            return
        }

        Log.d(TAG, "Connecting to CarService")

        try {

            car = Car.createCar(
                appContext,
                mainHandler,
                Car.CAR_WAIT_TIMEOUT_DO_NOT_WAIT,
                object : Car.CarServiceLifecycleListener {

                    override fun onLifecycleChanged(
                        carInstance: Car,
                        ready: Boolean
                    ) {

                        if (ready) {

                            Log.d(TAG, "CarService connected")

                            handleConnected(carInstance)

                        } else {

                            Log.e(TAG, "CarService disconnected")

                            handleDisconnected()
                        }
                    }
                }
            )

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Unable to connect to CarService",
                exception
            )

            propertyManager = null

            connectionListener?.invoke(null)
        }
    }

    private fun handleConnected(carInstance: Car) {

        try {

            val manager =
                carInstance.getCarManager(
                    Car.PROPERTY_SERVICE
                ) as? CarPropertyManager

            if (manager == null) {

                Log.e(TAG, "CarPropertyManager unavailable")

                propertyManager = null

                connectionListener?.invoke(null)

                return
            }

            propertyManager = manager

            Log.d(TAG, "CarPropertyManager initialized")

            connectionListener?.invoke(manager)

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Manager initialization failed",
                exception
            )

            propertyManager = null

            connectionListener?.invoke(null)
        }
    }

    private fun handleDisconnected() {

        Log.e(TAG, "Invalidating old CarPropertyManager")

        propertyManager = null

        connectionListener?.invoke(null)

        // Car's lifecycle connection mechanism handles
        // service reconnection and reports readiness again.
        // Do not create another Car instance for every
        // disconnection callback.
    }

    fun getPropertyManager(): CarPropertyManager? {

        return propertyManager
    }

    fun disconnect() {

        Log.d(TAG, "Disconnecting Car API")

        propertyManager = null

        connectionListener?.invoke(null)

        car?.disconnect()

        car = null
    }
}
