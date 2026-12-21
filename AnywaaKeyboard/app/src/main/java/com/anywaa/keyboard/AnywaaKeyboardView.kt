
package com.anywaa.keyboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ----------------------------------------------------
// KEYBOARD COLOR SYSTEM
// ----------------------------------------------------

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

// ----------------------------------------------------
// MAIN KEYBOARD SCREEN
// ----------------------------------------------------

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
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.keyboardBackground)
            .navigationBarsPadding()
            .padding(bottom = 3.dp)
    ) {

        // TOP TOOLBAR

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(palette.barBackground)
                .padding(horizontal = 7.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            val tabs = listOf(
                Triple("⌨", "Keys", ActivePanel.LETTERS),
                Triple("😊", "Emoji", ActivePanel.EMOJI),
                Triple("▤", "Clips", ActivePanel.CLIPBOARD)
            )

            tabs.forEach { (icon, label, panel) ->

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
                    shape = RoundedCornerShape(11.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 7.dp
                        ),
                        horizontalArrangement =
                            Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            icon,
                            color = if (selected) Color.White
                            else palette.secondaryText,
                            fontSize = 15.sp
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

            // LANGUAGE SWITCH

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
                modifier = Modifier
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
                            palette.accentColor.copy(alpha = 0.22f)
                        } else {
                            palette.barBackground
                        },
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                word,
                                color = palette.keyText,
                                fontSize = 14.sp,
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

        // PANEL SELECTION

        when (activePanel) {

            ActivePanel.EMOJI -> {

                EmojiPanel(
                    palette = palette,
                    onEmojiClick = onKeyPress
                )
            }

            ActivePanel.CLIPBOARD -> {

                ClipboardPanel(
                    items = clipboardItems,
                    palette = palette,
                    onPaste = onKeyPress,
                    onTogglePin = onTogglePinClip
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
                    onBackspaceLongPressStart =
                        onBackspaceLongPressStart,
                    onBackspaceLongPressEnd =
                        onBackspaceLongPressEnd,
                    onKey = { key ->

                        when (key.type) {

                            KeyType.SYMBOLS_TOGGLE -> {
                                activePanel = ActivePanel.LETTERS
                            }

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

                            KeyType.LANGUAGE_SWITCH -> onCycleLanguage()

                            KeyType.AMHARIC_PAGE_TOGGLE -> {
                                amharicPage = !amharicPage
                            }
                        }
                    },
                    onShiftDoubleTap = onShiftDoubleTap,
                    onCursorMove = onCursorMove
                )
            }

            ActivePanel.LETTERS,
            ActivePanel.NONE -> {

                // AMHARIC FIDEL SELECTION

                if (
                    language == KeyboardLanguage.AMHARIC &&
                    selectedAmharicBase != null
                ) {

                    val orders =
                        KeyboardLayouts.getAmharicSevenOrders(
                            selectedAmharicBase!!
                        )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(5.dp)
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

                                Box(
                                    contentAlignment = Alignment.Center
                                ) {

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

                // NORMAL LETTER ROWS

                val rows = KeyboardLayouts.getRows(
                    language,
                    KeyboardLayer.LETTERS,
                    amharicPage,
                    "↵"
                )

                KeyboardRows(
                    rows = rows,
                    language = language,
                    shiftState = shiftState,
                    palette = palette,
                    onBackspaceLongPressStart =
                        onBackspaceLongPressStart,
                    onBackspaceLongPressEnd =
                        onBackspaceLongPressEnd,
                    onKey = { key ->

                        when (key.type) {

                            KeyType.SYMBOLS_TOGGLE -> {

                                selectedAmharicBase = null
                                activePanel = ActivePanel.SYMBOLS
                                symbolsPage = 0
                            }

                            KeyType.CHARACTER,
                            KeyType.SPECIAL_ANYWAA -> {

                                val text =
                                    key.resolveText(shiftState)

                                if (
                                    language == KeyboardLanguage.AMHARIC &&
                                    KeyboardLayouts
                                        .getAmharicSevenOrders(text)
                                        .isNotEmpty()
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
                    onCursorMove = onCursorMove
                )
            }

            else -> Unit
        }
    }
}

// ----------------------------------------------------
// SEARCH FIELD
// ----------------------------------------------------

@Composable
private fun KeyboardSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    palette: KeyboardPalette,
    placeholder: String
) {

    Row(
        modifier = Modifier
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

        Box(
            modifier = Modifier.weight(1f)
        ) {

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
                textStyle = androidx.compose.ui.text.TextStyle(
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

// ----------------------------------------------------
// EMOJI PANEL WITH SEARCH
// ----------------------------------------------------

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

    val displayedEmojis = remember(searchQuery, selectedCategory) {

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
            query = searchQuery,
            onQueryChange = {
                searchQuery = it
            },
            palette = palette,
            placeholder = "Search emojis"
        )

        Spacer(Modifier.height(5.dp))

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            items(categories) { category ->

                Surface(
                    onClick = {
                        selectedCategory = category
                        searchQuery = ""
                    },
                    color = if (
                        category == selectedCategory &&
                        searchQuery.isEmpty()
                    ) {
                        palette.accentColor
                    } else {
                        palette.specialKeyBackground
                    },
                    shape = RoundedCornerShape(9.dp)
                ) {

                    Text(
                        category,
                        color = if (
                            category == selectedCategory &&
                            searchQuery.isEmpty()
                        ) {
                            Color.White
                        } else {
                            palette.secondaryText
                        },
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

        if (displayedEmojis.isEmpty()) {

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

                items(displayedEmojis) { emoji ->

                    Surface(
                        onClick = {
                            onEmojiClick(emoji)
                        },
                        color = palette.keyBackground,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(42.dp)
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                emoji,
                                fontSize = 23.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// CLIPBOARD PANEL WITH SEARCH
// ----------------------------------------------------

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

    val displayedItems = remember(items, searchQuery) {

        if (searchQuery.isBlank()) {

            items

        } else {

            items.filter {
                it.text.contains(
                    searchQuery,
                    ignoreCase = true
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(245.dp)
            .padding(horizontal = 8.dp)
    ) {

        KeyboardSearchField(
            query = searchQuery,
            onQueryChange = {
                searchQuery = it
            },
            palette = palette,
            placeholder = "Search copied text"
        )

        Spacer(Modifier.height(6.dp))

        if (displayedItems.isEmpty()) {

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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {

                items(
                    displayedItems,
                    key = { it.text }
                ) { item ->

                    Row(
                        modifier = Modifier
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

// ----------------------------------------------------
// KEYBOARD ROWS
// ----------------------------------------------------

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeyboardRows(
    rows: List<List<KeySpec>>,
    language: KeyboardLanguage,
    shiftState: ShiftState,
    palette: KeyboardPalette,
    onKey: (KeySpec) -> Unit,
    onShiftDoubleTap: () -> Unit,
    onCursorMove: (Int) -> Unit,
    onBackspaceLongPressStart: () -> Unit,
    onBackspaceLongPressEnd: () -> Unit
) {

    val longPressTimeout =
        LocalViewConfiguration.current.longPressTimeoutMillis

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        rows.forEach { row ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                row.forEach { key ->

                    val isSpecial = key.type !in listOf(
                        KeyType.CHARACTER,
                        KeyType.SPECIAL_ANYWAA
                    )

                    val background = when {

                        key.type == KeyType.ENTER ->
                            palette.accentColor

                        key.type == KeyType.SHIFT &&
                            shiftState != ShiftState.OFF ->
                            Color(0xFF18834A)

                        key.type == KeyType.SYMBOLS_TOGGLE ||
                            key.type == KeyType.LANGUAGE_SWITCH ->
                            palette.accentColor.copy(alpha = 0.3f)

                        isSpecial ->
                            palette.specialKeyBackground

                        else ->
                            palette.keyBackground
                    }

                    val contentColor =
                        if (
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

                    val display =
                        if (key.type == KeyType.SPACE) {
                            language.spaceLabel
                        } else {
                            key.resolveDisplayLabel(shiftState)
                        }

                    val keyModifier = Modifier
                        .weight(key.weight)
                        .height(42.dp)
                        .then(

                            if (key.type == KeyType.BACKSPACE) {

                                Modifier.pointerInput(
                                    key,
                                    longPressTimeout
                                ) {

                                    detectTapGestures(
                                        onPress = {

                                            coroutineScope {

                                                var longPressTriggered = false

                                                val repeatJob = launch {

                                                    delay(longPressTimeout)

                                                    longPressTriggered = true

                                                    onBackspaceLongPressStart()
                                                }

                                                val released =
                                                    tryAwaitRelease()

                                                repeatJob.cancel()

                                                if (longPressTriggered) {

                                                    onBackspaceLongPressEnd()

                                                } else if (released) {

                                                    onKey(key)
                                                }
                                            }
                                        }
                                    )
                                }

                            } else {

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

                                            onCursorMove(1)

                                        } else {

                                            key.longPressOptions
                                                .firstOrNull()
                                                ?.let { selected ->

                                                    onKeyPressForLongPress(
                                                        key,
                                                        selected,
                                                        onKey
                                                    )
                                                }
                                        }
                                    }
                                )
                            }
                        )

                    Surface(
                        modifier = keyModifier,
                        color = background,
                        shape = RoundedCornerShape(9.dp),
                        shadowElevation = if (isSpecial) {
                            0.dp
                        } else {
                            2.dp
                        }
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                display,
                                color = contentColor,
                                fontSize = when (key.type) {

                                    KeyType.SPACE -> 12.sp

                                    KeyType.LANGUAGE_SWITCH,
                                    KeyType.SYMBOLS_TOGGLE -> 14.sp

                                    else -> 17.sp
                                },
                                fontWeight = if (isSpecial) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Medium
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// LONG-PRESS CHARACTER HANDLING
// ----------------------------------------------------

private fun onKeyPressForLongPress(
    key: KeySpec,
    selected: String,
    onKey: (KeySpec) -> Unit
) {

    onKey(
        key.copy(
            primary = selected,
            shifted = selected,
            capsLock = selected,
            type = KeyType.CHARACTER
        )
    )
}
