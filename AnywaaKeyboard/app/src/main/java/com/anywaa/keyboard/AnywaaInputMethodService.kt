package com.anywaa.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class KeyboardColorPalette(
    val background: Color,
    val keyBg: Color,
    val specialKeyBg: Color,
    val keyText: Color,
    val accent: Color,
    val barBg: Color
)

private fun paletteForTheme(theme: KeyboardTheme): KeyboardColorPalette {
    return when (theme) {
        KeyboardTheme.DEFAULT_GREEN -> KeyboardColorPalette(
            background = Color(0xFFE8F5E9),
            keyBg = Color(0xFFFFFFFF),
            specialKeyBg = Color(0xFFC8E6C9),
            keyText = Color(0xFF1B5E20),
            accent = Color(0xFF2E7D32),
            barBg = Color(0xFFDCEDC8)
        )
        KeyboardTheme.MODERN_DARK -> KeyboardColorPalette(
            background = Color(0xFF121212),
            keyBg = Color(0xFF262626),
            specialKeyBg = Color(0xFF1E1E1E),
            keyText = Color(0xFFF5F5F5),
            accent = Color(0xFF4CAF50),
            barBg = Color(0xFF181818)
        )
        KeyboardTheme.HIGH_CONTRAST -> KeyboardColorPalette(
            background = Color(0xFF000000),
            keyBg = Color(0xFF000000),
            specialKeyBg = Color(0xFF1A1A1A),
            keyText = Color(0xFFFFFF00),
            accent = Color(0xFF00E5FF),
            barBg = Color(0xFF0D0D0D)
        )
    }
}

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
    onEnter: () -> Unit,
    onShiftTap: () -> Unit,
    onShiftDoubleTap: () -> Unit,
    onCycleLanguage: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onCursorMove: (Int) -> Unit,
    onTogglePinClip: (ClipItem) -> Unit
) {
    val palette = paletteForTheme(theme)
    var activePanel by remember { mutableStateOf(ActivePanel.NONE) }
    var currentLayer by remember(forceSymbolsPanel) {
        mutableStateOf(if (forceSymbolsPanel) KeyboardLayer.SYMBOLS_1 else KeyboardLayer.LETTERS)
    }
    var amharicPage by remember { mutableStateOf(0) }
    var selectedAmharicBase by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .padding(bottom = 6.dp)
    ) {
        // Top Utility & Suggestions Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(palette.barBg)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarToolButton(
                label = "📋",
                selected = activePanel == ActivePanel.CLIPBOARD,
                palette = palette,
                onClick = {
                    activePanel = if (activePanel == ActivePanel.CLIPBOARD) ActivePanel.NONE else ActivePanel.CLIPBOARD
                }
            )
            Spacer(modifier = Modifier.width(4.dp))
            BarToolButton(
                label = "😊",
                selected = activePanel == ActivePanel.EMOJI,
                palette = palette,
                onClick = {
                    activePanel = if (activePanel == ActivePanel.EMOJI) ActivePanel.NONE else ActivePanel.EMOJI
                }
            )
            Spacer(modifier = Modifier.width(6.dp))

            if (suggestions.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(suggestions) { word ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.keyBg)
                                .clickable { onSuggestionClick(word) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = word,
                                color = palette.keyText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = language.displayName,
                    color = palette.keyText.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp)
                )
            }
        }

        // Amharic 7-Order Vowel Strip
        if (language == KeyboardLanguage.AMHARIC && selectedAmharicBase != null) {
            val orders = getAmharicSevenOrders(selectedAmharicBase!!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.specialKeyBg)
                    .padding(vertical = 4.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                orders.forEach { syllable ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.keyBg)
                            .clickable {
                                onKeyPress(syllable)
                                selectedAmharicBase = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = syllable, color = palette.keyText, fontSize = 16.sp)
                    }
                }
            }
        }

        // Active Overlay Panels (Clipboard / Emoji)
        when (activePanel) {
            ActivePanel.CLIPBOARD -> {
                ClipboardPanel(
                    items = clipboardItems,
                    palette = palette,
                    onPaste = { text ->
                        onKeyPress(text)
                        activePanel = ActivePanel.NONE
                    },
                    onTogglePin = onTogglePinClip
                )
            }
            ActivePanel.EMOJI -> {
                EmojiPanel(
                    palette = palette,
                    onEmojiClick = { emoji -> onKeyPress(emoji) }
                )
            }
            else -> {
                val rows = getRowsForState(language, currentLayer, amharicPage)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            row.forEach { keySpec ->
                                KeyButton(
                                    keySpec = keySpec,
                                    shiftState = shiftState,
                                    language = language,
                                    palette = palette,
                                    modifier = Modifier.weight(keySpec.weight),
                                    onPress = {
                                        when (keySpec.type) {
                                            KeyType.CHARACTER, KeyType.SPECIAL_ANYWAA -> {
                                                val text = keySpec.resolveText(shiftState)
                                                if (language == KeyboardLanguage.AMHARIC && currentLayer == KeyboardLayer.LETTERS) {
                                                    selectedAmharicBase = text
                                                }
                                                onKeyPress(text)
                                            }
                                            KeyType.SHIFT -> onShiftTap()
                                            KeyType.BACKSPACE -> onBackspace()
                                            KeyType.SPACE -> onKeyPress(" ")
                                            KeyType.ENTER -> onEnter()
                                            KeyType.SYMBOLS_TOGGLE -> {
                                                currentLayer = when (currentLayer) {
                                                    KeyboardLayer.LETTERS -> KeyboardLayer.SYMBOLS_1                                                    KeyboardLayer.SYMBOLS_1 -> KeyboardLayer.SYMBOLS_2
                                                    KeyboardLayer.SYMBOLS_2 -> KeyboardLayer.LETTERS
                                                }
                                            }
                                            KeyType.LANGUAGE_SWITCH -> {
                                                selectedAmharicBase = null
                                                onCycleLanguage()
                                            }
                                            KeyType.AMHARIC_PAGE_TOGGLE -> {
                                                amharicPage = if (amharicPage == 0) 1 else 0
                                            }
                                        }
                                    },
                                    onDoubleTap = {
                                        if (keySpec.type == KeyType.SHIFT) onShiftDoubleTap()
                                    },
                                    onCursorMove = onCursorMove
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarToolButton(
    label: String,
    selected: Boolean,
    palette: KeyboardColorPalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) palette.accent else palette.keyBg)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else palette.keyText,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun KeyButton(
    keySpec: KeySpec,
    shiftState: ShiftState,
    language: KeyboardLanguage,
    palette: KeyboardColorPalette,
    modifier: Modifier = Modifier,
    onPress: () -> Unit,
    onDoubleTap: () -> Unit,
    onCursorMove: (Int) -> Unit
) {
    val isSpecial = keySpec.type != KeyType.CHARACTER && keySpec.type != KeyType.SPECIAL_ANYWAA
    val bgColor = when {
        keySpec.type == KeyType.ENTER -> palette.accent
        keySpec.type == KeyType.SHIFT && shiftState != ShiftState.OFF -> palette.accent
        isSpecial -> palette.specialKeyBg
        else -> palette.keyBg
    }
    val textColor = when {
        keySpec.type == KeyType.ENTER -> Color.White
        keySpec.type == KeyType.SHIFT && shiftState != ShiftState.OFF -> Color.White
        else -> palette.keyText
    }
    val displayLabel = if (keySpec.type == KeyType.SPACE) {
        language.spaceLabel
    } else {
        keySpec.resolveDisplayLabel(shiftState)
    }

    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(6.dp))
            .then(
                if (keySpec.type == KeyType.SPACE) {
                    Modifier.pointerInput(Unit) {
                        var dragAccum = 0f
                        detectHorizontalDragGestures { _, dragAmount ->
                            dragAccum += dragAmount
                            if (dragAccum > 28f) {
                                onCursorMove(1)
                                dragAccum = 0f
                            } else if (dragAccum < -28f) {
                                onCursorMove(-1)
                                dragAccum = 0f
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                onClick = onPress,
                onDoubleClick = onDoubleTap
            ),
        color = bgColor,
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = displayLabel,
                color = textColor,
                fontSize = if (keySpec.type == KeyType.SPACE) 13.sp else 17.sp,
                fontWeight = if (isSpecial) FontWeight.SemiBold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ClipboardPanel(
    items: List<ClipItem>,
    palette: KeyboardColorPalette,
    onPaste: (String) -> Unit,
    onTogglePin: (ClipItem) -> Unit
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Clipboard is empty", color = palette.keyText.copy(alpha = 0.6f))
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(items) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.keyBg)
                        .clickable { onPaste(item.text) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.text,
                        color = palette.keyText,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (item.isPinned) "📌" else "📍",
                        modifier = Modifier
                            .clickable { onTogglePin(item) }
                            .padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmojiPanel(
    palette: KeyboardColorPalette,
    onEmojiClick: (String) -> Unit
) {
    val emojis = listOf(
        "😀", "😂", "🥰", "😊", "🙏", "👍", "❤️", "🔥",
        "🎉", "✨", "👏", "🤝", "💯", "🌍", "🇪🇹", "🇸🇸"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        emojis.chunked(8).forEach { rowEmojis ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowEmojis.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.keyBg)
                            .clickable { onEmojiClick(emoji) }
                            .padding(8.dp)
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

private fun getAmharicSevenOrders(baseChar: String): List<String> {
    val code = baseChar.firstOrNull()?.code ?: return listOf(baseChar)
    if (code in 0x1200..0x135A) {
        val base = (code / 8) * 8
        return (0..6).map { offset -> (base + offset).toChar().toString() }
    }
    return listOf(baseChar)
}

private fun getRowsForState(
    language: KeyboardLanguage,
    layer: KeyboardLayer,
    amharicPage: Int
): List<List<KeySpec>> {
    if (layer == KeyboardLayer.SYMBOLS_1) {
        return listOf(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it) },
            listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) },
            listOf(
                KeySpec("=\\<", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"), KeySpec(";"), KeySpec("!"), KeySpec("?"),
                KeySpec("⌫", type = KeyType.BACKSPACE, weight = 1.3f)
            ),
            listOf(
                KeySpec("ABC", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec(","),
                KeySpec("🌐", type = KeyType.LANGUAGE_SWITCH, weight = 1.1f),
                KeySpec(" ", type = KeyType.SPACE, weight = 3.5f),
                KeySpec("."),
                KeySpec("↵", type = KeyType.ENTER, weight = 1.5f)
            )
        )
    }

    if (layer == KeyboardLayer.SYMBOLS_2) {
        return listOf(
            listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "Δ").map { KeySpec(it) },
            listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").map { KeySpec(it) },
            listOf(
                KeySpec("123", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec("%"), KeySpec("©"), KeySpec("®"), KeySpec("™"), KeySpec("✓"), KeySpec("["), KeySpec("]"),
                KeySpec("⌫", type = KeyType.BACKSPACE, weight = 1.3f)
            ),
            listOf(
                KeySpec("ABC", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec("<"),
                KeySpec("🌐", type = KeyType.LANGUAGE_SWITCH, weight = 1.1f),
                KeySpec(" ", type = KeyType.SPACE, weight = 3.5f),
                KeySpec(">"),
                KeySpec("↵", type = KeyType.ENTER, weight = 1.5f)
            )
        )
    }

    return when (language) {
        KeyboardLanguage.ANYWAA -> listOf(
            listOf("ä", "ë", "ï", "ö", "ø", "ŋ", "ɲ", "ɔ", "ɛ", "ʌ").map {
                KeySpec(primary = it, shifted = it.uppercase(), type = KeyType.SPECIAL_ANYWAA)
            },
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map { KeySpec(it, it.uppercase()) },
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map { KeySpec(it, it.uppercase()) },
            listOf(
                KeySpec("⇧", type = KeyType.SHIFT, weight = 1.3f),
                KeySpec("z", "Z"), KeySpec("x", "X"), KeySpec("c", "C"), KeySpec("v", "V"),
                KeySpec("b", "B"), KeySpec("n", "N"), KeySpec("m", "M"),
                KeySpec("⌫", type = KeyType.BACKSPACE, weight = 1.3f)
            ),
            listOf(
                KeySpec("?123", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec(","),
                KeySpec("🌐", type = KeyType.LANGUAGE_SWITCH, weight = 1.1f),
                KeySpec(" ", type = KeyType.SPACE, weight = 3.5f),
                KeySpec("."),
                KeySpec("↵", type = KeyType.ENTER, weight = 1.5f)
            )
        )

        KeyboardLanguage.ENGLISH -> listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map { KeySpec(it, it.uppercase()) },
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map { KeySpec(it, it.uppercase()) },
            listOf(
                KeySpec("⇧", type = KeyType.SHIFT, weight = 1.3f),
                KeySpec("z", "Z"), KeySpec("x", "X"), KeySpec("c", "C"), KeySpec("v", "V"),
                KeySpec("b", "B"), KeySpec("n", "N"), KeySpec("m", "M"),
                KeySpec("⌫", type = KeyType.BACKSPACE, weight = 1.3f)
            ),
            listOf(
                KeySpec("?123", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec(","),
                KeySpec("🌐", type = KeyType.LANGUAGE_SWITCH, weight = 1.1f),
                KeySpec(" ", type = KeyType.SPACE, weight = 3.5f),
                KeySpec("."),
                KeySpec("↵", type = KeyType.ENTER, weight = 1.5f)
            )
        )

        KeyboardLanguage.AMHARIC -> {
            val page0 = listOf(
                listOf("ሀ", "ለ", "ሐ", "መ", "ሠ", "ረ", "ሰ", "ሸ", "ቀ", "በ").map { KeySpec(it) },
                listOf("ተ", "ቸ", "ኀ", "ነ", "ኘ", "አ", "ከ", "ኸ", "ወ", "ዐ").map { KeySpec(it) },
                listOf(
                    KeySpec("ገጽ2", type = KeyType.AMHARIC_PAGE_TOGGLE, weight = 1.3f),
                    KeySpec("ዘ"), KeySpec("ዠ"), KeySpec("የ"), KeySpec("ደ"), KeySpec("ጀ"), KeySpec("ገ"), KeySpec("ጠ"),
                    KeySpec("⌫", type = KeyType.BACKSPACE, weight = 1.3f)
                )
            )
            val page1 = listOf(
                listOf("ጨ", "ጰ", "ጸ", "ፀ", "ፈ", "ፐ", "ቨ", "ቈ", "ኈ", "ኰ").map { KeySpec(it) },
                listOf("ጐ", "፣", "።", "፤", "፥", "፦", "፧", "፩", "፪", "፫").map { KeySpec(it) },
                listOf(
                    KeySpec("ገጽ1", type = KeyType.AMHARIC_PAGE_TOGGLE, weight = 1.3f),
                    KeySpec("፬"), KeySpec("፭"), KeySpec("፮"), KeySpec("፯"), KeySpec("፰"), KeySpec("፱"), KeySpec("፲"),
                    KeySpec("⌫", type = KeyType.BACKSPACE, weight = 1.3f)
                )
            )
            val bottomRow = listOf(
                KeySpec("?123", type = KeyType.SYMBOLS_TOGGLE, weight = 1.3f),
                KeySpec("፣"),
                KeySpec("🌐", type = KeyType.LANGUAGE_SWITCH, weight = 1.1f),
                KeySpec(" ", type = KeyType.SPACE, weight = 3.5f),
                KeySpec("።"),
                KeySpec("↵", type = KeyType.ENTER, weight = 1.5f)
            )
            (if (amharicPage == 0) page0 else page1) + listOf(bottomRow)
        }
    }
}

