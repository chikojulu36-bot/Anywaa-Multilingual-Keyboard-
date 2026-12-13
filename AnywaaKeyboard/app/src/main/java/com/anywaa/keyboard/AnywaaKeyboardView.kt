package com.anywaa.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import kotlin.math.max
import kotlin.math.min

class AnywaaKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    interface KeyboardListener {
        fun onTextInput(text: String, keySpec: KeySpec)
        fun onBackspace()
        fun onEnter()
        fun onShiftToggle(isDoubleTap: Boolean)
        fun onSymbolsToggle()
        fun onLanguageSwitch()
        fun onAmharicPageToggle()
    }

    data class ThemePalette(
        val keyNormalBg: Int,
        val keyNormalPressed: Int,
        val keyNormalStroke: Int,
        val keySpecialBg: Int,
        val keySpecialPressed: Int,
        val keySpecialStroke: Int,
        val keyModifierBg: Int,
        val keyModifierPressed: Int,
        val keyShiftActiveBg: Int,
        val keyEnterBg: Int,
        val keyEnterPressed: Int,
        val textPrimary: Int,
        val textSecondary: Int,
        val textSpecial: Int,
        val textOnAccent: Int,
        val textOnEnter: Int,
        val popupBg: Int,
        val popupStroke: Int,
        val popupHighlightBg: Int,
        val popupHighlightText: Int
    ) {
        companion object {
            fun forTheme(theme: KeyboardTheme): ThemePalette = when (theme) {
                KeyboardTheme.DEFAULT_GREEN -> ThemePalette(
                    keyNormalBg = Color.parseColor("#FFFFFF"),
                    keyNormalPressed = Color.parseColor("#DCE9E0"),
                    keyNormalStroke = Color.parseColor("#C3CCC5"),
                    keySpecialBg = Color.parseColor("#E9F5EE"),
                    keySpecialPressed = Color.parseColor("#D4EBD9"),
                    keySpecialStroke = Color.parseColor("#B6DEC5"),
                    keyModifierBg = Color.parseColor("#DFE6E0"),
                    keyModifierPressed = Color.parseColor("#CBD5CD"),
                    keyShiftActiveBg = Color.parseColor("#0E7C3A"),
                    keyEnterBg = Color.parseColor("#C81E2B"),
                    keyEnterPressed = Color.parseColor("#9F141F"),
                    textPrimary = Color.parseColor("#152018"),
                    textSecondary = Color.parseColor("#526156"),
                    textSpecial = Color.parseColor("#095B2A"),
                    textOnAccent = Color.parseColor("#FFFFFF"),
                    textOnEnter = Color.parseColor("#FFFFFF"),
                    popupBg = Color.parseColor("#FFFFFF"),
                    popupStroke = Color.parseColor("#0E7C3A"),
                    popupHighlightBg = Color.parseColor("#0E7C3A"),
                    popupHighlightText = Color.parseColor("#FFFFFF")
                )
                KeyboardTheme.MODERN_DARK -> ThemePalette(
                    keyNormalBg = Color.parseColor("#243129"),
                    keyNormalPressed = Color.parseColor("#32453A"),
                    keyNormalStroke = Color.parseColor("#101713"),
                    keySpecialBg = Color.parseColor("#163D26"),
                    keySpecialPressed = Color.parseColor("#1F5234"),
                    keySpecialStroke = Color.parseColor("#24663E"),
                    keyModifierBg = Color.parseColor("#1B251F"),
                    keyModifierPressed = Color.parseColor("#29372F"),
                    keyShiftActiveBg = Color.parseColor("#159949"),
                    keyEnterBg = Color.parseColor("#C81E2B"),
                    keyEnterPressed = Color.parseColor("#9F141F"),
                    textPrimary = Color.parseColor("#F1F6F2"),
                    textSecondary = Color.parseColor("#96A99B"),
                    textSpecial = Color.parseColor("#8EE6AE"),
                    textOnAccent = Color.parseColor("#FFFFFF"),
                    textOnEnter = Color.parseColor("#FFFFFF"),
                    popupBg = Color.parseColor("#1B251F"),
                    popupStroke = Color.parseColor("#159949"),
                    popupHighlightBg = Color.parseColor("#159949"),
                    popupHighlightText = Color.parseColor("#FFFFFF")
                )
                KeyboardTheme.HIGH_CONTRAST -> ThemePalette(
                    keyNormalBg = Color.parseColor("#000000"),
                    keyNormalPressed = Color.parseColor("#242424"),
                    keyNormalStroke = Color.parseColor("#FFFFFF"),
                    keySpecialBg = Color.parseColor("#000000"),
                    keySpecialPressed = Color.parseColor("#262200"),
                    keySpecialStroke = Color.parseColor("#FFE600"),
                    keyModifierBg = Color.parseColor("#1C1C1C"),
                    keyModifierPressed = Color.parseColor("#363636"),
                    keyShiftActiveBg = Color.parseColor("#FFE600"),
                    keyEnterBg = Color.parseColor("#FF3B47"),
                    keyEnterPressed = Color.parseColor("#CC222D"),
                    textPrimary = Color.parseColor("#FFFFFF"),
                    textSecondary = Color.parseColor("#FFE600"),
                    textSpecial = Color.parseColor("#FFE600"),
                    textOnAccent = Color.parseColor("#000000"),
                    textOnEnter = Color.parseColor("#000000"),
                    popupBg = Color.parseColor("#000000"),
                    popupStroke = Color.parseColor("#FFE600"),
                    popupHighlightBg = Color.parseColor("#FFE600"),
                    popupHighlightText = Color.parseColor("#000000")
                )
            }
        }
    }

    var listener: KeyboardListener? = null
    var hapticEnabled: Boolean = true
    var hapticIntensity: HapticIntensity = HapticIntensity.MEDIUM
    var keyboardTheme: KeyboardTheme = KeyboardTheme.DEFAULT_GREEN
    var keyFontSizeSp: Float = 15f

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentRows: List<List<KeySpec>> = emptyList()
    private var currentShiftState: ShiftState = ShiftState.OFF

    private var previewPopup: PopupWindow? = null
    private var longPressPopup: PopupWindow? = null
    private var longPressOptionViews: List<TextView> = emptyList()
    private var longPressOptions: List<String> = emptyList()
    private var selectedLongPressIndex: Int = 0
    private var isLongPressActive: Boolean = false

    private var activeRunnable: Runnable? = null
    private var lastShiftTapTime: Long = 0L

    init {
        orientation = VERTICAL
    }

    fun render(rows: List<List<KeySpec>>, shiftState: ShiftState) {
        currentRows = rows
        currentShiftState = shiftState
        dismissPopups()
        removeAllViews()

        val palette = ThemePalette.forTheme(keyboardTheme)
        val rowHeightPx = computeResponsiveRowHeightPx(rows.size)
        val rowMarginPx = dpToPx(3)
        val keyMarginPx = dpToPx(2)

        for ((rowIndex, rowKeys) in rows.withIndex()) {
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    rowHeightPx
                ).apply {
                    topMargin = if (rowIndex == 0) 0 else rowMarginPx
                }
            }

            val needsSidePadding = rowKeys.size in 7..8 && rowKeys.none { it.type == KeyType.SHIFT }
            if (needsSidePadding) {
                val sidePad = dpToPx(12)
                rowLayout.setPadding(sidePad, 0, sidePad, 0)
            } else if (rowKeys.size == 9 && rowKeys.none { it.type == KeyType.SPECIAL_ANYWAA || it.type == KeyType.BACKSPACE } && rowIndex == 1) {
                val sidePad = dpToPx(8)
                rowLayout.setPadding(sidePad, 0, sidePad, 0)
            }

            for (keySpec in rowKeys) {
                val keyView = createKeyView(keySpec, rowHeightPx, keyMarginPx, palette)
                rowLayout.addView(keyView)
            }

            addView(rowLayout)
        }
    }

    private fun computeResponsiveRowHeightPx(rowCount: Int): Int {
        val config = resources.configuration
        val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE
        val screenWidthDp = config.screenWidthDp
        val baseDp = when {
            isLandscape -> if (rowCount >= 5) 36 else 42
            screenWidthDp >= 600 -> if (rowCount >= 5) 50 else 56
            rowCount >= 5 -> 44
            else -> 50
        }
        return dpToPx(baseDp)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createKeyView(
        keySpec: KeySpec,
        rowHeightPx: Int,
        keyMarginPx: Int,
        palette: ThemePalette
    ): View {
        val container = FrameLayout(context).apply {
            layoutParams = LayoutParams(0, rowHeightPx, keySpec.weight).apply {
                marginStart = keyMarginPx
                marginEnd = keyMarginPx
            }
            isClickable = true
            isFocusable = false
        }

        val (bgDrawable, textColor) = resolveKeyAppearance(keySpec, palette)
        container.background = bgDrawable

        val labelView = TextView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER
            text = keySpec.resolveDisplayLabel(currentShiftState)
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, resolveKeyTextSizeSp(keySpec))
            typeface = if (keySpec.type == KeyType.SPECIAL_ANYWAA ||
                keySpec.type == KeyType.ENTER ||
                keySpec.type == KeyType.SHIFT
            ) {
                Typeface.DEFAULT_BOLD
            } else {
                Typeface.DEFAULT
            }
            isSingleLine = true
        }
        container.addView(labelView)

        if (!keySpec.longPressHint.isNullOrEmpty()) {
            val hintView = TextView(context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP or Gravity.END
                ).apply {
                    topMargin = dpToPx(2)
                    marginEnd = dpToPx(4)
                }
                text = keySpec.longPressHint
                setTextColor(palette.textSecondary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                isSingleLine = true
            }
            container.addView(hintView)
        }

        container.setOnTouchListener { view, event ->
            handleKeyTouch(view, keySpec, event)
            true
        }

        return container
    }

    private fun buildKeySelector(
        normalColor: Int,
        pressedColor: Int,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 1
    ): StateListDrawable {
        val radius = dpToPx(7).toFloat()
        val strokePx = if (strokeColor != null) dpToPx(strokeWidthDp) else 0

        val pressedDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(pressedColor)
            if (strokeColor != null) setStroke(strokePx, strokeColor)
        }
        val normalDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(normalColor)
            if (strokeColor != null) setStroke(strokePx, strokeColor)
        }

        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressedDrawable)
            addState(intArrayOf(), normalDrawable)
        }
    }

    private fun resolveKeyAppearance(keySpec: KeySpec, palette: ThemePalette): Pair<StateListDrawable, Int> {
        val strokeWidth = if (keyboardTheme == KeyboardTheme.HIGH_CONTRAST) 2 else 1
        return when (keySpec.type) {
            KeyType.SPECIAL_ANYWAA -> buildKeySelector(
                palette.keySpecialBg,
                palette.keySpecialPressed,
                palette.keySpecialStroke,
                strokeWidth
            ) to palette.textSpecial
            KeyType.ENTER -> buildKeySelector(
                palette.keyEnterBg,
                palette.keyEnterPressed,
                if (keyboardTheme == KeyboardTheme.HIGH_CONTRAST) palette.keyNormalStroke else null,
                strokeWidth
            ) to palette.textOnEnter
            KeyType.SHIFT -> {
                if (currentShiftState != ShiftState.OFF) {
                    buildKeySelector(
                        palette.keyShiftActiveBg,
                        palette.keyShiftActiveBg,
                        palette.keySpecialStroke,
                        strokeWidth
                    ) to palette.textOnAccent
                } else {
                    buildKeySelector(
                        palette.keyModifierBg,
                        palette.keyModifierPressed,
                        if (keyboardTheme == KeyboardTheme.HIGH_CONTRAST) palette.keyNormalStroke else null,
                        strokeWidth
                    ) to palette.textPrimary
                }
            }
            KeyType.BACKSPACE,
            KeyType.SYMBOLS_TOGGLE,
            KeyType.LANGUAGE_SWITCH,
            KeyType.AMHARIC_PAGE_TOGGLE -> buildKeySelector(
                palette.keyModifierBg,
                palette.keyModifierPressed,
                if (keyboardTheme == KeyboardTheme.HIGH_CONTRAST) palette.keyNormalStroke else null,
                strokeWidth
            ) to palette.textPrimary
            KeyType.SPACE -> buildKeySelector(
                palette.keyNormalBg,
                palette.keyNormalPressed,
                palette.keyNormalStroke,
                strokeWidth
            ) to palette.textSecondary
            KeyType.CHARACTER -> buildKeySelector(
                palette.keyNormalBg,
                palette.keyNormalPressed,
                palette.keyNormalStroke,
                strokeWidth
            ) to palette.textPrimary
        }
    }

    private fun resolveKeyTextSizeSp(keySpec: KeySpec): Float {
        val scale = (keyFontSizeSp / 15f).coerceIn(0.8f, 1.47f)
        val base = when (keySpec.type) {
            KeyType.SPACE -> 13f
            KeyType.SYMBOLS_TOGGLE, KeyType.AMHARIC_PAGE_TOGGLE -> 13f
            KeyType.ENTER -> if ((keySpec.labelOverride?.length ?: 0) > 2) 13f else 18f
            KeyType.SHIFT, KeyType.BACKSPACE -> 18f
            KeyType.SPECIAL_ANYWAA -> if (keySpec.primary.length > 1) 15.5f else 18f
            else -> 18.5f
        }
        return (base * scale).coerceIn(11f, 26f)
    }

    private fun handleKeyTouch(anchor: View, keySpec: KeySpec, event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                anchor.isPressed = true
                isLongPressActive = false
                triggerHaptic(anchor)

                if (keySpec.type == KeyType.CHARACTER || keySpec.type == KeyType.SPECIAL_ANYWAA) {
                    showKeyPreview(anchor, keySpec.resolveDisplayLabel(currentShiftState))
                }

                if (keySpec.type == KeyType.BACKSPACE) {
                    listener?.onBackspace()
                    scheduleBackspaceRepeat(anchor)
                } else if (keySpec.longPressOptions.isNotEmpty()) {
                    scheduleLongPressPopup(anchor, keySpec)
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (isLongPressActive && longPressOptionViews.isNotEmpty()) {
                    updateLongPressSelection(anchor, event.rawX)
                }
            }

            MotionEvent.ACTION_UP -> {
                cancelPendingRunnables()
                anchor.isPressed = false

                if (isLongPressActive) {
                    val chosen = longPressOptions.getOrNull(selectedLongPressIndex)
                    dismissPopups()
                    isLongPressActive = false
                    if (!chosen.isNullOrEmpty()) {
                        listener?.onTextInput(chosen, keySpec)
                    }
                    return
                }

                dismissPopups()
                if (keySpec.type != KeyType.BACKSPACE) {
                    dispatchSingleTap(keySpec)
                }
            }

            MotionEvent.ACTION_CANCEL -> {
                cancelPendingRunnables()
                anchor.isPressed = false
                isLongPressActive = false
                dismissPopups()
            }
        }
    }

    private fun dispatchSingleTap(keySpec: KeySpec) {
        when (keySpec.type) {
            KeyType.CHARACTER, KeyType.SPECIAL_ANYWAA -> {
                listener?.onTextInput(keySpec.resolveText(currentShiftState), keySpec)
            }
            KeyType.SPACE -> listener?.onTextInput(" ", keySpec)
            KeyType.BACKSPACE -> listener?.onBackspace()
            KeyType.ENTER -> listener?.onEnter()
            KeyType.SYMBOLS_TOGGLE -> listener?.onSymbolsToggle()
            KeyType.LANGUAGE_SWITCH -> listener?.onLanguageSwitch()
            KeyType.AMHARIC_PAGE_TOGGLE -> listener?.onAmharicPageToggle()
            KeyType.SHIFT -> {
                val now = System.currentTimeMillis()
                val isDoubleTap = (now - lastShiftTapTime) < 320L
                lastShiftTapTime = now
                listener?.onShiftToggle(isDoubleTap)
            }
        }
    }

    private fun scheduleBackspaceRepeat(anchor: View) {
        cancelPendingRunnables()
        val repeatRunnable = object : Runnable {
            override fun run() {
                if (anchor.isPressed) {
                    triggerHaptic(anchor)
                    listener?.onBackspace()
                    mainHandler.postDelayed(this, 60L)
                }
            }
        }
        activeRunnable = repeatRunnable
        mainHandler.postDelayed(repeatRunnable, 360L)
    }

    private fun scheduleLongPressPopup(anchor: View, keySpec: KeySpec) {
        cancelPendingRunnables()
        val runnable = Runnable {
            if (anchor.isPressed && keySpec.longPressOptions.isNotEmpty()) {
                isLongPressActive = true
                previewPopup?.dismiss()
                previewPopup = null
                showLongPressPopup(anchor, keySpec.longPressOptions)
            }
        }
        activeRunnable = runnable
        mainHandler.postDelayed(runnable, 320L)
    }

    private fun showKeyPreview(anchor: View, label: String) {
        previewPopup?.dismiss()
        if (anchor.windowToken == null) return

        val palette = ThemePalette.forTheme(keyboardTheme)
        val previewBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(8).toFloat()
            setColor(palette.popupBg)
            setStroke(dpToPx(2), palette.popupStroke)
        }

        val width = max(anchor.width + dpToPx(12), dpToPx(46))
        val height = dpToPx(54)

        val previewView = TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextColor(palette.textSpecial)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.DEFAULT_BOLD
            background = previewBg
            layoutParams = ViewGroup.LayoutParams(width, height)
        }

        val popup = PopupWindow(previewView, width, height, false).apply {
            isTouchable = false
            isOutsideTouchable = false
        }

        val loc = IntArray(2)
        anchor.getLocationInWindow(loc)
        val x = max(dpToPx(4), loc[0] + (anchor.width - width) / 2)
        val y = max(0, loc[1] - height - dpToPx(6))

        try {
            popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y)
            previewPopup = popup
        } catch (_: Exception) {
        }
    }

    private fun showLongPressPopup(anchor: View, options: List<String>) {
        longPressPopup?.dismiss()
        if (anchor.windowToken == null) return

        val palette = ThemePalette.forTheme(keyboardTheme)
        val popupLayout = LayoutInflater.from(context)
            .inflate(R.layout.popup_long_press, this, false) as LinearLayout
        popupLayout.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(8).toFloat()
            setColor(palette.popupBg)
            setStroke(dpToPx(2), palette.popupStroke)
        }

        val itemWidth = dpToPx(40)
        val itemHeight = dpToPx(44)
        val views = mutableListOf<TextView>()

        options.forEach { option ->
            val tv = TextView(context).apply {
                layoutParams = LayoutParams(itemWidth, itemHeight).apply {
                    marginStart = dpToPx(2)
                    marginEnd = dpToPx(2)
                }
                text = option
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                typeface = Typeface.DEFAULT_BOLD
            }
            views.add(tv)
            popupLayout.addView(tv)
        }

        longPressOptions = options
        longPressOptionViews = views
        selectedLongPressIndex = 0
        highlightLongPressOption(0)

        popupLayout.measure(
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        val popupW = popupLayout.measuredWidth
        val popupH = popupLayout.measuredHeight

        val screenWidth = resources.displayMetrics.widthPixels
        val loc = IntArray(2)
        anchor.getLocationInWindow(loc)
        val desiredX = loc[0] + (anchor.width - popupW) / 2
        val clampedX = min(max(dpToPx(6), desiredX), max(dpToPx(6), screenWidth - popupW - dpToPx(6)))
        val y = max(0, loc[1] - popupH - dpToPx(8))

        val popup = PopupWindow(popupLayout, popupW, popupH, false).apply {
            isTouchable = false
            isOutsideTouchable = false
        }

        try {
            popup.showAtLocation(anchor, Gravity.NO_GRAVITY, clampedX, y)
            longPressPopup = popup
        } catch (_: Exception) {
        }
    }

    private fun updateLongPressSelection(anchor: View, rawTouchX: Float) {
        if (longPressOptionViews.isEmpty()) return
        var bestIndex = 0
        var bestDist = Float.MAX_VALUE
        val loc = IntArray(2)

        for ((index, tv) in longPressOptionViews.withIndex()) {
            tv.getLocationOnScreen(loc)
            val center = loc[0] + tv.width / 2f
            val dist = kotlin.math.abs(rawTouchX - center)
            if (dist < bestDist) {
                bestDist = dist
                bestIndex = index
            }
        }

        if (bestIndex != selectedLongPressIndex) {
            selectedLongPressIndex = bestIndex
            highlightLongPressOption(bestIndex)
            triggerHaptic(anchor)
        }
    }

    private fun highlightLongPressOption(activeIndex: Int) {
        val palette = ThemePalette.forTheme(keyboardTheme)
        longPressOptionViews.forEachIndexed { index, tv ->
            if (index == activeIndex) {
                tv.setBackgroundColor(palette.popupHighlightBg)
                tv.setTextColor(palette.popupHighlightText)
            } else {
                tv.setBackgroundColor(palette.popupBg)
                tv.setTextColor(palette.textPrimary)
            }
        }
    }

    private fun cancelPendingRunnables() {
        activeRunnable?.let { mainHandler.removeCallbacks(it) }
        activeRunnable = null
    }

    fun dismissPopups() {
        cancelPendingRunnables()
        try {
            previewPopup?.dismiss()
        } catch (_: Exception) {
        }
        try {
            longPressPopup?.dismiss()
        } catch (_: Exception) {
        }
        previewPopup = null
        longPressPopup = null
        longPressOptionViews = emptyList()
        longPressOptions = emptyList()
    }

    private fun triggerHaptic(view: View) {
        if (!hapticEnabled) return
        val constant = when (hapticIntensity) {
            HapticIntensity.LIGHT -> HapticFeedbackConstants.CLOCK_TICK
            HapticIntensity.MEDIUM -> HapticFeedbackConstants.KEYBOARD_TAP
            HapticIntensity.STRONG -> HapticFeedbackConstants.VIRTUAL_KEY
        }
        view.performHapticFeedback(
            constant,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
