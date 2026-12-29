
package com.anywaa.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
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
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AnywaaInputMethodService :
    InputMethodService(),
    LifecycleOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController =
        SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private lateinit var prefs: KeyboardPrefs
    private lateinit var dictionary: AnywaaDictionary

    private val audioManager by lazy {
        getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    private val systemClipboard by lazy {
        getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    val activeTheme = mutableStateOf(KeyboardTheme.DARK)
    val currentLanguage = mutableStateOf(KeyboardLanguage.ANYWAA)
    val shiftState = mutableStateOf(ShiftState.ON)
    val forceSymbolsPanel = mutableStateOf(false)

    val currentSuggestions = mutableStateListOf<String>()
    val clipboardHistory = mutableStateListOf<ClipItem>()

    private var currentPrefix = ""
    private var previousWord = ""

    private val isPrivateInput = mutableStateOf(false)

    private var rootComposeView: ComposeView? = null

    private val suggestionHandler = Handler(Looper.getMainLooper())

    private val suggestionRefreshRunnable = Runnable {
        refreshSuggestionsNow()
    }

    private var isBackspaceRepeating = false

    private val backspaceRepeatRunnable = object : Runnable {
        override fun run() {
            if (!isBackspaceRepeating) return

            deleteCharacter()

            suggestionHandler.postDelayed(
                this,
                BACKSPACE_REPEAT_INTERVAL_MS
            )
        }
    }

    private val prefListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            activeTheme.value =
                KeyboardTheme.fromPreference(prefs.theme)
        }

    private val clipListener =
        ClipboardManager.OnPrimaryClipChangedListener {
            if (!isPrivateInput.value) {
                val clipText = systemClipboard.primaryClip
                    ?.getItemAt(0)
                    ?.text
                    ?.toString()
                    ?.trim()

                if (!clipText.isNullOrEmpty() &&
                    clipboardHistory.none { it.text == clipText }
                ) {
                    clipboardHistory.add(0, ClipItem(clipText))

                    if (clipboardHistory.size > 15) {
                        val unpinnedIndex =
                            clipboardHistory.indexOfLast {
                                !it.isPinned
                            }

                        if (unpinnedIndex != -1) {
                            clipboardHistory.removeAt(unpinnedIndex)
                        }
                    }
                }
            }
        }

    override fun onCreate() {
        super.onCreate()

        savedStateRegistryController.performRestore(null)

        lifecycleRegistry.handleLifecycleEvent(
            Lifecycle.Event.ON_CREATE
        )

        prefs = KeyboardPrefs(this)

        activeTheme.value =
            KeyboardTheme.fromPreference(prefs.theme)

        prefs.prefs.registerOnSharedPreferenceChangeListener(
            prefListener
        )

        dictionary = AnywaaDictionary(this)

        serviceScope.launch {
            dictionary.initialize()
        }

        systemClipboard.addPrimaryClipChangedListener(
            clipListener
        )
    }

    override fun onEvaluateInputViewShown(): Boolean = true

    override fun onCreateInputView(): View {
        window.window?.decorView?.apply {
            setViewTreeLifecycleOwner(
                this@AnywaaInputMethodService
            )

            setViewTreeSavedStateRegistryOwner(
                this@AnywaaInputMethodService
            )
        }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(
                this@AnywaaInputMethodService
            )

            setViewTreeSavedStateRegistryOwner(
                this@AnywaaInputMethodService
            )

            setContent {
                KeyboardScreen(
                    theme = activeTheme.value,
                    language = currentLanguage.value,
                    shiftState = shiftState.value,
                    forceSymbolsPanel = forceSymbolsPanel.value,
                    suggestions = currentSuggestions,

                    clipboardItems = if (isPrivateInput.value) {
                        emptyList()
                    } else {
                        clipboardHistory
                    },

                    onKeyPress = { text ->
                        handleKeyPress(text)
                    },

                    onBackspace = {
                        handleBackspace()
                    },

                    onBackspaceLongPressStart = {
                        startBackspaceRepeat()
                    },

                    onBackspaceLongPressEnd = {
                        stopBackspaceRepeat()
                    },

                    onEnter = {
                        handleEnter()
                    },

                    onShiftTap = {
                        triggerFeedback()

                        shiftState.value =
                            when (shiftState.value) {
                                ShiftState.OFF -> ShiftState.ON

                                ShiftState.ON,
                                ShiftState.CAPS_LOCK ->
                                    ShiftState.OFF
                            }
                    },

                    onShiftDoubleTap = {
                        triggerFeedback()
                        shiftState.value = ShiftState.CAPS_LOCK
                    },

                    onCycleLanguage = {
                        triggerFeedback()

                        currentLanguage.value =
                            when (currentLanguage.value) {
                                KeyboardLanguage.ANYWAA ->
                                    KeyboardLanguage.ENGLISH

                                KeyboardLanguage.ENGLISH ->
                                    KeyboardLanguage.AMHARIC

                                KeyboardLanguage.AMHARIC ->
                                    KeyboardLanguage.ANYWAA
                            }

                        currentPrefix = ""
                        currentSuggestions.clear()

                        refreshSuggestions()
                    },

                    onSuggestionClick = { word ->
                        acceptSuggestion(word)
                    },

                    onCursorMove = { direction ->
                        moveCursor(direction)
                    },

                    onTogglePinClip = { item ->
                        val index =
                            clipboardHistory.indexOfFirst {
                                it.text == item.text
                            }

                        if (index != -1) {
                            clipboardHistory[index] =
                                clipboardHistory[index].copy(
                                    isPinned = !clipboardHistory[index].isPinned
                                )
                        }
                    },

                    // DELETE ONE CLIPBOARD ITEM
                    onDeleteClip = { item ->
                        triggerFeedback()

                        val index =
                            clipboardHistory.indexOfFirst {
                                it.text == item.text
                            }

                        if (index != -1) {
                            clipboardHistory.removeAt(index)
                        }
                    }
                )
            }
        }

        rootComposeView = view

        return view
    }

    override fun onStartInput(
        info: EditorInfo?,
        restarting: Boolean
    ) {
        super.onStartInput(info, restarting)

        val inputType = info?.inputType ?: InputType.TYPE_NULL

        val inputClass =
            inputType and InputType.TYPE_MASK_CLASS

        val variation =
            inputType and InputType.TYPE_MASK_VARIATION

        val isPassword =
            (
                inputClass == InputType.TYPE_CLASS_TEXT &&
                    variation in setOf(
                        InputType.TYPE_TEXT_VARIATION_PASSWORD,
                        InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                        InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    )
                ) ||
                (
                    inputClass == InputType.TYPE_CLASS_NUMBER &&
                        variation ==
                        InputType.TYPE_NUMBER_VARIATION_PASSWORD
                    )

        val disablesPersonalizedLearning =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                ((info?.imeOptions ?: 0) and
                    EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0

        isPrivateInput.value =
            isPassword || disablesPersonalizedLearning

        currentPrefix = ""
        previousWord = ""
        currentSuggestions.clear()

        suggestionHandler.removeCallbacks(
            suggestionRefreshRunnable
        )

        if (isPrivateInput.value) {
            currentSuggestions.clear()
        }
    }

    override fun onStartInputView(
        info: EditorInfo?,
        restarting: Boolean
    ) {
        super.onStartInputView(info, restarting)

        if (lifecycleRegistry.currentState ==
            Lifecycle.State.CREATED
        ) {
            lifecycleRegistry.handleLifecycleEvent(
                Lifecycle.Event.ON_START
            )
        }

        if (lifecycleRegistry.currentState ==
            Lifecycle.State.STARTED
        ) {
            lifecycleRegistry.handleLifecycleEvent(
                Lifecycle.Event.ON_RESUME
            )
        }

        activeTheme.value =
            KeyboardTheme.fromPreference(prefs.theme)

        val inputClass =
            info?.inputType?.and(InputType.TYPE_MASK_CLASS)

        forceSymbolsPanel.value =
            inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE ||
            inputClass == InputType.TYPE_CLASS_DATETIME

        checkAutoCaps()
        refreshSuggestions()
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

        if (oldSelStart != newSelStart ||
            oldSelEnd != newSelEnd
        ) {
            refreshSuggestions()
            checkAutoCaps()
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        stopBackspaceRepeat()

        suggestionHandler.removeCallbacks(
            suggestionRefreshRunnable
        )

        if (lifecycleRegistry.currentState ==
            Lifecycle.State.RESUMED
        ) {
            lifecycleRegistry.handleLifecycleEvent(
                Lifecycle.Event.ON_PAUSE
            )
        }

        if (lifecycleRegistry.currentState ==
            Lifecycle.State.STARTED
        ) {
            lifecycleRegistry.handleLifecycleEvent(
                Lifecycle.Event.ON_STOP
            )
        }

        super.onFinishInputView(finishingInput)
    }

    private fun handleKeyPress(text: String) {
        if (text.isEmpty()) return

        triggerFeedback()

        val ic = currentInputConnection ?: return

        val beforeCursor = ic.getTextBeforeCursor(64, 0)
            ?.toString()
            .orEmpty()

        val wordBefore = beforeCursor
            .takeLastWhile { it.isLetter() }

        val contextWord = beforeCursor
            .dropLast(wordBefore.length)
            .trimEnd()
            .takeLastWhile { it.isLetter() }

        ic.commitText(text, 1)

        val isSeparator =
            text.all { !it.isLetterOrDigit() }

        if (isSeparator) {
            if (!isPrivateInput.value &&
                wordBefore.isNotBlank()
            ) {
                dictionary.recordUserWord(
                    wordBefore,
                    contextWord,
                    currentLanguage.value
                )

                previousWord = wordBefore
            }

            currentPrefix = ""

            checkAutoCaps()
            refreshSuggestions()

        } else {
            if (shiftState.value == ShiftState.ON &&
                currentLanguage.value !=
                KeyboardLanguage.AMHARIC
            ) {
                shiftState.value = ShiftState.OFF
            }

            refreshSuggestions()
        }
    }

    private fun handleBackspace() {
        triggerFeedback()
        deleteCharacter()
    }

    private fun deleteCharacter() {
        val ic = currentInputConnection ?: return

        if (!ic.deleteSurroundingTextInCodePoints(1, 0)) {
            ic.deleteSurroundingText(1, 0)
        }

        refreshSuggestions()
        checkAutoCaps()
    }

    private fun startBackspaceRepeat() {
        if (isBackspaceRepeating) return

        isBackspaceRepeating = true

        handleBackspace()

        suggestionHandler.removeCallbacks(
            backspaceRepeatRunnable
        )

        suggestionHandler.postDelayed(
            backspaceRepeatRunnable,
            BACKSPACE_INITIAL_REPEAT_DELAY_MS
        )
    }

    private fun stopBackspaceRepeat() {
        isBackspaceRepeating = false

        suggestionHandler.removeCallbacks(
            backspaceRepeatRunnable
        )
    }

    private fun handleEnter() {
        triggerFeedback()

        val ic = currentInputConnection ?: return

        val beforeCursor = ic.getTextBeforeCursor(64, 0)
            ?.toString()
            .orEmpty()

        val wordBefore = beforeCursor
            .takeLastWhile { it.isLetter() }

        val contextWord = beforeCursor
            .dropLast(wordBefore.length)
            .trimEnd()
            .takeLastWhile { it.isLetter() }

        if (!isPrivateInput.value &&
            wordBefore.isNotBlank()
        ) {
            dictionary.recordUserWord(
                wordBefore,
                contextWord,
                currentLanguage.value
            )

            previousWord = wordBefore
        }

        val info = currentInputEditorInfo

        val action =
            (info?.imeOptions ?: 0) and
                EditorInfo.IME_MASK_ACTION

        val hasNoEnterAction =
            ((info?.imeOptions ?: 0) and
                EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0

        var actionHandled = false

        if (!hasNoEnterAction) {
            if (action != EditorInfo.IME_ACTION_NONE &&
                action != EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                actionHandled = ic.performEditorAction(action)
            } else if (info?.actionLabel != null &&
                info.actionId != 0
            ) {
                actionHandled =
                    ic.performEditorAction(info.actionId)
            }
        }

        if (!actionHandled) {
            ic.sendKeyEvent(
                KeyEvent(
                    KeyEvent.ACTION_DOWN,
                    KeyEvent.KEYCODE_ENTER
                )
            )

            ic.sendKeyEvent(
                KeyEvent(
                    KeyEvent.ACTION_UP,
                    KeyEvent.KEYCODE_ENTER
                )
            )
        }

        currentPrefix = ""
        currentSuggestions.clear()

        checkAutoCaps()
        refreshSuggestions()
    }

    private fun acceptSuggestion(word: String) {
        triggerFeedback()

        val ic = currentInputConnection ?: return

        ic.beginBatchEdit()

        try {
            if (currentPrefix.isNotEmpty()) {
                val codePointCount =
                    currentPrefix.codePointCount(
                        0,
                        currentPrefix.length
                    )

                if (!ic.deleteSurroundingTextInCodePoints(
                        codePointCount,
                        0
                    )
                ) {
                    ic.deleteSurroundingText(
                        currentPrefix.length,
                        0
                    )
                }
            }

            ic.commitText("$word ", 1)

        } finally {
            ic.endBatchEdit()
        }

        if (!isPrivateInput.value) {
            dictionary.recordUserWord(
                word,
                previousWord,
                currentLanguage.value
            )
        }

        previousWord = word
        currentPrefix = ""

        checkAutoCaps()
        refreshSuggestions()
    }

    private fun moveCursor(direction: Int) {
        val ic = currentInputConnection ?: return

        val keyCode =
            if (direction > 0) {
                KeyEvent.KEYCODE_DPAD_RIGHT
            } else {
                KeyEvent.KEYCODE_DPAD_LEFT
            }

        ic.sendKeyEvent(
            KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        )

        ic.sendKeyEvent(
            KeyEvent(KeyEvent.ACTION_UP, keyCode)
        )

        refreshSuggestions()
    }

    private fun checkAutoCaps() {
        if (shiftState.value == ShiftState.CAPS_LOCK) return
        if (!prefs.autoCapitalize) return
        if (currentLanguage.value ==
            KeyboardLanguage.AMHARIC
        ) return

        val ic = currentInputConnection ?: return

        val before = ic.getTextBeforeCursor(5, 0)
            ?.toString()
            .orEmpty()

        val shouldCap =
            before.isEmpty() ||
            before.endsWith(". ") ||
            before.endsWith("! ") ||
            before.endsWith("? ") ||
            before.endsWith("\n")

        shiftState.value =
            if (shouldCap) {
                ShiftState.ON
            } else {
                ShiftState.OFF
            }
    }

    private fun refreshSuggestions() {
        suggestionHandler.removeCallbacks(
            suggestionRefreshRunnable
        )

        suggestionHandler.postDelayed(
            suggestionRefreshRunnable,
            SUGGESTION_REFRESH_DELAY_MS
        )
    }

    private fun refreshSuggestionsNow() {
        if (isPrivateInput.value) {
            currentPrefix = ""
            currentSuggestions.clear()
            return
        }

        val ic = currentInputConnection ?: return

        val beforeCursor = ic.getTextBeforeCursor(30, 0)
            ?.toString()
            .orEmpty()

        val activeWord = beforeCursor
            .takeLastWhile { char ->
                char.isLetter()
            }

        val textBeforeActiveWord =
            if (activeWord.isEmpty()) {
                beforeCursor
            } else {
                beforeCursor.dropLast(activeWord.length)
            }

        previousWord = textBeforeActiveWord
            .trimEnd()
            .takeLastWhile { it.isLetter() }

        currentPrefix = activeWord

        currentSuggestions.clear()

        currentSuggestions.addAll(
            dictionary.suggestWords(
                currentPrefix = activeWord,
                previousWord = previousWord,
                language = currentLanguage.value,
                maxResults = 3
            ).map { it.word }
        )
    }

    private fun triggerFeedback() {
        if (prefs.vibrationEnabled) {
            rootComposeView?.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP
            )
        }

        if (prefs.soundEnabled) {
            audioManager.playSoundEffect(
                AudioManager.FX_KEYPRESS_STANDARD,
                0.5f
            )
        }
    }

    override fun onDestroy() {
        stopBackspaceRepeat()

        suggestionHandler.removeCallbacks(
            suggestionRefreshRunnable
        )

        prefs.prefs.unregisterOnSharedPreferenceChangeListener(
            prefListener
        )

        systemClipboard.removePrimaryClipChangedListener(
            clipListener
        )

        if (lifecycleRegistry.currentState ==
            Lifecycle.State.RESUMED
        ) {
            lifecycleRegistry.handleLifecycleEvent(
                Lifecycle.Event.ON_PAUSE
            )
        }

        if (lifecycleRegistry.currentState ==
            Lifecycle.State.STARTED
        ) {
            lifecycleRegistry.handleLifecycleEvent(
                Lifecycle.Event.ON_STOP
            )
        }

        lifecycleRegistry.handleLifecycleEvent(
            Lifecycle.Event.ON_DESTROY
        )

        serviceScope.cancel()

        rootComposeView = null

        super.onDestroy()
    }

    companion object {
        private const val SUGGESTION_REFRESH_DELAY_MS = 24L
        private const val BACKSPACE_INITIAL_REPEAT_DELAY_MS = 350L
        private const val BACKSPACE_REPEAT_INTERVAL_MS = 55L

        fun normalizeUnicodeForAndroid(text: String): String =
            java.text.Normalizer.normalize(
                text,
                java.text.Normalizer.Form.NFC
            )
    }
}
