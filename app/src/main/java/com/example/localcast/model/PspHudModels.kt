package com.example.localcast.model

import java.util.Locale

enum class PspHudButtonId(val key: String, val displayName: String) {
    DPAD("DPAD", "D-Pad"),
    ANALOG("ANALOG", "Analog Stick"),
    CROSS("CROSS", "Cross ✕"),
    CIRCLE("CIRCLE", "Circle ○"),
    SQUARE("SQUARE", "Square □"),
    TRIANGLE("TRIANGLE", "Triangle △"),
    L1("L1", "L1 Trigger"),
    R1("R1", "R1 Trigger"),
    L2("L2", "L2 Trigger"),
    R2("R2", "R2 Trigger"),
    SELECT("SELECT", "Select"),
    START("START", "Start"),
    SKIP("SKIP", "Skip »»");

    companion object {
        fun fromKey(key: String): PspHudButtonId? = entries.firstOrNull { it.key == key }
    }
}

enum class PspHudPreset(val key: String, val label: String) {
    HUD_1("HUD_1", "HUD 1"),
    HUD_2("HUD_2", "HUD 2"),
    HUD_3("HUD_3", "HUD 3");

    fun next(): PspHudPreset = when (this) {
        HUD_1 -> HUD_2
        HUD_2 -> HUD_3
        HUD_3 -> HUD_1
    }

    fun previous(): PspHudPreset = when (this) {
        HUD_1 -> HUD_3
        HUD_2 -> HUD_1
        HUD_3 -> HUD_2
    }

    companion object {
        fun fromKey(key: String): PspHudPreset = entries.firstOrNull { it.key == key } ?: HUD_1
    }
}

/**
 * Independent customization settings for a single PSP HUD control.
 * - [xFraction], [yFraction]: normalized center coordinates (0f..1f) relative to screen width/height.
 * - [sizePercent]: 20%..200% scale factor.
 * - [opacityPercent]: 0%..100% alpha visibility.
 * - [visible]: ON/OFF toggle.
 */
data class PspButtonConfig(
    val id: PspHudButtonId,
    val xFraction: Float,
    val yFraction: Float,
    val sizePercent: Int = 100,
    val opacityPercent: Int = 92,
    val visible: Boolean = true
) {
    fun clamped(): PspButtonConfig = copy(
        xFraction = xFraction.coerceIn(0.03f, 0.97f),
        yFraction = yFraction.coerceIn(0.05f, 0.95f),
        sizePercent = sizePercent.coerceIn(MIN_SIZE_PERCENT, MAX_SIZE_PERCENT),
        opacityPercent = opacityPercent.coerceIn(MIN_OPACITY_PERCENT, MAX_OPACITY_PERCENT)
    )

    val scaleFactor: Float
        get() = sizePercent.coerceIn(MIN_SIZE_PERCENT, MAX_SIZE_PERCENT) / 100f

    val alphaFactor: Float
        get() = opacityPercent.coerceIn(MIN_OPACITY_PERCENT, MAX_OPACITY_PERCENT) / 100f

    internal fun toJsonFragment(): String {
        val c = clamped()
        val xStr = String.format(Locale.US, "%.4f", c.xFraction)
        val yStr = String.format(Locale.US, "%.4f", c.yFraction)
        return "{\"x\":$xStr,\"y\":$yStr,\"size\":${c.sizePercent},\"opacity\":${c.opacityPercent},\"visible\":${c.visible}}"
    }

    companion object {
        const val MIN_SIZE_PERCENT = 20
        const val MAX_SIZE_PERCENT = 200
        const val MIN_OPACITY_PERCENT = 0
        const val MAX_OPACITY_PERCENT = 100

        internal fun fromJsonObjectBody(
            id: PspHudButtonId,
            body: String,
            fallback: PspButtonConfig
        ): PspButtonConfig {
            val x = extractNumber(body, "x")?.toFloat() ?: fallback.xFraction
            val y = extractNumber(body, "y")?.toFloat() ?: fallback.yFraction
            val size = extractNumber(body, "size")?.toInt() ?: fallback.sizePercent
            val opacity = extractNumber(body, "opacity")?.toInt() ?: fallback.opacityPercent
            val visible = extractBoolean(body, "visible") ?: fallback.visible
            return PspButtonConfig(
                id = id,
                xFraction = x,
                yFraction = y,
                sizePercent = size,
                opacityPercent = opacity,
                visible = visible
            ).clamped()
        }

        private fun extractNumber(body: String, field: String): Double? {
            val regex = Regex("\"$field\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)")
            return regex.find(body)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        }

        private fun extractBoolean(body: String, field: String): Boolean? {
            val regex = Regex("\"$field\"\\s*:\\s*(true|false)")
            return regex.find(body)?.groupValues?.getOrNull(1)?.toBooleanStrictOrNull()
        }
    }
}

