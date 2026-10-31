package com.example.localcast.pairing

import java.security.SecureRandom

/**
 * Contract for PIN generation and verification.
 */
interface PinGenerator {
    /** Generates a new 6-digit cryptographically secure PIN string. */
    fun generatePin(): String

    /** Formats a 6-digit PIN for human display, e.g. "482 739". */
    fun formatPin(pin: String): String

    /** Validates if a string adheres to the 6-digit numeric PIN format. */
    fun validateFormat(pin: String): Boolean
}

/**
 * Default implementation using java.security.SecureRandom for entropy.
 */
class SecurePinGenerator(
    private val random: SecureRandom = SecureRandom()
) : PinGenerator {

    override fun generatePin(): String {
        val number = random.nextInt(900000) + 100000
        return number.toString()
    }

    override fun formatPin(pin: String): String {
        val clean = pin.filter { it.isDigit() }
        return if (clean.length == 6) {
            "${clean.substring(0, 3)} ${clean.substring(3, 6)}"
        } else {
            pin
        }
    }

    override fun validateFormat(pin: String): Boolean {
        val clean = pin.trim()
        return clean.length == 6 && clean.all { it.isDigit() }
    }
}
