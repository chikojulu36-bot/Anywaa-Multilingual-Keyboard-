
package com.anywaa.keyboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ------------------------------------------------------------
// THEME PALETTE
// ------------------------------------------------------------

data class KeyboardPalette(
    val keyboardBackground: Color,
    val keyBackground: Color,
    val specialKeyBackground: Color,
    val keyText: Color,
    val secondaryText: Color,
    val accentColor: Color,
    val barBackground: Color
)

fun getKeyboardPalette(theme: KeyboardTheme): KeyboardPalette =
    when (theme) {
        KeyboardTheme.DEFAULT_GREEN -> KeyboardPalette(
            Color(0xFFEAF4EE),
            Color.White,
            Color(0xFFD8E9DD),
            Color(0xFF15251B),
            Color(0xFF52645A),
            Color(0xFF138A4A),
            Color.White
        )

        KeyboardTheme.MODERN_DARK,
        KeyboardTheme.DARK -> KeyboardPalette(
            Color(0xFF111827),
            Color(0xFF26334A),
            Color(0xFF1C2940),
            Color.White,
            Color(0xFFB4C3D8),
            Color(0xFF3B82F6),
            Color(0xFF172238)
        )

        KeyboardTheme.HIGH_CONTRAST -> KeyboardPalette(
            Color.Black,
            Color(0xFF101010),
            Color(0xFF202020),
            Color.Yellow,
            Color.LightGray,
            Color.Cyan,
            Color(0xFF101010)
        )

        KeyboardTheme.LIGHT -> KeyboardPalette(
            Color(0xFFF1F5F9),
            Color.White,
            Color(0xFFE2E8F0),
            Color(0xFF111827),
            Color(0xFF64748B),
            Color(0xFF2563EB),
            Color.White
        )

        KeyboardTheme.ANYWAA_BLUE -> KeyboardPalette(
            Color(0xFF071A3D),
            Color(0xFF17396E),
            Color(0xFF102B57),
            Color.White,
            Color(0xFFB8D5FF),
            Color(0xFF1677FF),
            Color(0xFF0D2853)
        )
    }

// ------------------------------------------------------------
// MAIN KEYBOARD SCREEN
// ------------------------------------------------------------

