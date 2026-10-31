package com.example.localcast.model

data class GamepadCustomization(
    val overallScale: Float = 1.0f,     // 0.65f .. 1.5f
    val verticalOffset: Float = 0f,     // -100f .. +100f dp
    val dpadScale: Float = 1.0f,        // 0.7f .. 1.4f
    val actionScale: Float = 1.0f,      // 0.7f .. 1.4f
    val stickScale: Float = 1.0f,       // 0.7f .. 1.4f
    val buttonAlpha: Float = 0.95f,     // 0.4f .. 1.0f
    val hapticEnabled: Boolean = true
)
