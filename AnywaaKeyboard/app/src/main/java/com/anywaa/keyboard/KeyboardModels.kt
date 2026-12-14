package com.anywaa.keyboard

enum class KeyboardLanguage(val displayName: String, val spaceLabel: String) {
    ANYWAA("Anywaa", "Anywaa"),
    ENGLISH("English", "English"),
    AMHARIC("አማርኛ", "አማርኛ")
}

enum class KeyboardTheme(val displayName: String) {
    DEFAULT_GREEN("Default Green"),
    MODERN_DARK("Modern Dark"),
    HIGH_CONTRAST("High Contrast")
}

enum class HapticIntensity(val displayName: String, val durationMs: Long, val amplitude: Int) {
    LIGHT("Light", 10L, 60),
    MEDIUM("Medium", 18L, 140),
    STRONG("Strong", 28L, 225)
}

enum class KeyboardLayer {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2
}

enum class ShiftState {
    OFF,
    ON,
    CAPS_LOCK
}

enum class KeyType {
    CHARACTER,
    SPECIAL_ANYWAA,
    SHIFT,
    BACKSPACE,
    SPACE,
    ENTER,
    SYMBOLS_TOGGLE,
    LANGUAGE_SWITCH,
    AMHARIC_PAGE_TOGGLE
}

data class KeySpec(
    val primary: String,
    val shifted: String = primary,
    val capsLock: String = shifted.uppercase(),
    val labelOverride: String? = null,
    val type: KeyType = KeyType.CHARACTER,
    val weight: Float = 1.0f,
    val longPressOptions: List<String> = emptyList(),
    val longPressHint: String? = null
) {
    fun resolveText(shiftState: ShiftState): String {
        return when (shiftState) {
            ShiftState.OFF -> primary
            ShiftState.ON -> shifted
            ShiftState.CAPS_LOCK -> capsLock
        }
    }

    fun resolveDisplayLabel(shiftState: ShiftState): String {
        if (labelOverride != null) return labelOverride
        return resolveText(shiftState)
    }
}

data class ClipItem(
    val text: String,
    val isPinned: Boolean = false
)

enum class ActivePanel {
    NONE,
    CLIPBOARD,
    EMOJI,
    AMHARIC_ORDERS,
    SETTINGS
}
