package com.anywaa.keyboard

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.text.InputType
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject
import java.text.Normalizer

class AnywaaInputMethodService : InputMethodService(), AnywaaKeyboardView.KeyboardListener {

    companion object {
        const val PREFS_NAME = "anywaa_keyboard_prefs"
        const val KEY_LANGUAGE = "active_language"
        const val KEY_THEME = "keyboard_theme"
        const val KEY_FONT_SIZE_SP = "key_font_size_sp"
        const val KEY_HAPTIC = "haptic_enabled"
        const val KEY_HAPTIC_INTENSITY = "haptic_intensity"
        const val KEY_CLICK_SOUND = "click_sound_enabled"
        const val KEY_AUTO_CAPS = "auto_caps_enabled"
        const val KEY_AUTO_CORRECT = "auto_correct_enabled"
        const val KEY_TOTAL_KEYS = "stats_total_keys_pressed"
        const val KEY_ANYWAA_WORDS = "stats_anywaa_words_composed"
        const val KEY_CHAR_FREQS = "stats_char_frequencies_json"

        private val EMOJI_CATEGORIES = listOf(
            "Smileys" to listOf("😀", "😃", "😄", "😁", "😊", "😍", "🥰", "😂", "🤣", "😉", "😌", "🤗", "🤔", "😎", "🥳", "🙏", "❤️", "💚", "🤍", "✨", "🔥"),
            "People" to listOf("👋", "🙌", "👏", "🤝", "👍", "👎", "✌️", "🤞", "💪", "🫶", "👨🏾‍🌾", "👩🏾‍🏫", "🧑🏾‍🤝‍🧑🏾", "👶🏾", "🏃🏾", "💃🏾", "🗣️", "👀", "🫂", "🎉", "🏅"),
            "Nature" to listOf("🌍", "🌞", "🌙", "⭐", "🌧️", "🌈", "🌊", "🏞️", "🌳", "🌴", "🌾", "🌺", "🦁", "🐘", "🦒", "🐟", "🐊", "🐦", "🦋", "🐐", "🐄"),
            "Food" to listOf("🍲", "🍛", "🍚", "🌽", "🥭", "🍌", "🍉", "🍍", "🥑", "🍅", "🐟", "🥩", "🍯", "☕", "🫖", "🥛", "💧", "🍽️", "🥣", "🌶️", "🍞")
        )

        fun normalizeUnicodeForAndroid(raw: String): String {
            if (raw.isEmpty()) return ""
            val nfc = Normalizer.normalize(raw, Normalizer.Form.NFC)
            return buildString(nfc.length) {
                var i = 0
                while (i < nfc.length) {
                    val cp = nfc.codePointAt(i)
                    val charCount = Character.charCount(cp)
                    val isSafeControl = cp == '\n'.code || cp == '\t'.code
                    val isControl = Character.getType(cp) == Character.CONTROL.toInt()
                    val isUnpairedSurrogate = Character.isSurrogate(nfc[i]) && charCount == 1
                    if (!isUnpairedSurrogate && (!isControl || isSafeControl)) {
                        appendCodePoint(cp)
                    }
                    i += charCount
                }
            }
        }
    }

    private lateinit var prefs: SharedPreferences
    private var audioManager: AudioManager? = null
    private var rootView: View? = null
    private var keyboardRootContainer: LinearLayout? = null
    private var languageHeaderBar: LinearLayout? = null
    private var keyboardDivider: View? = null
    private var keyboardView: AnywaaKeyboardView? = null
    private var emojiPanel: LinearLayout? = null
    private var emojiCategoryBar: LinearLayout? = null
    private var emojiGridContainer: LinearLayout? = null
    private var emojiBottomRow: LinearLayout? = null

    private var tabAnywaa: TextView? = null
    private var tabEnglish: TextView? = null
    private var tabAmharic: TextView? = null
    private var tabEmoji: TextView? = null
    private var anywaaSuggestionBar: LinearLayout? = null
    private var amharicOrderBar: LinearLayout? = null

