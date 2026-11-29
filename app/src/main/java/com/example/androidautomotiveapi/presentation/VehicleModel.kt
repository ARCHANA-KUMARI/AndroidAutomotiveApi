package com.example.androidautomotiveapi.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.androidautomotiveapi.data.VehicleRepository
import com.example.androidautomotiveapi.domain.VehicleState
import kotlinx.coroutines.flow.StateFlow

class VehicleViewModel(
    private val repository: VehicleRepository
) : ViewModel() {

    val vehicleState: StateFlow<VehicleState> =
        repository.vehicleState

    fun start() {
        Log.i("VehicleViewModel", "start: ")
        repository.connect()
    }

    override fun onCleared() {
        Log.i("VehicleViewModel", "onCleared: ")

        repository.disconnect()

        super.onCleared()
    }
}