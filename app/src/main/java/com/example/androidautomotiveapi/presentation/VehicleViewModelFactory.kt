package com.example.androidautomotiveapi.presentation



import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.androidautomotiveapi.data.VehicleRepository

class VehicleViewModelFactory(
    private val repository: VehicleRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        Log.i("VehicleViewModelFactory", "create: ")
        if (modelClass.isAssignableFrom(
                VehicleViewModel::class.java
            )
        ) {

            @Suppress("UNCHECKED_CAST")
            return VehicleViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}