package com.example.doktamazao.ui.screens.camera

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.doktamazao.R
import com.example.doktamazao.ui.viewmodel.DiagnosisViewModel

@Composable
fun DiagnosisScreen(
    diagnosisViewModel: DiagnosisViewModel,
    onTalkToAI: () -> Unit
) {
    val context = LocalContext.current
    val isLoading by diagnosisViewModel.isLoading.collectAsState()
    val simple by diagnosisViewModel.simpleDiagnosis.collectAsState()
    val detailed by diagnosisViewModel.detailedDiagnosis.collectAsState()

    // Pulsating glow animation for the result card
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFF4CAF50)
            )
        } else if (simple != null) {
            // Glowing card for simple diagnosis
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color(0xFF4CAF50).copy(alpha = glowAlpha),
                        spotColor = Color(0xFF81C784).copy(alpha = glowAlpha)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFF1F8E9), Color(0xFFFFFFFF))
                        )
                    )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = stringResource(R.string.simple_diagnosis),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E5A2E)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = simple!!,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF1B3A1A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Detailed card with subtle golden edge
            if (detailed != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                0f to Color(0xFFFFFDE7),
                                1f to Color(0xFFFFFFFF)
                            )
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Detailed Expert Analysis",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF388E3C)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            detailed!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { shareOnWhatsApp(context, "Crop diagnosis: $simple") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.share_whatsapp), color = Color.White)
                }

                Button(
                    onClick = onTalkToAI,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000))
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.deep_ai), color = Color.White)
                }
            }
        }
    }
}

// keep the existing shareOnWhatsApp function
fun shareOnWhatsApp(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val whatsappIntents = context.packageManager.queryIntentActivities(
        Intent(Intent.ACTION_SEND).setType("text/plain"), PackageManager.MATCH_DEFAULT_ONLY
    ).filter { it.activityInfo.packageName == "com.whatsapp" }
    val chooser = if (whatsappIntents.isNotEmpty()) {
        Intent.createChooser(sendIntent, "Share via").apply {
            `package` = "com.whatsapp" // prefer WhatsApp
        }
    } else {
        Intent.createChooser(sendIntent, "Share via")
    }
    context.startActivity(chooser)
}