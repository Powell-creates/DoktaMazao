package com.example.doktamazao.ui.screens.crops

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CropDetailScreen(crop: Crop) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFDCEFDB), Color(0xFFFFFFFF))
                    )
                )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(crop.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1B3A1A))
                Spacer(modifier = Modifier.height(16.dp))
                DetailRow("Market Price", crop.marketPrice)
                DetailRow("Ideal Soil", crop.soil)
                DetailRow("Climate", crop.climate)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { shareOnWhatsApp(context, "Check out ${crop.name}! Market: ${crop.marketPrice}") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share on WhatsApp", color = Color.White)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("$label: ", fontWeight = FontWeight.Medium)
        Text(value)
    }
}

// Fixed WhatsApp sharing – opens WhatsApp if installed, otherwise shows a chooser
private fun shareOnWhatsApp(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    // Check if WhatsApp is installed and set it as preferred package
    val whatsappIntents = context.packageManager.queryIntentActivities(
        Intent(Intent.ACTION_SEND).setType("text/plain"),
        PackageManager.MATCH_DEFAULT_ONLY
    ).filter { it.activityInfo.packageName == "com.whatsapp" }
    val chooser = if (whatsappIntents.isNotEmpty()) {
        Intent.createChooser(sendIntent, "Share via").apply {
            `package` = "com.whatsapp"
        }
    } else {
        Intent.createChooser(sendIntent, "Share via")
    }
    context.startActivity(chooser)
}