data class PspHudLayout(
    val buttons: Map<PspHudButtonId, PspButtonConfig>
) {
    fun getButton(id: PspHudButtonId): PspButtonConfig {
        return buttons[id] ?: PspHudDefaults.defaultButton(id, PspHudPreset.HUD_1)
    }

    fun updateButton(id: PspHudButtonId, transform: (PspButtonConfig) -> PspButtonConfig): PspHudLayout {
        val current = getButton(id)
        val updated = transform(current).clamped()
        return copy(buttons = buttons + (id to updated))
    }

    internal fun toJsonFragment(): String {
        return PspHudButtonId.entries.joinToString(separator = ",", prefix = "{", postfix = "}") { id ->
            "\"${id.key}\":${getButton(id).toJsonFragment()}"
        }
    }

    companion object {
        internal fun fromJsonObjectBody(body: String?, preset: PspHudPreset): PspHudLayout {
            val defaults = PspHudDefaults.defaultLayout(preset)
            if (body.isNullOrBlank()) return defaults
            val map = PspHudButtonId.entries.associateWith { id ->
                val fallback = defaults.getButton(id)
                val btnBody = extractBracedBlock(body, id.key)
                if (btnBody != null) {
                    PspButtonConfig.fromJsonObjectBody(id, btnBody, fallback)
                } else {
                    fallback
                }
            }
            return PspHudLayout(map)
        }
    }
}

data class PspHudState(
    val activePreset: PspHudPreset = PspHudPreset.HUD_1,
    val presets: Map<PspHudPreset, PspHudLayout> = PspHudDefaults.allDefaultPresets()
) {
    val currentLayout: PspHudLayout
        get() = presets[activePreset] ?: PspHudDefaults.defaultLayout(activePreset)

    fun layoutFor(preset: PspHudPreset): PspHudLayout {
        return presets[preset] ?: PspHudDefaults.defaultLayout(preset)
    }

    fun withPresetLayout(preset: PspHudPreset, layout: PspHudLayout): PspHudState {
        return copy(presets = presets + (preset to layout))
    }

    fun toJsonString(): String {
        val presetsJson = PspHudPreset.entries.joinToString(separator = ",", prefix = "{", postfix = "}") { preset ->
            "\"${preset.key}\":${layoutFor(preset).toJsonFragment()}"
        }
        return "{\"activePreset\":\"${activePreset.key}\",\"presets\":$presetsJson}"
    }

    companion object {
        fun fromJsonString(raw: String?): PspHudState {
            if (raw.isNullOrBlank()) return PspHudState()
            return try {
                val activeKey = Regex("\"activePreset\"\\s*:\\s*\"([^\"]+)\"")
                    .find(raw)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?: PspHudPreset.HUD_1.key
                val active = PspHudPreset.fromKey(activeKey)
                val presetsBody = extractBracedBlock(raw, "presets")
                val map = PspHudPreset.entries.associateWith { preset ->
                    val presetBody = presetsBody?.let { extractBracedBlock(it, preset.key) }
                    PspHudLayout.fromJsonObjectBody(presetBody, preset)
                }
                PspHudState(activePreset = active, presets = map)
            } catch (_: Exception) {
                PspHudState()
            }
        }
    }
}

private fun extractBracedBlock(source: String, key: String): String? {
    val token = "\"$key\""
    val keyIdx = source.indexOf(token)
    if (keyIdx < 0) return null
    val colonIdx = source.indexOf(':', keyIdx + token.length)
    if (colonIdx < 0) return null
    val openIdx = source.indexOf('{', colonIdx + 1)
    if (openIdx < 0) return null
    var depth = 0
    for (i in openIdx until source.length) {
        when (source[i]) {
            '{' -> depth++
            '}' -> {
                depth--
                if (depth == 0) {
                    return source.substring(openIdx + 1, i)
                }
            }
        }
    }
    return null
}

/**
 * Clean, overlap-free landscape-optimized defaults for HUD 1 (Classic PSP),
 * HUD 2 (4-Finger Claw Pro), and HUD 3 (Compact Minimal).
 */
object PspHudDefaults {

    fun allDefaultPresets(): Map<PspHudPreset, PspHudLayout> =
        PspHudPreset.entries.associateWith { defaultLayout(it) }

    fun defaultLayout(preset: PspHudPreset): PspHudLayout {
        val map = PspHudButtonId.entries.associateWith { id -> defaultButton(id, preset) }
        return PspHudLayout(map)
    }

