package com.example.androidautomotiveapi.domain

data class VehicleState(
    val speed: Float? = null,

    val isConnected: Boolean = false,

    val isLoading: Boolean = true,

    val errorMessage: String? = null,

    val lastUpdated: Long? = null,

    val dataIsStale: Boolean = true
)