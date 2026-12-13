package com.anywaa.keyboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class KeyboardPalette(
    val keyboardBackground: Color,
    val keyBackground: Color,
    val specialKeyBackground: Color,
    val keyText: Color,
    val secondaryText: Color,
    val accentColor: Color,
    val barBackground: Color
)

fun getKeyboardPalette(theme: KeyboardTheme): KeyboardPalette {
    return when (theme) {
        KeyboardTheme.DARK -> KeyboardPalette(
            keyboardBackground = Color(0xFF16171A),
            keyBackground = Color(0xFF2B2D31),
            specialKeyBackground = Color(0xFF1F2124),
            keyText = Color.White,
            secondaryText = Color(0xFF9CA3AF),
            accentColor = Color(0xFF3B82F6),
            barBackground = Color(0xFF1E1F22)
        )
        KeyboardTheme.LIGHT -> KeyboardPalette(
            keyboardBackground = Color(0xFFD1D5DB),
            keyBackground = Color.White,
            specialKeyBackground = Color(0xFFAEB4BE),
            keyText = Color(0xFF111827),
            secondaryText = Color(0xFF4B5563),
            accentColor = Color(0xFF2563EB),
            barBackground = Color(0xFFE5E7EB)
        )
        KeyboardTheme.ANYWAA_BLUE -> KeyboardPalette(
            keyboardBackground = Color(0xFF0F172A),
            keyBackground = Color(0xFF1E3A8A),
            specialKeyBackground = Color(0xFF172554),
            keyText = Color.White,
            secondaryText = Color(0xFF93C5FD),
            accentColor = Color(0xFF38BDF8),
            barBackground = Color(0xFF0B1120)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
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
    val palette = remember(theme) { getKeyboardPalette(theme) }
    var activePanel by remember(forceSymbolsPanel) {
        mutableStateOf(if (forceSymbolsPanel) ActivePanel.SYMBOLS else ActivePanel.LETTERS)
    }
    var selectedAmharicBase by remember { mutableStateOf<String?>(null) }
    var showPunctuationBar by remember { mutableStateOf(false) }

    val defaultEmojis = remember {
        listOf(
            "😀","😂","🥰","😊","🙏","❤️","🔥","👍","🎉","✨",
            "🇪🇹","🇸🇸","🌍","🤝","👏","💪","😍","😎","🤔","😢",
            "😭","🙌","💯","🎶","☕","🍲","🌞","🌧️","🏠","📚"
        )
    }
    val quickPunctuations = remember { listOf(",", "?", "!", "'", "\"", "-", ":", ";") }
    val symbolRows = remember {
        listOf(
            listOf("1","2","3","4","5","6","7","8","9","0"),
            listOf("@","#","$","_","&","-","+","(",")","/"),
            listOf("*","\"","'",":",";","!","?","~","•","|")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.keyboardBackground)
            .navigationBarsPadding()
            .padding(bottom = 6.dp)
    ) {
        // 1. Suggestion & Tool Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(palette.barBackground)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (suggestions.isNotEmpty() && activePanel == ActivePanel.LETTERS) {
                val arranged = when (suggestions.size) {
                    1 -> listOf(suggestions[0])
                    2 -> listOf(suggestions[1], suggestions[0])
                    else -> listOf(suggestions[1], suggestions[0], suggestions[2])
                }
                arranged.forEachIndexed { idx, word ->
                    val isPrimary = (suggestions.size == 1 && idx == 0) || (suggestions.size >= 2 && idx == 1)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSuggestionClick(word)
                                selectedAmharicBase = null
                            }
                    ) {
                        Text(
                            text = word,
                            color = if (isPrimary) palette.keyText else palette.secondaryText,
                            fontSize = 15.sp,
                            fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (idx < arranged.lastIndex) {
                        VerticalDivider(modifier = Modifier.height(18.dp), color = palette.secondaryText.copy(alpha = 0.3f))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BarToolButton("⌨️ Keys", activePanel == ActivePanel.LETTERS, palette) {
                        activePanel = ActivePanel.LETTERS
                    }
                    BarToolButton("😊 Emoji", activePanel == ActivePanel.EMOJI, palette) {
                        activePanel = if (activePanel == ActivePanel.EMOJI) ActivePanel.LETTERS else ActivePanel.EMOJI
                    }
                    BarToolButton("📋 Clipboard", activePanel == ActivePanel.CLIPBOARD, palette) {
                        activePanel = if (activePanel == ActivePanel.CLIPBOARD) ActivePanel.LETTERS else ActivePanel.CLIPBOARD
                    }
                }
            }
        }

        // 2A. Punctuation Popup Bar
        if (showPunctuationBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.specialKeyBackground)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                quickPunctuations.forEach { punc ->
                    Surface(
                        onClick = {
                            onKeyPress(punc)
                            showPunctuationBar = false
                        },
                        color = palette.keyBackground,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = punc, color = palette.keyText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2B. Amharic 7-Order Fidel Bar
        if (language == KeyboardLanguage.AMHARIC && activePanel == ActivePanel.LETTERS && selectedAmharicBase != null) {
            val orders = remember(selectedAmharicBase) {
                KeyboardLayouts.getAmharicSevenOrders(selectedAmharicBase!!)
            }
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.specialKeyBackground)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items(orders) { fidelChar ->
                    Surface(
                        onClick = {
                            onKeyPress(fidelChar)
                            selectedAmharicBase = null
                        },
                        color = palette.accentColor,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = fidelChar, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Main Panel
        when (activePanel) {
            ActivePanel.EMOJI -> {
                LazyVerticalGrid(