    fun defaultButton(id: PspHudButtonId, preset: PspHudPreset = PspHudPreset.HUD_1): PspButtonConfig {
        return when (preset) {
            PspHudPreset.HUD_1 -> when (id) {
                PspHudButtonId.L1 -> PspButtonConfig(id, 0.11f, 0.13f, 100, 92, true)
                PspHudButtonId.L2 -> PspButtonConfig(id, 0.24f, 0.13f, 95, 88, true)
                PspHudButtonId.R2 -> PspButtonConfig(id, 0.76f, 0.13f, 95, 88, true)
                PspHudButtonId.R1 -> PspButtonConfig(id, 0.89f, 0.13f, 100, 92, true)
                PspHudButtonId.DPAD -> PspButtonConfig(id, 0.14f, 0.50f, 100, 94, true)
                PspHudButtonId.ANALOG -> PspButtonConfig(id, 0.31f, 0.73f, 100, 92, true)
                PspHudButtonId.TRIANGLE -> PspButtonConfig(id, 0.84f, 0.35f, 100, 95, true)
                PspHudButtonId.SQUARE -> PspButtonConfig(id, 0.75f, 0.55f, 100, 95, true)
                PspHudButtonId.CIRCLE -> PspButtonConfig(id, 0.93f, 0.55f, 100, 95, true)
                PspHudButtonId.CROSS -> PspButtonConfig(id, 0.84f, 0.75f, 100, 95, true)
                PspHudButtonId.SELECT -> PspButtonConfig(id, 0.44f, 0.88f, 95, 88, true)
                PspHudButtonId.START -> PspButtonConfig(id, 0.56f, 0.88f, 95, 88, true)
                PspHudButtonId.SKIP -> PspButtonConfig(id, 0.50f, 0.72f, 95, 92, true)
            }

            PspHudPreset.HUD_2 -> when (id) {
                // Claw / Pro Gaming layout: larger shoulder triggers + high-access action cluster
                PspHudButtonId.L1 -> PspButtonConfig(id, 0.12f, 0.14f, 118, 95, true)
                PspHudButtonId.L2 -> PspButtonConfig(id, 0.26f, 0.18f, 110, 90, true)
                PspHudButtonId.R2 -> PspButtonConfig(id, 0.74f, 0.18f, 110, 90, true)
                PspHudButtonId.R1 -> PspButtonConfig(id, 0.88f, 0.14f, 118, 95, true)
                PspHudButtonId.DPAD -> PspButtonConfig(id, 0.13f, 0.68f, 95, 90, true)
                PspHudButtonId.ANALOG -> PspButtonConfig(id, 0.28f, 0.50f, 115, 94, true)
                PspHudButtonId.TRIANGLE -> PspButtonConfig(id, 0.83f, 0.38f, 112, 95, true)
                PspHudButtonId.SQUARE -> PspButtonConfig(id, 0.73f, 0.58f, 112, 95, true)
                PspHudButtonId.CIRCLE -> PspButtonConfig(id, 0.92f, 0.58f, 112, 95, true)
                PspHudButtonId.CROSS -> PspButtonConfig(id, 0.83f, 0.78f, 116, 98, true)
                PspHudButtonId.SELECT -> PspButtonConfig(id, 0.45f, 0.89f, 88, 82, true)
                PspHudButtonId.START -> PspButtonConfig(id, 0.55f, 0.89f, 88, 82, true)
                PspHudButtonId.SKIP -> PspButtonConfig(id, 0.50f, 0.73f, 95, 88, true)
            }

            PspHudPreset.HUD_3 -> when (id) {
                // Compact / Transparent Minimal layout
                PspHudButtonId.L1 -> PspButtonConfig(id, 0.10f, 0.12f, 88, 72, true)
                PspHudButtonId.L2 -> PspButtonConfig(id, 0.22f, 0.12f, 84, 68, true)
                PspHudButtonId.R2 -> PspButtonConfig(id, 0.78f, 0.12f, 84, 68, true)
                PspHudButtonId.R1 -> PspButtonConfig(id, 0.90f, 0.12f, 88, 72, true)
                PspHudButtonId.DPAD -> PspButtonConfig(id, 0.13f, 0.56f, 88, 75, true)
                PspHudButtonId.ANALOG -> PspButtonConfig(id, 0.29f, 0.76f, 88, 75, true)
                PspHudButtonId.TRIANGLE -> PspButtonConfig(id, 0.85f, 0.40f, 88, 78, true)
                PspHudButtonId.SQUARE -> PspButtonConfig(id, 0.77f, 0.58f, 88, 78, true)
                PspHudButtonId.CIRCLE -> PspButtonConfig(id, 0.93f, 0.58f, 88, 78, true)
                PspHudButtonId.CROSS -> PspButtonConfig(id, 0.85f, 0.76f, 92, 80, true)
                PspHudButtonId.SELECT -> PspButtonConfig(id, 0.44f, 0.90f, 82, 70, true)
                PspHudButtonId.START -> PspButtonConfig(id, 0.56f, 0.90f, 82, 70, true)
                PspHudButtonId.SKIP -> PspButtonConfig(id, 0.50f, 0.74f, 86, 75, true)
            }
        }
    }
}
