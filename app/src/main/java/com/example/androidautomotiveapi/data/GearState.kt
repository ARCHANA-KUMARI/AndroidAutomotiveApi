package com.example.androidautomotiveapi.data

data class GearState(
    val gearValue: Int? = null,
    val gearName: String = "Unknown",
    val isAvailable: Boolean = false,
    val error: String? = null
)