    private val anywaaDictionary = AnywaaDictionary()
    private var currentLanguage: KeyboardLanguage = KeyboardLanguage.ANYWAA
    private var currentTheme: KeyboardTheme = KeyboardTheme.DEFAULT_GREEN
    private var currentLayer: KeyboardLayer = KeyboardLayer.LETTERS
    private var shiftState: ShiftState = ShiftState.OFF
    private var emojiMode: Boolean = false
    private var emojiCategoryIndex: Int = 0
    private var amharicPageTwo: Boolean = false
    private var lastAmharicBase: String = "ሀ"
    private var lastCommittedWasAmharicBase: Boolean = false

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        anywaaDictionary.loadOnDeviceStore(this)
        syncPrefsToMemory()
    }

    private fun syncPrefsToMemory() {
        val savedLang = prefs.getString(KEY_LANGUAGE, KeyboardLanguage.ANYWAA.name)
        currentLanguage = KeyboardLanguage.entries.firstOrNull { it.name == savedLang }
            ?: KeyboardLanguage.ANYWAA

        val savedTheme = prefs.getString(KEY_THEME, KeyboardTheme.DEFAULT_GREEN.name)
        currentTheme = KeyboardTheme.entries.firstOrNull { it.name == savedTheme }
            ?: KeyboardTheme.DEFAULT_GREEN
    }

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_root, null)
        rootView = view
        keyboardRootContainer = view.findViewById(R.id.keyboardRootContainer)
        languageHeaderBar = view.findViewById(R.id.languageHeaderBar)
        keyboardDivider = view.findViewById(R.id.keyboardDivider)
        keyboardView = view.findViewById(R.id.anywaaKeyboardView)
        emojiPanel = view.findViewById(R.id.emojiPanel)
        emojiCategoryBar = view.findViewById(R.id.emojiCategoryBar)
        emojiGridContainer = view.findViewById(R.id.emojiGridContainer)
        emojiBottomRow = view.findViewById(R.id.emojiBottomRow)

        tabAnywaa = view.findViewById(R.id.tabAnywaa)
        tabEnglish = view.findViewById(R.id.tabEnglish)
        tabAmharic = view.findViewById(R.id.tabAmharic)
        tabEmoji = view.findViewById(R.id.tabEmoji)
        anywaaSuggestionBar = view.findViewById(R.id.anywaaSuggestionBar)
        amharicOrderBar = view.findViewById(R.id.amharicOrderBar)

        keyboardView?.listener = this

        tabAnywaa?.setOnClickListener { switchLanguage(KeyboardLanguage.ANYWAA) }
        tabEnglish?.setOnClickListener { switchLanguage(KeyboardLanguage.ENGLISH) }
        tabAmharic?.setOnClickListener { switchLanguage(KeyboardLanguage.AMHARIC) }
        tabEmoji?.setOnClickListener {
            emojiMode = !emojiMode
            renderAll()
        }

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val navBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.setPadding(0, 0, 0, navBar.bottom)
            insets
        }

        renderAll()
        return view
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        lastCommittedWasAmharicBase = false
        emojiMode = false

        val inputClass = (attribute?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        currentLayer = when (inputClass) {
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE,
            InputType.TYPE_CLASS_DATETIME -> KeyboardLayer.SYMBOLS_1
            else -> KeyboardLayer.LETTERS
        }

        updateAutoShift()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        anywaaDictionary.reloadPersonalEntries(this)
        syncPrefsToMemory()

        keyboardView?.apply {
            hapticEnabled = prefs.getBoolean(KEY_HAPTIC, true)
            val savedIntensity = prefs.getString(KEY_HAPTIC_INTENSITY, HapticIntensity.MEDIUM.name)
            hapticIntensity = HapticIntensity.entries.firstOrNull { it.name == savedIntensity }
                ?: HapticIntensity.MEDIUM
            keyboardTheme = currentTheme
            keyFontSizeSp = prefs.getInt(KEY_FONT_SIZE_SP, 15).coerceIn(12, 22).toFloat()
        }

        updateAutoShift()
        renderAll()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        keyboardView?.dismissPopups()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )
        renderAnywaaSuggestions()
    }

    override fun onDestroy() {
        keyboardView?.dismissPopups()
        super.onDestroy()
    }

    private fun switchLanguage(language: KeyboardLanguage) {
        currentLanguage = language
        emojiMode = false
        currentLayer = KeyboardLayer.LETTERS
        amharicPageTwo = false
        lastCommittedWasAmharicBase = false
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
        updateAutoShift()
        renderAll()
    }

    override fun onLanguageSwitch() {
        val next = when (currentLanguage) {
            KeyboardLanguage.ANYWAA -> KeyboardLanguage.ENGLISH
            KeyboardLanguage.ENGLISH -> KeyboardLanguage.AMHARIC
            KeyboardLanguage.AMHARIC -> KeyboardLanguage.ANYWAA
        }
        switchLanguage(next)
    }

    internal fun insertUnicodeText(
        rawText: String,
        replacePreviousCodePoint: Boolean = false
    ): Boolean {
        val ic: InputConnection = currentInputConnection ?: return false
        val safeText = normalizeUnicodeForAndroid(rawText)
        if (safeText.isEmpty()) return false

        ic.beginBatchEdit()
        return try {
            ic.finishComposingText()

            if (replacePreviousCodePoint) {
                val deleted = ic.deleteSurroundingTextInCodePoints(1, 0)
                if (!deleted) {
                    ic.deleteSurroundingText(1, 0)
                }
            }

            var committed = ic.commitText(safeText, 1)
            if (!committed && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                val fallbackEvent = KeyEvent(System.currentTimeMillis(), safeText, -1, 0)
                committed = ic.sendKeyEvent(fallbackEvent)
            }
            committed
        } finally {
            ic.endBatchEdit()
        }
    }

    private fun playKeyClickSound(effectType: Int = AudioManager.FX_KEYPRESS_STANDARD) {
        if (prefs.getBoolean(KEY_CLICK_SOUND, true)) {
            audioManager?.playSoundEffect(effectType)
        }
    }

    private fun recordLocalUsageMetric(token: String, isWordBoundary: Boolean) {
        if (!isPredictionAllowed() && currentLanguage == KeyboardLanguage.ANYWAA) return
        val total = prefs.getLong(KEY_TOTAL_KEYS, 0L) + 1L
        val editor = prefs.edit().putLong(KEY_TOTAL_KEYS, total)

        if (currentLanguage == KeyboardLanguage.ANYWAA && isWordBoundary) {
            editor.putLong(KEY_ANYWAA_WORDS, prefs.getLong(KEY_ANYWAA_WORDS, 0L) + 1L)
        }

        val normalized = token.trim().lowercase()
        if (currentLanguage == KeyboardLanguage.ANYWAA && normalized.isNotEmpty() && normalized.length <= 2) {
            val rawJson = prefs.getString(KEY_CHAR_FREQS, "{}") ?: "{}"
            val freqs = try { JSONObject(rawJson) } catch (_: Exception) { JSONObject() }
            freqs.put(normalized, freqs.optInt(normalized, 0) + 1)
            editor.putString(KEY_CHAR_FREQS, freqs.toString())
        }
        editor.apply()
    }

    override fun onTextInput(text: String, keySpec: KeySpec) {
        if (currentInputConnection == null) return

        val soundEffect = if (keySpec.type == KeyType.SPACE) {
            AudioManager.FX_KEYPRESS_SPACEBAR
        } else {
            AudioManager.FX_KEYPRESS_STANDARD
        }
        playKeyClickSound(soundEffect)

        val isWordBoundary = text == " " || text == "." || text == "," || text == "!" || text == "?"
        recordLocalUsageMetric(keySpec.primary, isWordBoundary)

        if (currentLanguage == KeyboardLanguage.AMHARIC &&
            currentLayer == KeyboardLayer.LETTERS &&
            KeyboardLayouts.amharicFidelOrders.containsKey(keySpec.primary) &&
            text == keySpec.primary
        ) {
            lastAmharicBase = keySpec.primary
            lastCommittedWasAmharicBase = insertUnicodeText(text)
            renderAmharicOrderBar()
            return
        }

        lastCommittedWasAmharicBase = false

        if (isPredictionAllowed() && isWordBoundary) {
            val (currentWord, previousWord) = extractWordContextBeforeCursor()
            if (currentWord.isNotEmpty()) {
                val correction = anywaaDictionary.findAutoCorrectCandidate(currentWord, previousWord)
                if (correction != null) {
                    replacePrecedingTokenAndInsert(currentWord, correction, text)
                    anywaaDictionary.recordUserWord(correction, previousWord)
                } else {
                    insertUnicodeText(text)
                    anywaaDictionary.recordUserWord(currentWord, previousWord)
                }
            } else {
                insertUnicodeText(text)
            }
        } else {
            insertUnicodeText(text)
        }

        if (shiftState == ShiftState.ON && text != " ") {
            shiftState = ShiftState.OFF
            renderKeyboard()
        } else if (text == " " || text == "." || text == "!" || text == "?") {
            val previousShift = shiftState
            updateAutoShift()
            if (shiftState != previousShift) {
                renderKeyboard()
            }
        }

        renderAnywaaSuggestions()
    }

    override fun onBackspace() {
        val ic = currentInputConnection ?: return
        playKeyClickSound(AudioManager.FX_KEYPRESS_DELETE)
        lastCommittedWasAmharicBase = false

        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            val deleted = ic.deleteSurroundingTextInCodePoints(1, 0)
                || ic.deleteSurroundingText(1, 0)
            if (!deleted) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            }
        }

        val previousShift = shiftState
        updateAutoShift()
        if (shiftState != previousShift) {
            renderKeyboard()
        }
        renderAnywaaSuggestions()
    }

    override fun onEnter() {
        val ic = currentInputConnection ?: return
        playKeyClickSound(AudioManager.FX_KEYPRESS_RETURN)
        lastCommittedWasAmharicBase = false

        if (isPredictionAllowed()) {
            val (currentWord, previousWord) = extractWordContextBeforeCursor()
            if (currentWord.isNotEmpty()) {
                anywaaDictionary.recordUserWord(currentWord, previousWord)
            }
        }

        val editorInfo = currentInputEditorInfo
        val action = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val noEnterAction = ((editorInfo?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0

        if (!noEnterAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }

        val previousShift = shiftState
        updateAutoShift()
        if (shiftState != previousShift) {
            renderKeyboard()
        }
        renderAnywaaSuggestions()
    }

    override fun onShiftToggle(isDoubleTap: Boolean) {
        if (currentLayer == KeyboardLayer.SYMBOLS_1) {
            currentLayer = KeyboardLayer.SYMBOLS_2
            renderKeyboard()
            return
        }
        if (currentLayer == KeyboardLayer.SYMBOLS_2) {
            currentLayer = KeyboardLayer.SYMBOLS_1
            renderKeyboard()
            return
        }

        shiftState = when {
            isDoubleTap -> ShiftState.CAPS_LOCK
            shiftState == ShiftState.OFF -> ShiftState.ON
            else -> ShiftState.OFF
        }
        renderKeyboard()
    }

    override fun onSymbolsToggle() {
        lastCommittedWasAmharicBase = false
        currentLayer = if (currentLayer == KeyboardLayer.LETTERS) {
            KeyboardLayer.SYMBOLS_1
        } else {
            KeyboardLayer.LETTERS
        }
        renderAll()
    }

    override fun onAmharicPageToggle() {
        amharicPageTwo = !amharicPageTwo
        lastCommittedWasAmharicBase = false
        renderKeyboard()
    }

    private fun updateAutoShift() {
        if (currentLanguage == KeyboardLanguage.AMHARIC || currentLayer != KeyboardLayer.LETTERS) {
            shiftState = ShiftState.OFF
            return
        }
        if (shiftState == ShiftState.CAPS_LOCK) return

        val autoCaps = prefs.getBoolean(KEY_AUTO_CAPS, true)
        if (!autoCaps) {
            shiftState = ShiftState.OFF
            return
        }

        val editorInfo = currentInputEditorInfo
        val ic = currentInputConnection
        if (editorInfo != null && ic != null && editorInfo.inputType != InputType.TYPE_NULL) {
            val caps = ic.getCursorCapsMode(editorInfo.inputType)
            shiftState = if (caps != 0) ShiftState.ON else ShiftState.OFF
        } else {
            shiftState = ShiftState.OFF
        }
    }

    private fun resolveEnterLabel(): String {
        val editorInfo = currentInputEditorInfo ?: return "↵"
        val noEnterAction = (editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (noEnterAction) return "↵"

        return when (editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "↵"
        }
    }

    private fun renderAll() {
        applyThemeChrome()
        renderLanguageTabs()
        renderAnywaaSuggestions()
        renderAmharicOrderBar()
        if (emojiMode) {
            keyboardView?.visibility = View.GONE
            emojiPanel?.visibility = View.VISIBLE
            renderEmojiPanel()
        } else {
            emojiPanel?.visibility = View.GONE
            keyboardView?.visibility = View.VISIBLE
            renderKeyboard()
        }
    }

    private fun applyThemeChrome() {
        val (canvasBg, headerBg, dividerColor) = when (currentTheme) {
            KeyboardTheme.DEFAULT_GREEN -> Triple("#EEF2EE", "#FFFFFF", "#D6DDD7")
            KeyboardTheme.MODERN_DARK -> Triple("#121915", "#19231D", "#2A3930")
            KeyboardTheme.HIGH_CONTRAST -> Triple("#000000", "#000000", "#FFFFFF")
        }
        keyboardRootContainer?.setBackgroundColor(Color.parseColor(canvasBg))
        languageHeaderBar?.setBackgroundColor(Color.parseColor(headerBg))
        anywaaSuggestionBar?.setBackgroundColor(Color.parseColor(headerBg))
        keyboardDivider?.setBackgroundColor(Color.parseColor(dividerColor))
    }

    private fun isPredictionAllowed(): Boolean {
        if (emojiMode || currentLanguage != KeyboardLanguage.ANYWAA || currentLayer != KeyboardLayer.LETTERS) {
            return false
        }
        if (!prefs.getBoolean(KEY_AUTO_CORRECT, true)) return false

        val inputType = currentInputEditorInfo?.inputType ?: return true
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val noSuggestions = (inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0
        if (noSuggestions) return false

        if (inputClass == InputType.TYPE_CLASS_TEXT) {
            val isPassword = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            if (isPassword) return false
        } else if (inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        ) {
            return false
        }

        return true
    }

    private fun isAnywaaWordChar(ch: Char): Boolean {
        return ch.isLetter() || ch == '\'' || ch == '’'
    }

    private fun extractWordContextBeforeCursor(): Pair<String, String?> {
        val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString()
            ?: return "" to null
        if (before.isEmpty()) return "" to null

        var idx = before.length - 1
        val currentEnd = before.length
        while (idx >= 0 && isAnywaaWordChar(before[idx])) {
            idx--
        }
        val currentWord = before.substring(idx + 1, currentEnd)

        while (idx >= 0 && !isAnywaaWordChar(before[idx])) {
            idx--
        }
        val prevEnd = idx + 1
        while (idx >= 0 && isAnywaaWordChar(before[idx])) {
            idx--
        }
        val previousWord = if (prevEnd > idx + 1) {
            before.substring(idx + 1, prevEnd)
        } else {
            null
        }

        return currentWord to previousWord
    }

    private fun replacePrecedingTokenAndInsert(
        oldToken: String,
        replacement: String,
        suffix: String
    ): Boolean {
        val ic = currentInputConnection ?: return false
        val safeReplacement = normalizeUnicodeForAndroid(replacement + suffix)
        if (safeReplacement.isEmpty()) return false

        ic.beginBatchEdit()
        return try {
            ic.finishComposingText()
            val codePointCount = oldToken.codePointCount(0, oldToken.length)
            if (codePointCount > 0) {
                val deleted = ic.deleteSurroundingTextInCodePoints(codePointCount, 0)
                if (!deleted) {
                    ic.deleteSurroundingText(oldToken.length, 0)
                }
            }
            var committed = ic.commitText(safeReplacement, 1)
            if (!committed && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                val fallbackEvent = KeyEvent(System.currentTimeMillis(), safeReplacement, -1, 0)
                committed = ic.sendKeyEvent(fallbackEvent)
            }
            committed
        } finally {
            ic.endBatchEdit()
        }
    }

    private fun makePillBg(fillHex: String, strokeHex: String? = null): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(6).toFloat()
            setColor(Color.parseColor(fillHex))
            if (strokeHex != null) setStroke(dpToPx(1), Color.parseColor(strokeHex))
        }
    }

    private fun renderAnywaaSuggestions() {
        val bar = anywaaSuggestionBar ?: return
        if (!isPredictionAllowed()) {
            bar.visibility = View.GONE
            return
        }

        bar.visibility = View.VISIBLE
        bar.removeAllViews()

        val (currentWord, previousWord) = extractWordContextBeforeCursor()
        val suggestions = anywaaDictionary.suggestWords(
            currentPrefix = currentWord,
            previousWord = previousWord,
            maxResults = 3
        )

        val palette = AnywaaKeyboardView.ThemePalette.forTheme(currentTheme)

        for ((index, suggestion) in suggestions.withIndex()) {
            val isHighlighted = suggestion.isAutoCorrect && index == 0
            val chipBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(6).toFloat()
                setColor(if (isHighlighted) palette.keySpecialBg else palette.keyNormalBg)
                setStroke(dpToPx(1), if (isHighlighted) palette.keySpecialStroke else palette.keyNormalStroke)
            }

            val chip = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                ).apply {
                    marginStart = 4
                    marginEnd = 4
                    topMargin = 4
                    bottomMargin = 4
                }
                text = suggestion.word
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = if (isHighlighted) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (isHighlighted) palette.textSpecial else palette.textPrimary)
                background = chipBg

                setOnClickListener {
                    playKeyClickSound(AudioManager.FX_KEYPRESS_STANDARD)
                    if (currentWord.isNotEmpty()) {
                        replacePrecedingTokenAndInsert(currentWord, suggestion.word, " ")
                    } else {
                        insertUnicodeText(suggestion.word + " ")
                    }
                    anywaaDictionary.recordUserWord(suggestion.word, previousWord)
                    recordLocalUsageMetric(suggestion.word, true)

                    val previousShift = shiftState
                    if (shiftState == ShiftState.ON) {
                        shiftState = ShiftState.OFF
                    } else {
                        updateAutoShift()
                    }
                    if (shiftState != previousShift) {
                        renderKeyboard()
                    }
                    renderAnywaaSuggestions()
                }
            }
            bar.addView(chip)
        }
    }

    private fun renderLanguageTabs() {
        updateTabStyle(tabAnywaa, !emojiMode && currentLanguage == KeyboardLanguage.ANYWAA)
        updateTabStyle(tabEnglish, !emojiMode && currentLanguage == KeyboardLanguage.ENGLISH)
        updateTabStyle(tabAmharic, !emojiMode && currentLanguage == KeyboardLanguage.AMHARIC)
        updateTabStyle(tabEmoji, emojiMode)
    }

    private fun updateTabStyle(tab: TextView?, active: Boolean) {
        if (tab == null) return
        val (activeFill, activeText, inactiveFill, inactiveText) = when (currentTheme) {
            KeyboardTheme.DEFAULT_GREEN -> listOf("#0E7C3A", "#FFFFFF", "#EEF2EE", "#152018")
            KeyboardTheme.MODERN_DARK -> listOf("#159949", "#FFFFFF", "#233128", "#DDE6DF")
            KeyboardTheme.HIGH_CONTRAST -> listOf("#FFE600", "#000000", "#1C1C1C", "#FFFFFF")
        }
        tab.background = makePillBg(if (active) activeFill else inactiveFill)
        tab.setTextColor(Color.parseColor(if (active) activeText else inactiveText))
    }

    private fun renderAmharicOrderBar() {
        val bar = amharicOrderBar ?: return
        if (emojiMode || currentLanguage != KeyboardLanguage.AMHARIC || currentLayer != KeyboardLayer.LETTERS) {
            bar.visibility = View.GONE
            return
        }

        bar.visibility = View.VISIBLE
        bar.removeAllViews()

        val palette = AnywaaKeyboardView.ThemePalette.forTheme(currentTheme)
        bar.setBackgroundColor(palette.keySpecialBg)

        val orders = KeyboardLayouts.amharicFidelOrders[lastAmharicBase]
            ?: KeyboardLayouts.amharicFidelOrders["ሀ"].orEmpty()

        for (glyph in orders) {
            val btnBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(6).toFloat()
                setColor(palette.keyNormalBg)
                setStroke(dpToPx(1), palette.keyNormalStroke)
            }
            val btn = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                ).apply {
                    marginStart = 4
                    marginEnd = 4
                    topMargin = 4
                    bottomMargin = 4
                }
                text = glyph
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(palette.textSpecial)
                background = btnBg

                setOnClickListener {
                    val shouldReplace = lastCommittedWasAmharicBase
                    lastCommittedWasAmharicBase = false
                    insertUnicodeText(glyph, replacePreviousCodePoint = shouldReplace)
                }
            }
            bar.addView(btn)
        }
    }

    private fun renderEmojiPanel() {
        val catBar = emojiCategoryBar ?: return
        val grid = emojiGridContainer ?: return
        val bottom = emojiBottomRow ?: return

        val palette = AnywaaKeyboardView.ThemePalette.forTheme(currentTheme)
        catBar.removeAllViews()
        grid.removeAllViews()
        bottom.removeAllViews()

        EMOJI_CATEGORIES.forEachIndexed { idx, (label, _) ->
            val selected = idx == emojiCategoryIndex
            val tab = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                    marginStart = 3
                    marginEnd = 3
                }
                text = label
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (selected) palette.textSpecial else palette.textSecondary)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpToPx(6).toFloat()
                    setColor(if (selected) palette.keySpecialBg else palette.keyNormalBg)
                    setStroke(dpToPx(1), if (selected) palette.keySpecialStroke else palette.keyNormalStroke)
                }
                setOnClickListener {
                    emojiCategoryIndex = idx
                    renderEmojiPanel()
                }
            }
            catBar.addView(tab)
        }

        val emojis = EMOJI_CATEGORIES[emojiCategoryIndex].second
        val cols = 7
        for (start in emojis.indices step cols) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(42)
                ).apply { topMargin = dpToPx(3) }
            }
            for (c in 0 until cols) {
                val emoji = emojis.getOrNull(start + c)
                val cell = TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                        marginStart = 2
                        marginEnd = 2
                    }
                    text = emoji ?: ""
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                    if (emoji != null) {
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            cornerRadius = dpToPx(6).toFloat()
                            setColor(palette.keyNormalBg)
                        }
                        setOnClickListener {
                            playKeyClickSound(AudioManager.FX_KEYPRESS_STANDARD)
                            insertUnicodeText(emoji)
                        }
                    }
                }
                row.addView(cell)
            }
            grid.addView(row)
        }

        fun makeBottomBtn(label: String, weight: Float, bg: Int, textColor: Int, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, weight).apply {
                    marginStart = 3
                    marginEnd = 3
                }
                text = label
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textColor)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpToPx(7).toFloat()
                    setColor(bg)
                    setStroke(dpToPx(1), palette.keyNormalStroke)
                }
                setOnClickListener { onClick() }
            }
        }

        bottom.addView(makeBottomBtn("ABC", 1.4f, palette.keyModifierBg, palette.textPrimary) {
            emojiMode = false
            renderAll()
        })
        bottom.addView(makeBottomBtn("Space", 3.6f, palette.keyNormalBg, palette.textSecondary) {
            playKeyClickSound(AudioManager.FX_KEYPRESS_SPACEBAR)
            insertUnicodeText(" ")
        })
        bottom.addView(makeBottomBtn("⌫", 1.3f, palette.keyModifierBg, palette.textPrimary) {
            onBackspace()
        })
        bottom.addView(makeBottomBtn(resolveEnterLabel(), 1.5f, palette.keyEnterBg, palette.textOnEnter) {
            onEnter()
        })
    }

    private fun renderKeyboard() {
        val rows = KeyboardLayouts.getRows(
            language = currentLanguage,
            layer = currentLayer,
            amharicPageTwo = amharicPageTwo,
            enterLabel = resolveEnterLabel()
        )
        keyboardView?.render(rows, shiftState)
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
