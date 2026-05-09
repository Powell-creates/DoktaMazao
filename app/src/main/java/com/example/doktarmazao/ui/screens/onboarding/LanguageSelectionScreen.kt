package com.example.doktamazao.ui.screens.onboarding

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doktamazao.MainActivity
import com.example.doktamazao.R
import com.example.doktamazao.util.LanguageManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun LanguageSelectionScreen(
    navToNext: () -> Unit,
    forceShow: Boolean = false   // when true, always show the picker (used from Settings)
) {
    val context = LocalContext.current
    val languageManager = remember { LanguageManager(context) }
    val scope = rememberCoroutineScope()
    var alreadyChosen by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val savedLang = languageManager.selectedLanguage.first()
        if (!forceShow && (savedLang == LanguageManager.ENGLISH || savedLang == LanguageManager.SWAHILI)) {
            alreadyChosen = true
            navToNext()
        } else {
            visible = true
        }
    }

    AnimatedVisibility(visible = visible) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xEEFFFFFF), Color(0xFFFFFFFF))
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🌍", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.language_selection_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B3A1A)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            scope.launch { languageManager.setLanguage(LanguageManager.ENGLISH); restartActivity(context) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) { Text("🇬🇧  " + stringResource(R.string.english), fontWeight = FontWeight.Medium) }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch { languageManager.setLanguage(LanguageManager.SWAHILI); restartActivity(context) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                    ) { Text("🇰🇪  " + stringResource(R.string.swahili), fontWeight = FontWeight.Medium) }
                }
            }
        }
    }
}

fun restartActivity(context: Context) {
    val intent = Intent(context, MainActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    context.startActivity(intent)
}