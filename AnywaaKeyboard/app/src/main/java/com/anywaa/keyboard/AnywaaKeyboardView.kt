package com.anywaa.keyboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class KeyboardPalette(
    val keyboardBackground: Color,
    val keyBackground: Color,
    val keyPressedBackground: Color,
    val specialKeyBackground: Color,
    val keyText: Color,
    val secondaryText: Color,
    val accentColor: Color,
    val barBackground: Color
)

fun getKeyboardPalette(theme: KeyboardTheme): KeyboardPalette = when (theme) {
    KeyboardTheme.DEFAULT_GREEN -> KeyboardPalette(
        keyboardBackground = Color(0xFFEAF4EE),
        keyBackground = Color.White,
        keyPressedBackground = Color(0xFFCEE5D6),
        specialKeyBackground = Color(0xFFD8E9DD),
        keyText = Color(0xFF15251B),
        secondaryText = Color(0xFF52645A),
        accentColor = Color(0xFF138A4A),
        barBackground = Color(0xFFE2EFE7)
    )

    // Matches the sleek Samsung Dark Mode look in your screenshot
    KeyboardTheme.MODERN_DARK, KeyboardTheme.DARK -> KeyboardPalette(
        keyboardBackground = Color(0xFF141414),
        keyBackground = Color(0xFF333333),
        keyPressedBackground = Color(0xFF525252),
        specialKeyBackground = Color(0xFF242424),
        keyText = Color.White,
        secondaryText = Color(0xFFA3A3A3),
        accentColor = Color(0xFF3B82F6),
        barBackground = Color(0xFF141414)
    )

    KeyboardTheme.HIGH_CONTRAST -> KeyboardPalette(
        keyboardBackground = Color.Black,
        keyBackground = Color(0xFF1A1A1A),
        keyPressedBackground = Color(0xFF3D3D3D),
        specialKeyBackground = Color(0xFF262626),
        keyText = Color.Yellow,
        secondaryText = Color.LightGray,
        accentColor = Color.Cyan,
        barBackground = Color.Black
    )

    KeyboardTheme.LIGHT -> KeyboardPalette(
        keyboardBackground = Color(0xFFECEEF2),
        keyBackground = Color.White,
        keyPressedBackground = Color(0xFFD1D5DB),
        specialKeyBackground = Color(0xFFDDE1E7),
        keyText = Color(0xFF111827),
        secondaryText = Color(0xFF6B7280),
        accentColor = Color(0xFF2563EB),
        barBackground = Color(0xFFECEEF2)
    )

    KeyboardTheme.ANYWAA_BLUE -> KeyboardPalette(
        keyboardBackground = Color(0xFF071A3D),
        keyBackground = Color(0xFF17396E),
        keyPressedBackground = Color(0xFF28559C),
        specialKeyBackground = Color(0xFF102B57),
        keyText = Color.White,
        secondaryText = Color(0xFFB8D5FF),
        accentColor = Color(0xFF1677FF),
        barBackground = Color(0xFF0A214A)
    )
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
    val palette = remember(theme) { getKeyboardPalette(theme) }
    val haptics = LocalHapticFeedback.current

    var activePanel by remember(forceSymbolsPanel) {
        mutableStateOf(
            if (forceSymbolsPanel) ActivePanel.SYMBOLS
            else ActivePanel.LETTERS
        )
    }

    var showToolbar by remember { mutableStateOf(false) }
    var symbolsPage by remember { mutableIntStateOf(0) }
    var amharicPage by remember { mutableStateOf(false) }
    var selectedAmharicBase by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.keyboardBackground)
            .navigationBarsPadding()
            .padding(bottom = 6.dp)
    ) {
        // Samsung-Style Top Strip (Suggestions OR Quick Toolbar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(palette.barBackground)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Toggle Button (Switches between Suggestions & Toolbar icons)
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (activePanel != ActivePanel.LETTERS && activePanel != ActivePanel.SYMBOLS) {
                        activePanel = ActivePanel.LETTERS
                        showToolbar = false
                    } else {
                        showToolbar = !showToolbar
                    }
                },
                color = palette.specialKeyBackground,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (showToolbar || (activePanel != ActivePanel.LETTERS && activePanel != ActivePanel.SYMBOLS)) "‹" else "⋮",
                        color = palette.keyText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            if (showToolbar || (activePanel != ActivePanel.LETTERS && activePanel != ActivePanel.SYMBOLS)) {
                // Toolbar Icons (Keys, Emoji, Clipboard, Language)
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Triple("⌨", "Keys", ActivePanel.LETTERS),
                        Triple("😊", "Emoji", ActivePanel.EMOJI),
                        Triple("📋", "Clips", ActivePanel.CLIPBOARD)
                    ).forEach { (icon, label, panel) ->
                        val isSelected = activePanel == panel
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activePanel = panel
                                if (panel == ActivePanel.LETTERS) showToolbar = false
                            },
                            color = if (isSelected) palette.accentColor.copy(alpha = 0.25f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(icon, fontSize = 15.sp)
                                Text(
                                    label,
                                    color = if (isSelected) palette.accentColor else palette.keyText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                // Clean Samsung-Style Pipe-Separated Suggestions
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val displaySuggestions = suggestions.take(3)
                    if (displaySuggestions.isEmpty()) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        displaySuggestions.forEachIndexed { index, word ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
