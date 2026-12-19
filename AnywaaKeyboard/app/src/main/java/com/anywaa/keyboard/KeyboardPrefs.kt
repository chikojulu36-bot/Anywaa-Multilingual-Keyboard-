package com.anywaa.keyboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class KeyboardPrefs(context: Context) {

    val prefs = context.getSharedPreferences("anywaa_keyboard_prefs", Context.MODE_PRIVATE)

    companion object {
        const val THEME_GREEN = "green"
        const val THEME_DARK = "dark"
        const val THEME_CONTRAST = "contrast"

        const val HAPTIC_LIGHT = "light"
        const val HAPTIC_MEDIUM = "medium"
        const val HAPTIC_STRONG = "strong"
    }

    var theme: String
        get() = prefs.getString("theme", "anywaa_blue") ?: "anywaa_blue"
        set(value) = prefs.edit().putString("theme", value).apply()

    var keyFontSizeSp: Float
        get() = prefs.getFloat("font_size_sp", 16f)
        set(value) = prefs.edit().putFloat("font_size_sp", value).apply()

    var hapticEnabled: Boolean
        get() = prefs.getBoolean("haptic_enabled", true)
        set(value) = prefs.edit().putBoolean("haptic_enabled", value).apply()

    var vibrationEnabled: Boolean
        get() = hapticEnabled
        set(value) { hapticEnabled = value }

    var hapticIntensity: String
        get() = prefs.getString("haptic_intensity", HAPTIC_MEDIUM) ?: HAPTIC_MEDIUM
        set(value) = prefs.edit().putString("haptic_intensity", value).apply()

    var clickSoundEnabled: Boolean
        get() = prefs.getBoolean("click_sound", true)
        set(value) = prefs.edit().putBoolean("click_sound", value).apply()

    var soundOnKeypress: Boolean
        get() = clickSoundEnabled
        set(value) { clickSoundEnabled = value }

    var soundEnabled: Boolean
        get() = clickSoundEnabled
        set(value) { clickSoundEnabled = value }

    var autoCapsEnabled: Boolean
        get() = prefs.getBoolean("auto_caps", true)
        set(value) = prefs.edit().putBoolean("auto_caps", value).apply()

    var autoCaps: Boolean
        get() = autoCapsEnabled
        set(value) { autoCapsEnabled = value }

    var autoCapitalize: Boolean
        get() = autoCapsEnabled
        set(value) { autoCapsEnabled = value }

    var autoCorrectEnabled: Boolean
        get() = prefs.getBoolean("auto_correct", true)
        set(value) = prefs.edit().putBoolean("auto_correct", value).apply()

    var activeMode: String
        get() = prefs.getString("active_mode", "ANYWAA") ?: "ANYWAA"
        set(value) = prefs.edit().putString("active_mode", value).apply()

    var totalKeysTyped: Long
        get() = prefs.getLong("total_keys_typed", 0L)
        set(value) = prefs.edit().putLong("total_keys_typed", value).apply()

    var totalWordsTyped: Long
        get() = prefs.getLong("total_words_typed", 0L)
        set(value) = prefs.edit().putLong("total_words_typed", value).apply()

    fun incrementKeyCount() {
        totalKeysTyped += 1
    }

    fun incrementWordCount() {
        totalWordsTyped += 1
    }

    fun getPersonalDictionary(): MutableList<String> {
        val raw = prefs.getString("personal_dictionary", "[]") ?: "[]"
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val w = arr.optString(i).trim()
                if (w.isNotEmpty()) list.add(w)
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun addDictionaryWord(word: String): Boolean {
        val clean = word.trim()
        if (clean.isEmpty()) return false
        val list = getPersonalDictionary()
        if (list.any { it.equals(clean, ignoreCase = true) }) return false
        list.add(clean)
        saveDictionary(list)
        return true
    }

    private fun saveDictionary(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString("personal_dictionary", arr.toString()).apply()
    }

    fun exportToJsonString(): String {
        val root = JSONObject()
        root.put("app", "Anywaa Multilingual Keyboard")
        root.put("theme", theme)
        root.put("fontSizeSp", keyFontSizeSp)
        root.put("totalKeysTyped", totalKeysTyped)
        root.put("totalWordsTyped", totalWordsTyped)
        root.put("personalDictionary", JSONArray(getPersonalDictionary()))
        return root.toString(2)
    }
}
