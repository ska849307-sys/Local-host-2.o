package com.example.localcast.model

data class TvDevice(
    val id: String,
    val name: String,
    val ipAddress: String,
    val brand: String,
    val model: String,
    val isConnected: Boolean = false,
    val isOnline: Boolean = true
)
