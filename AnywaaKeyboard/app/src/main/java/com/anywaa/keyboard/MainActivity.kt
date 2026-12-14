package com.anywaa.keyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF121316),
                    surface = Color(0xFF1E1F24),
                    primary = Color(0xFF3B82F6)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AnywaaHomeScreen()
                }
            }
        }
    }
}

@Composable
fun AnywaaHomeScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember { KeyboardPrefs(context) }

    var isEnabled by remember { mutableStateOf(checkKeyboardEnabled(context)) }
    var isSelected by remember { mutableStateOf(checkKeyboardSelected(context)) }
    var testText by remember { mutableStateOf("") }

    var selectedThemeName by remember { mutableStateOf(prefs.theme) }
    var vibrationEnabled by remember { mutableStateOf(prefs.vibrationEnabled) }
    var soundEnabled by remember { mutableStateOf(prefs.soundOnKeypress) }
    var autoCapsEnabled by remember { mutableStateOf(prefs.autoCaps) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isEnabled = checkKeyboardEnabled(context)
                isSelected = checkKeyboardSelected(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F24)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Anywaa Multilingual Keyboard", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Dha Anywaa (29 Alphabet) • English • አማርኛ", fontSize = 14.sp, color = Color(0xFF9CA3AF))
            }
        }

        SetupStepCard(
            stepNumber = "1",
            title = "Enable Anywaa Keyboard",
            description = "Turn on Anywaa Multilingual Keyboard in your phone's on-screen keyboard settings.",
            buttonText = if (isEnabled) "Enabled ✓" else "Open Keyboard Settings",
            isCompleted = isEnabled,
            onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        )

        SetupStepCard(
            stepNumber = "2",
            title = "Select Active Keyboard",
            description = "Switch your default input method to Anywaa Keyboard.",
            buttonText = if (isSelected) "Selected ✓" else "Choose Keyboard",
            isCompleted = isSelected,
            enabled = isEnabled,
            onClick = {
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F24)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Test Your Keyboard", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = testText,
                    onValueChange = { testText = it },
                    placeholder = { Text("Tap here to type Dha Anywaa, English, or አማርኛ...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                if (testText.isNotEmpty()) {
                    TextButton(onClick = { testText = "" }, modifier = Modifier.align(Alignment.End)) {
                        Text("Clear Text", color = Color(0xFF9CA3AF))
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F24)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Keyboard Theme", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KeyboardTheme.entries.forEach { themeOption ->
                        val isCurrent = selectedThemeName == themeOption.name
                        val previewBg = when (themeOption) {
                            KeyboardTheme.DEFAULT_GREEN -> Color(0xFF065F46)
                            KeyboardTheme.MODERN_DARK -> Color(0xFF2B2D31)
                            KeyboardTheme.HIGH_CONTRAST -> Color(0xFF000000)
                        }
                        val themeLabel = when (themeOption) {
                            KeyboardTheme.DEFAULT_GREEN -> "Green"
                            KeyboardTheme.MODERN_DARK -> "Dark"
                            KeyboardTheme.HIGH_CONTRAST -> "Contrast"
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewBg)
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) Color(0xFF3B82F6) else Color(0xFF3A3D42),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedThemeName = themeOption.name
                                    prefs.theme = themeOption.name
                                }
                        ) {
                            Text(
                                text = if (isCurrent) "✓ $themeLabel" else themeLabel,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F24)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Sound & Typing Feedback", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                SettingToggleRow("Keypress Sound", "Play a click sound when tapping keys", soundEnabled) {
                    soundEnabled = it
                    prefs.soundOnKeypress = it
                }
                HorizontalDivider(color = Color(0xFF2C2E33))
                SettingToggleRow("Haptic Vibration", "Vibrate gently on each key tap", vibrationEnabled) {
                    vibrationEnabled = it
                    prefs.vibrationEnabled = it
                }
                HorizontalDivider(color = Color(0xFF2C2E33))
                SettingToggleRow("Auto-Capitalization", "Capitalize first letter of sentences", autoCapsEnabled) {
                    autoCapsEnabled = it
                    prefs.autoCaps = it
                }
            }
        }
    }
}

@Composable
private fun SetupStepCard(
    stepNumber: String,
    title: String,
    description: String,
    buttonText: String,
    isCompleted: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(         
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F24)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCompleted) Color(0xFF10B981) else Color(0xFF3B82F6))
                ) {
                    Text(stepNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, fontSize = 13.sp, color = Color(0xFF9CA3AF))
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) Color(0xFF065F46) else Color(0xFF3B82F6)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(buttonText, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF9CA3AF))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private fun checkKeyboardEnabled(context: Context): Boolean {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    return imm.enabledInputMethodList.any { it.packageName == context.packageName }
}

private fun checkKeyboardSelected(context: Context): Boolean {
    val currentIme = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    return currentIme?.startsWith("${context.packageName}/") == true
}
