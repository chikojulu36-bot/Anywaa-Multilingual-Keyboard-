package com.anywaa.keyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var txtEnabledStatus: TextView
    private lateinit var txtSelectedStatus: TextView
    private lateinit var btnEnableKeyboard: MaterialButton
    private lateinit var btnSelectKeyboard: MaterialButton
    private lateinit var radioThemeGroup: RadioGroup
    private lateinit var seekFontSize: SeekBar
    private lateinit var txtFontSizeValue: TextView
    private lateinit var switchHaptic: SwitchMaterial
    private lateinit var radioHapticIntensity: RadioGroup
    private lateinit var switchClickSound: SwitchMaterial
    private lateinit var switchAutoCaps: SwitchMaterial
    private lateinit var switchAutoCorrect: SwitchMaterial
    private lateinit var txtStatsSummary: TextView
    private lateinit var editNewDictionaryWord: EditText
    private lateinit var btnAddDictionaryWord: MaterialButton
    private lateinit var txtDictionaryList: TextView
    private lateinit var btnExportJson: MaterialButton

    private val dictionary = AnywaaDictionary()

    private val exportJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(buildBackupJson().toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(this, "Exported local JSON backup", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Unable to write JSON file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dictionary.loadOnDeviceStore(this)

        txtEnabledStatus = findViewById(R.id.txtEnabledStatus)
        txtSelectedStatus = findViewById(R.id.txtSelectedStatus)
        btnEnableKeyboard = findViewById(R.id.btnEnableKeyboard)
        btnSelectKeyboard = findViewById(R.id.btnSelectKeyboard)
        radioThemeGroup = findViewById(R.id.radioThemeGroup)
        seekFontSize = findViewById(R.id.seekFontSize)
        txtFontSizeValue = findViewById(R.id.txtFontSizeValue)
        switchHaptic = findViewById(R.id.switchHaptic)
        radioHapticIntensity = findViewById(R.id.radioHapticIntensity)
        switchClickSound = findViewById(R.id.switchClickSound)
        switchAutoCaps = findViewById(R.id.switchAutoCaps)
        switchAutoCorrect = findViewById(R.id.switchAutoCorrect)
        txtStatsSummary = findViewById(R.id.txtStatsSummary)
        editNewDictionaryWord = findViewById(R.id.editNewDictionaryWord)
        btnAddDictionaryWord = findViewById(R.id.btnAddDictionaryWord)
        txtDictionaryList = findViewById(R.id.txtDictionaryList)
        btnExportJson = findViewById(R.id.btnExportJson)

        val prefs = getSharedPreferences(AnywaaInputMethodService.PREFS_NAME, Context.MODE_PRIVATE)

        // Theme selection
        when (prefs.getString(AnywaaInputMethodService.KEY_THEME, KeyboardTheme.DEFAULT_GREEN.name)) {
            KeyboardTheme.MODERN_DARK.name -> radioThemeGroup.check(R.id.radioThemeDark)
            KeyboardTheme.HIGH_CONTRAST.name -> radioThemeGroup.check(R.id.radioThemeContrast)
            else -> radioThemeGroup.check(R.id.radioThemeGreen)
        }
        radioThemeGroup.setOnCheckedChangeListener { _, checkedId ->
            val theme = when (checkedId) {
                R.id.radioThemeDark -> KeyboardTheme.MODERN_DARK
                R.id.radioThemeContrast -> KeyboardTheme.HIGH_CONTRAST
                else -> KeyboardTheme.DEFAULT_GREEN
            }
            prefs.edit().putString(AnywaaInputMethodService.KEY_THEME, theme.name).apply()
        }

        // Font size slider (12sp .. 22sp mapped to progress 0 .. 10)
        val savedSize = prefs.getInt(AnywaaInputMethodService.KEY_FONT_SIZE_SP, 15).coerceIn(12, 22)
        seekFontSize.progress = savedSize - 12
        txtFontSizeValue.text = "${savedSize}sp"
        seekFontSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val sizeSp = 12 + progress
                txtFontSizeValue.text = "${sizeSp}sp"
                if (fromUser) {
                    prefs.edit().putInt(AnywaaInputMethodService.KEY_FONT_SIZE_SP, sizeSp).apply()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Typing & Haptics
        switchHaptic.isChecked = prefs.getBoolean(AnywaaInputMethodService.KEY_HAPTIC, true)
        switchClickSound.isChecked = prefs.getBoolean(AnywaaInputMethodService.KEY_CLICK_SOUND, true)
        switchAutoCaps.isChecked = prefs.getBoolean(AnywaaInputMethodService.KEY_AUTO_CAPS, true)
        switchAutoCorrect.isChecked = prefs.getBoolean(AnywaaInputMethodService.KEY_AUTO_CORRECT, true)

        when (prefs.getString(AnywaaInputMethodService.KEY_HAPTIC_INTENSITY, HapticIntensity.MEDIUM.name)) {
            HapticIntensity.LIGHT.name -> radioHapticIntensity.check(R.id.radioHapticLight)
            HapticIntensity.STRONG.name -> radioHapticIntensity.check(R.id.radioHapticStrong)
            else -> radioHapticIntensity.check(R.id.radioHapticMedium)
        }
        radioHapticIntensity.setOnCheckedChangeListener { _, checkedId ->
            val intensity = when (checkedId) {
                R.id.radioHapticLight -> HapticIntensity.LIGHT
                R.id.radioHapticStrong -> HapticIntensity.STRONG
                else -> HapticIntensity.MEDIUM
            }
            prefs.edit().putString(AnywaaInputMethodService.KEY_HAPTIC_INTENSITY, intensity.name).apply()
        }

        switchHaptic.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(AnywaaInputMethodService.KEY_HAPTIC, isChecked).apply()
        }
        switchClickSound.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(AnywaaInputMethodService.KEY_CLICK_SOUND, isChecked).apply()
        }
        switchAutoCaps.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(AnywaaInputMethodService.KEY_AUTO_CAPS, isChecked).apply()
        }
        switchAutoCorrect.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(AnywaaInputMethodService.KEY_AUTO_CORRECT, isChecked).apply()
        }

        btnEnableKeyboard.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        btnSelectKeyboard.setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        btnAddDictionaryWord.setOnClickListener {
            val word = editNewDictionaryWord.text.toString().trim()
            if (word.isNotEmpty()) {
                dictionary.addPersonalEntry(this, word)
                editNewDictionaryWord.setText("")
                refreshLocalDataViews()
            }
        }

        btnExportJson.setOnClickListener {
            exportJsonLauncher.launch("anywaa-keyboard-local-backup.json")
        }

        refreshLocalDataViews()
    }

    override fun onResume() {
        super.onResume()
        dictionary.reloadPersonalEntries(this)
        refreshKeyboardStatus()
        refreshLocalDataViews()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            refreshKeyboardStatus()
            refreshLocalDataViews()
        }
    }

    private fun refreshLocalDataViews() {
        val prefs = getSharedPreferences(AnywaaInputMethodService.PREFS_NAME, Context.MODE_PRIVATE)
        val totalKeys = prefs.getLong(AnywaaInputMethodService.KEY_TOTAL_KEYS, 0L)
        val anywaaWords = prefs.getLong(AnywaaInputMethodService.KEY_ANYWAA_WORDS, 0L)
        val rawFreqs = prefs.getString(AnywaaInputMethodService.KEY_CHAR_FREQS, "{}") ?: "{}"
        val freqsObj = try { JSONObject(rawFreqs) } catch (_: Exception) { JSONObject() }

        val topChars = freqsObj.keys().asSequence()
            .map { it to freqsObj.optInt(it, 0) }
            .sortedByDescending { it.second }
            .take(5)
            .joinToString(" · ") { "${it.first} (${it.second})" }

        txtStatsSummary.text = if (totalKeys == 0L) {
            "Keys pressed: 0 · Anywaa words composed: 0\nStart typing in Step 3 or any app to track local usage."
        } else {
            "Keys pressed: $totalKeys · Anywaa words composed: $anywaaWords" +
                if (topChars.isNotEmpty()) "\nTop Anywaa keys: $topChars" else ""
        }

        val entries = dictionary.getPersonalEntries()
        txtDictionaryList.text = if (entries.isEmpty()) {
            "No custom dictionary words saved yet."
        } else {
            entries.joinToString("\n") { "• ${it.word} — ${it.note}" }
        }
    }

    private fun buildBackupJson(): String {
        val prefs = getSharedPreferences(AnywaaInputMethodService.PREFS_NAME, Context.MODE_PRIVATE)
        val root = JSONObject()
        root.put("app", "Anywaa Keyboard")
        root.put("storagePolicy", "on-device-only")
        root.put("settings", JSONObject().apply {
            put("activeLanguage", prefs.getString(AnywaaInputMethodService.KEY_LANGUAGE, KeyboardLanguage.ANYWAA.name))
            put("keyboardTheme", prefs.getString(AnywaaInputMethodService.KEY_THEME, KeyboardTheme.DEFAULT_GREEN.name))
            put("keyLabelFontSizePx", prefs.getInt(AnywaaInputMethodService.KEY_FONT_SIZE_SP, 15))
            put("hapticEnabled", prefs.getBoolean(AnywaaInputMethodService.KEY_HAPTIC, true))
            put("hapticIntensity", prefs.getString(AnywaaInputMethodService.KEY_HAPTIC_INTENSITY, HapticIntensity.MEDIUM.name))
            put("clickSoundEnabled", prefs.getBoolean(AnywaaInputMethodService.KEY_CLICK_SOUND, true))
        })
        root.put("usageStatistics", JSONObject().apply {
            put("totalKeysPressed", prefs.getLong(AnywaaInputMethodService.KEY_TOTAL_KEYS, 0L))
            put("anywaaWordsComposed", prefs.getLong(AnywaaInputMethodService.KEY_ANYWAA_WORDS, 0L))
            val rawFreqs = prefs.getString(AnywaaInputMethodService.KEY_CHAR_FREQS, "{}") ?: "{}"
            put("characterFrequencies", try { JSONObject(rawFreqs) } catch (_: Exception) { JSONObject() })
        })
        val dictArr = JSONArray()
        for (entry in dictionary.getPersonalEntries()) {
            dictArr.put(JSONObject().apply {
                put("word", entry.word)
                put("note", entry.note)
            })
        }
        root.put("personalDictionary", dictArr)
        return root.toString(2)
    }

    private fun refreshKeyboardStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val isEnabled = imm.enabledInputMethodList.any {
            it.packageName == packageName
        }

        val defaultIme = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: ""
        val isSelected = defaultIme.startsWith("$packageName/")

        if (isEnabled) {
            txtEnabledStatus.text = getString(R.string.status_enabled_yes)
            txtEnabledStatus.setTextColor(ContextCompat.getColor(this, R.color.anywaa_green))
        } else {
            txtEnabledStatus.text = getString(R.string.status_enabled_no)
            txtEnabledStatus.setTextColor(ContextCompat.getColor(this, R.color.anywaa_red))
        }

        if (isSelected) {
            txtSelectedStatus.text = getString(R.string.status_selected_yes)
            txtSelectedStatus.setTextColor(ContextCompat.getColor(this, R.color.anywaa_green))
        } else {
            txtSelectedStatus.text = getString(R.string.status_selected_no)
            txtSelectedStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }
}
