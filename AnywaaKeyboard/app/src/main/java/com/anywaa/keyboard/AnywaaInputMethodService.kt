```kotlin
package com.anywaa.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AnywaaInputMethodService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var prefs: KeyboardPrefs
    private lateinit var dictionary: AnywaaDictionary
    private val audioManager by lazy { getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    private val systemClipboard by lazy { getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    val activeTheme = mutableStateOf(KeyboardTheme.DARK)
    val currentLanguage = mutableStateOf(KeyboardLanguage.ANYWAA)
    val shiftState = mutableStateOf(ShiftState.ON)
    val forceSymbolsPanel = mutableStateOf(false)
    val currentSuggestions = mutableStateListOf<String>()
    val clipboardHistory = mutableStateListOf<ClipItem>()
    private var currentPrefix = ""
    private var rootComposeView: ComposeView? = null

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        activeTheme.value = prefs.theme
    }

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        val clipText = systemClipboard.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
        if (!clipText.isNullOrEmpty() && clipboardHistory.none { it.text == clipText }) {
            clipboardHistory.add(0, ClipItem(clipText))
            if (clipboardHistory.size > 15) {
                val unpinnedIndex = clipboardHistory.indexOfLast { !it.isPinned }
                if (unpinnedIndex != -1) clipboardHistory.removeAt(unpinnedIndex)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        prefs = KeyboardPrefs(this)
        activeTheme.value = prefs.theme
        prefs.prefs.registerOnSharedPreferenceChangeListener(prefListener)

        dictionary = AnywaaDictionary(this)
        serviceScope.launch { dictionary.initialize() }

        systemClipboard.addPrimaryClipChangedListener(clipListener)
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@AnywaaInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@AnywaaInputMethodService)
            setContent {
                KeyboardScreen(
                    theme = activeTheme.value,
                    language = currentLanguage.value,
                    shiftState = shiftState.value,
                    forceSymbolsPanel = forceSymbolsPanel.value,
                    suggestions = currentSuggestions,
                    clipboardItems = clipboardHistory,
                    onKeyPress = { text -> handleKeyPress(text) },
                    onBackspace = { handleBackspace() },
                    onEnter = { handleEnter() },
                    onShiftTap = {
                        triggerFeedback()
                        shiftState.value = when (shiftState.value) {
                            ShiftState.OFF -> ShiftState.ON
                            ShiftState.ON, ShiftState.CAPS_LOCK -> ShiftState.OFF
                        }
                    },
                    onShiftDoubleTap = {
                        triggerFeedback()
                        shiftState.value = ShiftState.CAPS_LOCK
                    },
                    onCycleLanguage = {
                        triggerFeedback()
                        currentLanguage.value = when (currentLanguage.value) {
                            KeyboardLanguage.ANYWAA -> KeyboardLanguage.ENGLISH
                            KeyboardLanguage.ENGLISH -> KeyboardLanguage.AMHARIC
                            KeyboardLanguage.AMHARIC -> KeyboardLanguage.ANYWAA
                        }
                        refreshSuggestions()
                    },
                    onSuggestionClick = { word -> acceptSuggestion(word) },
                    onCursorMove = { dir -> moveCursor(dir) },
                    onTogglePinClip = { item ->
                        val idx = clipboardHistory.indexOf(item)
                        if (idx != -1) clipboardHistory[idx] = item.copy(isPinned = !item.isPinned)
                    }
                )
            }
        }
        rootComposeView = view
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        activeTheme.value = prefs.theme

        val inputClass = info?.inputType?.and(InputType.TYPE_MASK_CLASS)
        forceSymbolsPanel.value = (inputClass == InputType.TYPE_CLASS_NUMBER ||
                inputClass == InputType.TYPE_CLASS_PHONE ||
                inputClass == InputType.TYPE_CLASS_DATETIME)

        checkAutoCaps()
        refreshSuggestions()
    }

    private fun handleKeyPress(text: String) {
        triggerFeedback()
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)

        if (text == " " || text in listOf(".", ",", "!", "?", ";", ":")) {
            if (currentPrefix.isNotBlank()) dictionary.recordCommittedWord(currentPrefix)
            currentPrefix = ""
            currentSuggestions.clear()
            checkAutoCaps()
        } else {
            if (shiftState.value == ShiftState.ON && currentLanguage.value != KeyboardLanguage.AMHARIC) {
                shiftState.value = ShiftState.OFF
            }
            refreshSuggestions()
        }
    }

    private fun handleBackspace() {
        triggerFeedback()
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
        refreshSuggestions()
        checkAutoCaps()
    }

    private fun handleEnter() {
        triggerFeedback()
        val ic = currentInputConnection ?: return
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        currentPrefix = ""
        currentSuggestions.clear()
        checkAutoCaps()
    }

    private fun acceptSuggestion(word: String) {
        triggerFeedback()
        val ic = currentInputConnection ?: return
        ic.beginBatchEdit()
        if (currentPrefix.isNotEmpty()) ic.deleteSurroundingText(currentPrefix.length, 0)
        ic.commitText("$word ", 1)
        ic.endBatchEdit()

        dictionary.recordCommittedWord(word)
        currentPrefix = ""
        currentSuggestions.clear()
        checkAutoCaps()
    }

    private fun moveCursor(direction: Int) {
        val ic = currentInputConnection ?: return
        val keyCode = if (direction > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun checkAutoCaps() {
        if (shiftState.value == ShiftState.CAPS_LOCK) return
        if (!prefs.autoCapitalize || currentLanguage.value == KeyboardLanguage.AMHARIC) return
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(5, 0)?.toString().orEmpty()
        val shouldCap = before.isEmpty() || before.endsWith(". ") || before.endsWith("! ") || before.endsWith("? ") || before.endsWith("\n")
        shiftState.value = if (shouldCap) ShiftState.ON else ShiftState.OFF
    }

    private fun refreshSuggestions() {
        val ic = currentInputConnection ?: return
        val beforeCursor = ic.getTextBeforeCursor(30, 0)?.toString().orEmpty()
        val activeWord = beforeCursor.takeLastWhile { char ->
            char.isLetter() || char in listOf('Ä', 'ä', 'Ë', 'ë', 'Ï', 'ï', 'Ö', 'ö', 'Ø', 'ø')
        }
        currentPrefix = activeWord
        currentSuggestions.clear()
        if (activeWord.isNotEmpty()) {
            currentSuggestions.addAll(dictionary.suggest(activeWord, currentLanguage.value, 3))
        }
    }

    private fun triggerFeedback() {
        if (prefs.vibrationEnabled) {
            rootComposeView?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (prefs.soundEnabled) {
            audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.5f)
        }
