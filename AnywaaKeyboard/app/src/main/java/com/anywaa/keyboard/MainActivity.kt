package com.anywaa.keyboard

import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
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
                colorScheme = lightColorScheme(
                    background = Color(0xFFF3F7FC),
                    surface = Color.White,
                    primary = Color(0xFF1266EE),
                    secondary = Color(0xFF138A4A),
                    tertiary = Color(0xFFFFD60A),
                    onBackground = Color(0xFF10213D),
                    onSurface = Color(0xFF10213D)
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

    var selectedThemeName by remember { mutableStateOf(KeyboardTheme.fromPreference(prefs.theme).name) }
    var vibrationEnabled by remember { mutableStateOf(prefs.vibrationEnabled) }
    var soundEnabled by remember { mutableStateOf(prefs.soundOnKeypress) }
    var autoCapsEnabled by remember { mutableStateOf(prefs.autoCaps) }
    var crashReport by remember { mutableStateOf(readRecentKeyboardCrashReport(context)) }

    crashReport?.let { report ->
        AlertDialog(
            onDismissRequest = { crashReport = null },
            title = { Text("Keyboard crash report") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "A recent keyboard crash was recorded on this phone. Copy this report and send it to the developer.",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(report, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Keyboard crash report", report))
                    crashReport = null
                }) {
                    Text("Copy report")
                }
            },
            dismissButton = {
                TextButton(onClick = { crashReport = null }) {
                    Text("Close")
                }
            }
        )
    }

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
            .background(Color(0xFFF3F7FC))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1E49)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = "Anywaa multilingual keyboard",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(188.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Type • Learn • Connect",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Text(
                    "Anywaa • English • አማርኛ",
                    fontSize = 13.sp,
                    color = Color(0xFFB8D5FF),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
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
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Try your keyboard", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10213D))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = testText,
                    onValueChange = { testText = it },
                    placeholder = { Text("Type in Anywaa, English, or አማርኛ…") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                if (testText.isNotEmpty()) {
                    TextButton(onClick = { testText = "" }, modifier = Modifier.align(Alignment.End)) {
                        Text("Clear", color = Color(0xFF1266EE))
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Keyboard style", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10213D))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        KeyboardTheme.ANYWAA_BLUE,
                        KeyboardTheme.DEFAULT_GREEN,
                        KeyboardTheme.MODERN_DARK,
                        KeyboardTheme.HIGH_CONTRAST,
                        KeyboardTheme.LIGHT
                    ).forEach { themeOption ->
                        val isCurrent = selectedThemeName == themeOption.name
                        val previewBg = when (themeOption) {
                            KeyboardTheme.DEFAULT_GREEN -> Color(0xFF065F46)
                            KeyboardTheme.MODERN_DARK -> Color(0xFF2B2D31)
                            KeyboardTheme.HIGH_CONTRAST -> Color(0xFF000000)
                            KeyboardTheme.DARK -> Color(0xFF2B2D31)
                            KeyboardTheme.LIGHT -> Color(0xFFE5E7EB)
                            KeyboardTheme.ANYWAA_BLUE -> Color(0xFF0B1E49)
                        }
                        val themeLabel = when (themeOption) {
                            KeyboardTheme.DEFAULT_GREEN -> "Green"
                            KeyboardTheme.MODERN_DARK -> "Dark"
                            KeyboardTheme.HIGH_CONTRAST -> "Contrast"
                            KeyboardTheme.DARK -> "Dark"
                            KeyboardTheme.LIGHT -> "Light"
                            KeyboardTheme.ANYWAA_BLUE -> "Anywaa Blue"
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(106.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewBg)
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) Color(0xFF1266EE) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedThemeName = themeOption.name
                                    prefs.theme = themeOption.name
                                }
                        ) {
                            Text(
                                text = if (isCurrent) "✓ $themeLabel" else themeLabel,
                                color = if (themeOption == KeyboardTheme.LIGHT) Color(0xFF10213D) else Color.White,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Typing feedback", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10213D))
                SettingToggleRow("Keypress Sound", "Play a click sound when tapping keys", soundEnabled) {
                    soundEnabled = it
                    prefs.soundOnKeypress = it
                }
                HorizontalDivider(color = Color(0xFFE2E8F0))
                SettingToggleRow("Haptic Vibration", "Vibrate gently on each key tap", vibrationEnabled) {
                    vibrationEnabled = it
                    prefs.vibrationEnabled = it
                }
                HorizontalDivider(color = Color(0xFFE2E8F0))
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCompleted) Color(0xFF138A4A) else Color(0xFF1266EE))
                ) {
                    Text(stepNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF10213D))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, fontSize = 13.sp, color = Color(0xFF5B6B82))
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) Color(0xFF138A4A) else Color(0xFF1266EE)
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
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color(0xFF10213D))
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF5B6B82))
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