@Composable
fun KeyboardScreen(
    theme: KeyboardTheme,
    language: KeyboardLanguage,
    shiftState: ShiftState,
    forceSymbolsPanel: Boolean,
    suggestions: List<String>,
    clipboardItems: List<ClipItem>,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onBackspaceLongPressStart: () -> Unit,
    onBackspaceLongPressEnd: () -> Unit,
    onEnter: () -> Unit,
    onShiftTap: () -> Unit,
    onShiftDoubleTap: () -> Unit,
    onCycleLanguage: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onCursorMove: (Int) -> Unit,
    onTogglePinClip: (ClipItem) -> Unit
) {
    val palette = remember(theme) {
        getKeyboardPalette(theme)
    }

    var activePanel by remember(forceSymbolsPanel) {
        mutableStateOf(
            if (forceSymbolsPanel) ActivePanel.SYMBOLS
            else ActivePanel.LETTERS
        )
    }

    var symbolsPage by remember {
        mutableIntStateOf(0)
    }

    var amharicPage by remember {
        mutableStateOf(false)
    }

    var selectedAmharicBase by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(palette.keyboardBackground)
            .navigationBarsPadding()
            .padding(bottom = 3.dp)
    ) {

        // TOP NAVIGATION
        Row(
            Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(palette.barBackground)
                .padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            listOf(
                Triple("⌨", "Keys", ActivePanel.LETTERS),
                Triple("😊", "Emoji", ActivePanel.EMOJI),
                Triple("▤", "Clips", ActivePanel.CLIPBOARD)
            ).forEach { (symbol, label, panel) ->

                val selected = activePanel == panel

                Surface(
                    onClick = {
                        activePanel =
                            if (selected && panel != ActivePanel.LETTERS) {
                                ActivePanel.LETTERS
                            } else {
                                panel
                            }

                        selectedAmharicBase = null
                    },
                    color = if (selected) {
                        palette.accentColor
                    } else {
                        Color.Transparent
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 7.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            symbol,
                            color = if (selected) Color.White
                            else palette.secondaryText
                        )

                        Text(
                            label,
                            color = if (selected) Color.White
                            else palette.secondaryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Surface(
                onClick = {
                    selectedAmharicBase = null
                    onCycleLanguage()
                },
                color = palette.specialKeyBackground,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    language.displayName,
                    color = palette.keyText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 8.dp
                    )
                )
            }
        }

        // WORD SUGGESTIONS
        if (
            activePanel == ActivePanel.LETTERS &&
            suggestions.isNotEmpty()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                suggestions.take(3).forEachIndexed { index, word ->

                    Surface(
                        onClick = {
                            onSuggestionClick(word)
                        },
                        color = if (index == 0) {
                            palette.accentColor.copy(alpha = 0.20f)
                        } else {
                            palette.barBackground
                        },
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                word,
                                color = palette.keyText,
                                fontSize = 13.sp,
                                fontWeight = if (index == 0) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.height(2.dp))
        }

        // ACTIVE PANELS
        when (activePanel) {

            ActivePanel.EMOJI -> {
                EmojiPanel(palette, onKeyPress)
            }

            ActivePanel.CLIPBOARD -> {
                ClipboardPanel(
                    clipboardItems,
                    palette,
                    onKeyPress,
                    onTogglePinClip
                )
            }

            ActivePanel.SYMBOLS -> {
                KeyboardRows(
                    rows = KeyboardLayouts.getRows(
                        language,
                        if (symbolsPage == 0) {
                            KeyboardLayer.SYMBOLS_1
                        } else {
                            KeyboardLayer.SYMBOLS_2
                        },
                        amharicPage,
                        "↵"
                    ),
                    language = language,
                    shiftState = shiftState,
                    palette = palette,
                    repeatLetters = false,
                    onKey = { key ->
                        when (key.type) {

                            KeyType.CHARACTER,
                            KeyType.SPECIAL_ANYWAA -> {
                                onKeyPress(key.resolveText(shiftState))
                            }

                            KeyType.SHIFT -> {
                                if (
                                    key.labelOverride == "=\\<" ||
                                    key.labelOverride == "123"
                                ) {
                                    symbolsPage = 1 - symbolsPage
                                } else {
                                    onShiftTap()
                                }
                            }

                            KeyType.BACKSPACE -> onBackspace()

                            KeyType.SPACE -> onKeyPress(" ")

                            KeyType.ENTER -> onEnter()

                            KeyType.SYMBOLS_TOGGLE -> {
                                activePanel = ActivePanel.LETTERS
                            }

                            KeyType.LANGUAGE_SWITCH -> onCycleLanguage()

                            KeyType.AMHARIC_PAGE_TOGGLE -> {
                                amharicPage = !amharicPage
                            }
                        }
                    },
                    onShiftDoubleTap = onShiftDoubleTap,
                    onCursorMove = onCursorMove,
                    onBackspaceLongPressStart = onBackspaceLongPressStart,
                    onBackspaceLongPressEnd = onBackspaceLongPressEnd
                )
            }

            ActivePanel.LETTERS,
            ActivePanel.NONE -> {

                // AMHARIC FIDEL ORDER STRIP
                if (
                    language == KeyboardLanguage.AMHARIC &&
                    selectedAmharicBase != null
                ) {
                    val orders = KeyboardLayouts.getAmharicSevenOrders(
                        selectedAmharicBase!!
                    )

                    LazyRow(
                        Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(orders) { character ->

                            Surface(
                                onClick = {
                                    onKeyPress(character)
                                    selectedAmharicBase = null
                                },
                                color = palette.accentColor,
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        character,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // LETTER KEYBOARD
                KeyboardRows(
                    rows = KeyboardLayouts.getRows(
                        language,
                        KeyboardLayer.LETTERS,
                        amharicPage,
                        "↵"
                    ),
                    language = language,
                    shiftState = shiftState,
                    palette = palette,
                    repeatLetters = true,
                    onKey = { key ->

                        when (key.type) {

                            KeyType.CHARACTER,
                            KeyType.SPECIAL_ANYWAA -> {

                                val text = key.resolveText(shiftState)

                                if (
                                    language == KeyboardLanguage.AMHARIC &&
                                    KeyboardLayouts.getAmharicSevenOrders(text).isNotEmpty()
                                ) {
                                    selectedAmharicBase = text
                                } else {
                                    selectedAmharicBase = null
                                    onKeyPress(text)
                                }
                            }

                            KeyType.SHIFT -> onShiftTap()

                            KeyType.BACKSPACE -> onBackspace()

                            KeyType.SPACE -> {
                                selectedAmharicBase = null
                                onKeyPress(" ")
                            }

                            KeyType.ENTER -> {
                                selectedAmharicBase = null
                                onEnter()
                            }

                            KeyType.SYMBOLS_TOGGLE -> {
                                selectedAmharicBase = null
                                activePanel = ActivePanel.SYMBOLS
                                symbolsPage = 0
                            }

                            KeyType.LANGUAGE_SWITCH -> {
                                selectedAmharicBase = null
                                onCycleLanguage()
                            }

                            KeyType.AMHARIC_PAGE_TOGGLE -> {
                                selectedAmharicBase = null
                                amharicPage = !amharicPage
                            }
                        }
                    },
                    onShiftDoubleTap = onShiftDoubleTap,
                    onCursorMove = onCursorMove,
                    onBackspaceLongPressStart = onBackspaceLongPressStart,
                    onBackspaceLongPressEnd = onBackspaceLongPressEnd
                )
            }

            else -> Unit
        }
    }
}

// ------------------------------------------------------------
// SEARCH FIELD
// ------------------------------------------------------------

@Composable
private fun KeyboardSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    palette: KeyboardPalette,
    placeholder: String
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(palette.keyBackground)
            .border(
                1.dp,
                palette.specialKeyBackground,
                RoundedCornerShape(11.dp)
            )
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "⌕",
            fontSize = 19.sp,
            color = palette.secondaryText
        )

        Spacer(Modifier.width(8.dp))

        Box(Modifier.weight(1f)) {

            if (query.isEmpty()) {
                Text(
                    placeholder,
                    color = palette.secondaryText,
                    fontSize = 13.sp
                )
            }

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.keyText,
                    fontSize = 13.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (query.isNotEmpty()) {
            Text(
                "×",
                color = palette.secondaryText,
                fontSize = 20.sp,
                modifier = Modifier.clickable {
                    onQueryChange("")
                }
            )
        }
    }
}

// ------------------------------------------------------------
// EMOJI PANEL
// ------------------------------------------------------------

@Composable
private fun EmojiPanel(
    palette: KeyboardPalette,
    onEmojiClick: (String) -> Unit
) {
    var selectedCategory by remember {
        mutableStateOf("Smileys")
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    val categories = EmojiCatalog.categories.keys.toList()

    val allEmojis = remember {
        EmojiCatalog.categories.values.flatten().distinct()
    }

    val shown = remember(searchQuery, selectedCategory) {
        if (searchQuery.isNotBlank()) {
            allEmojis.filter {
                it.contains(searchQuery.trim(), ignoreCase = true)
            }
        } else {
            EmojiCatalog.categories[selectedCategory].orEmpty()
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .height(245.dp)
            .padding(horizontal = 8.dp)
    ) {
        KeyboardSearchField(
            searchQuery,
            { searchQuery = it },
            palette,
            "Search emojis"
        )

        Spacer(Modifier.height(5.dp))

        LazyRow(
            Modifier
                .fillMaxWidth()
                .height(38.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(categories) { category ->

                val selected =
                    category == selectedCategory && searchQuery.isEmpty()

                Surface(
                    onClick = {
                        selectedCategory = category
                        searchQuery = ""
                    },
                    color = if (selected) {
                        palette.accentColor
                    } else {
                        palette.specialKeyBackground
                    },
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Text(
                        category,
                        color = if (selected) Color.White
                        else palette.secondaryText,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 7.dp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        if (shown.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No matching emojis",
                    color = palette.secondaryText,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(42.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(shown) { emoji ->

                    Surface(
                        onClick = {
                            onEmojiClick(emoji)
                        },
                        color = palette.keyBackground,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(emoji, fontSize = 23.sp)
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// CLIPBOARD PANEL
// ------------------------------------------------------------

@Composable
private fun ClipboardPanel(
    items: List<ClipItem>,
    palette: KeyboardPalette,
    onPaste: (String) -> Unit,
    onTogglePin: (ClipItem) -> Unit
) {
    var searchQuery by remember {
        mutableStateOf("")
    }

    val shown = remember(items, searchQuery) {
        if (searchQuery.isBlank()) {
            items
        } else {
            items.filter {
                it.text.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .height(245.dp)
            .padding(horizontal = 8.dp)
    ) {
        KeyboardSearchField(
            searchQuery,
            { searchQuery = it },
            palette,
            "Search copied text"
        )

        Spacer(Modifier.height(6.dp))

        if (shown.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (items.isEmpty()) {
                        "Copied text will appear here"
                    } else {
                        "No matching clipboard items"
                    },
                    color = palette.secondaryText,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(shown, key = { it.text }) { item ->

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(palette.keyBackground)
                            .clickable {
                                onPaste(item.text)
                            }
                            .padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            item.text,
                            color = palette.keyText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            if (item.isPinned) "📌" else "📍",
                            modifier = Modifier
                                .clickable {
                                    onTogglePin(item)
                                }
                                .padding(start = 12.dp),
                            fontSize = 17.sp
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// KEY ROWS AND KEY INTERACTION
// ------------------------------------------------------------

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeyboardRows(
    rows: List<List<KeySpec>>,
    language: KeyboardLanguage,
    shiftState: ShiftState,
    palette: KeyboardPalette,
    repeatLetters: Boolean,
    onKey: (KeySpec) -> Unit,
    onShiftDoubleTap: () -> Unit,
    onCursorMove: (Int) -> Unit,
    onBackspaceLongPressStart: () -> Unit,
    onBackspaceLongPressEnd: () -> Unit
) {
    val longPressTimeout =
        LocalViewConfiguration.current.longPressTimeoutMillis

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        rows.forEach { row ->

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                row.forEach { key ->

                    val isCharacter =
                        key.type == KeyType.CHARACTER ||
                        key.type == KeyType.SPECIAL_ANYWAA

                    val hasAlternatives =
                        isCharacter &&
                        key.longPressOptions.isNotEmpty() &&
                        language != KeyboardLanguage.AMHARIC

                    val canRepeat =
                        repeatLetters &&
                        isCharacter &&
                        !hasAlternatives &&
                        language != KeyboardLanguage.AMHARIC

                    var pressed by remember(key) {
                        mutableStateOf(false)
                    }

                    var alternativesOpen by remember(key) {
                        mutableStateOf(false)
                    }

                    var selectedAlternativeIndex by remember(key) {
                        mutableIntStateOf(-1)
                    }

                    val isSpecial = !isCharacter

                    val keyColor = when {
                        key.type == KeyType.ENTER ->
                            palette.accentColor

                        key.type == KeyType.SHIFT &&
                            shiftState != ShiftState.OFF ->
                            Color(0xFF18834A)

                        key.type == KeyType.SYMBOLS_TOGGLE ||
                            key.type == KeyType.LANGUAGE_SWITCH ->
                            palette.accentColor.copy(alpha = 0.28f)

                        isSpecial ->
                            palette.specialKeyBackground

                        else ->
                            palette.keyBackground
                    }

                    val textColor = if (
                        key.type == KeyType.ENTER ||
                        (
                            key.type == KeyType.SHIFT &&
                            shiftState != ShiftState.OFF
                        )
                    ) {
                        Color.White
                    } else {
                        palette.keyText
                    }

                    val label = when {
                        key.type == KeyType.SPACE ->
                            language.spaceLabel

                        else ->
                            key.resolveDisplayLabel(shiftState)
                    }

                    Box(
                        Modifier
                            .weight(key.weight)
                            .height(43.dp)
                            .then(
                                if (alternativesOpen) {
                                    Modifier.zIndex(10f)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        // MAIN KEY SURFACE
                        Surface(
                            color = if (pressed) {
                                palette.accentColor.copy(alpha = 0.25f)
                            } else {
                                keyColor
                            },
                            shape = RoundedCornerShape(7.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (pressed) {
                                        Modifier.border(
                                            1.dp,
                                            palette.accentColor,
                                            RoundedCornerShape(7.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {

                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        when {

                                            // BACKSPACE
                                            key.type == KeyType.BACKSPACE -> {
                                                Modifier.pointerInput(
                                                    key,
                                                    longPressTimeout
                                                ) {
                                                    detectTapGestures(
                                                        onPress = {

                                                            pressed = true
                                                            var longStarted = false

                                                            val longJob = launch {
                                                                delay(longPressTimeout)
                                                                longStarted = true
                                                                onBackspaceLongPressStart()
                                                            }

                                                            val released = try {
                                                                tryAwaitRelease()
                                                            } finally {
                                                                longJob.cancel()
                                                                pressed = false

                                                                if (longStarted) {
                                                                    onBackspaceLongPressEnd()
                                                                }
                                                            }

                                                            if (
                                                                released &&
                                                                !longStarted
                                                            ) {
                                                                onKey(key)
                                                            }
                                                        }
                                                    )
                                                }
                                            }

                                            // CHARACTER WITH LONG-PRESS ALTERNATIVES
                                            hasAlternatives -> {
                                                Modifier.pointerInput(
                                                    key,
                                                    shiftState,
                                                    language,
                                                    longPressTimeout
                                                ) {

                                                    awaitEachGesture {

                                                        val down = awaitFirstDown(
                                                            requireUnconsumed = false
                                                        )

                                                        pressed = true
                                                        alternativesOpen = false
                                                        selectedAlternativeIndex = -1

                                                        try {

                                                            val longPress =
                                                                awaitLongPressOrCancellation(
                                                                    down.id
                                                                )

                                                            if (longPress == null) {
                                                                // NORMAL TAP
                                                                onKey(key)
                                                            } else {

                                                                // LONG PRESS
                                                                alternativesOpen = true

                                                                val optionWidth = 44.dp.toPx()
                                                                val optionGap = 4.dp.toPx()
                                                                val popupHeight = 44.dp.toPx()
                                                                val popupTop = -50.dp.toPx()
                                                                val popupBottom =
                                                                    popupTop + popupHeight

                                                                val options =
                                                                    key.longPressOptions

                                                                val totalWidth =
                                                                    options.size * optionWidth +
                                                                    (options.size - 1) * optionGap

                                                                val startX =
                                                                    (size.width - totalWidth) / 2f

                                                                var chosenIndex = -1

                                                                while (true) {

                                                                    val event = awaitPointerEvent()

                                                                    val change =
                                                                        event.changes.firstOrNull {
                                                                            it.id == down.id
                                                                        } ?: break

                                                                    val position = change.position

                                                                    val relativeX =
                                                                        position.x - startX

                                                                    val insidePopup =
                                                                        position.y in popupTop..popupBottom &&
                                                                        relativeX >= 0f &&
                                                                        relativeX < totalWidth

                                                                    chosenIndex = if (insidePopup) {

                                                                        val cellWidth =
                                                                            optionWidth + optionGap

                                                                        val index =
                                                                            (relativeX / cellWidth).toInt()

                                                                        val withinCell =
                                                                            relativeX -
                                                                            index * cellWidth

                                                                        if (
                                                                            index in options.indices &&
                                                                            withinCell <= optionWidth
                                                                        ) {
                                                                            index
                                                                        } else {
                                                                            -1
                                                                        }

                                                                    } else {
                                                                        -1
                                                                    }

                                                                    selectedAlternativeIndex =
                                                                        chosenIndex

                                                                    if (!change.pressed) {

                                                                        if (
                                                                            chosenIndex in options.indices
                                                                        ) {
                                                                            val option =
                                                                                options[chosenIndex]

                                                                            onKey(
                                                                                key.copy(
                                                                                    primary = option,
                                                                                    shifted = option,
                                                                                    capsLock = option,
                                                                                    type = KeyType.CHARACTER
                                                                                )
                                                                            )
                                                                        }

                                                                        break
                                                                    }
                                                                }
                                                            }

                                                        } finally {
                                                            alternativesOpen = false
                                                            selectedAlternativeIndex = -1
                                                            pressed = false
                                                        }
                                                    }
                                                }
                                            }

                                            // NORMAL CHARACTER AND REPEAT
                                            isCharacter -> {
                                                Modifier.pointerInput(
                                                    key,
                                                    shiftState,
                                                    canRepeat
                                                ) {
                                                    detectTapGestures(
                                                        onPress = {

                                                            pressed = true

                                                            try {

                                                                // Immediate first character
                                                                onKey(key)

                                                                if (canRepeat) {

                                                                    coroutineScope {

                                                                        val repeatJob = launch {
                                                                            delay(390L)

                                                                            while (isActive) {
                                                                                onKey(key)
                                                                                delay(65L)
                                                                            }
                                                                        }

                                                                        try {
                                                                            tryAwaitRelease()
                                                                        } finally {
                                                                            repeatJob.cancel()
                                                                        }
                                                                    }

                                                                } else {
                                                                    tryAwaitRelease()
                                                                }

                                                            } finally {
                                                                pressed = false
                                                            }
                                                        }
                                                    )
                                                }
                                            }

                                            // SPECIAL KEYS
                                            else -> {
                                                Modifier.combinedClickable(
                                                    onClick = {
                                                        onKey(key)
                                                    },
                                                    onDoubleClick = {
                                                        if (key.type == KeyType.SHIFT) {
                                                            onShiftDoubleTap()
                                                        }
                                                    },
                                                    onLongClick = {
                                                        if (key.type == KeyType.SPACE) {
                                                            onCursorMove(-1)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    label,
                                    color = textColor,
                                    fontSize = when {
                                        key.type == KeyType.SPACE -> 10.sp
                                        label.length > 3 -> 10.sp
                                        label.length > 1 -> 13.sp
                                        else -> 19.sp
                                    },
                                    fontWeight = if (isCharacter) {
                                        FontWeight.Medium
                                    } else {
                                        FontWeight.SemiBold
                                    },
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }

                        // ALTERNATIVES POPUP
                        // Hidden until a long press is detected.
                        if (alternativesOpen && hasAlternatives) {

                            Row(
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-50).dp)
                                    .zIndex(20f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {

                                key.longPressOptions.forEachIndexed { index, option ->

                                    val selected =
                                        selectedAlternativeIndex == index

                                    Surface(
                                        color = if (selected) {
                                            palette.accentColor
                                        } else {
                                            palette.keyBackground
                                        },
                                        contentColor = if (selected) {
                                            Color.White
                                        } else {
                                            palette.keyText
                                        },
                                        shadowElevation = 7.dp,
                                        shape = RoundedCornerShape(9.dp),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                option,
                                                fontSize = if (option.length > 2) {
                                                    12.sp
                                                } else {
                                                    19.sp
                                                },
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // NORMAL KEY PREVIEW
                        if (
                            pressed &&
                            isCharacter &&
                            !alternativesOpen
                        ) {
                            Surface(
                                color = palette.keyBackground,
                                contentColor = palette.keyText,
                                shadowElevation = 8.dp,
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-48).dp)
                            ) {
                                Text(
                                    key.resolveText(shiftState),
                                    modifier = Modifier.padding(
                                        horizontal = 14.dp,
                                        vertical = 7.dp
                                    ),
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
