package com.example.doktamazao.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.doktamazao.R

data class DashboardItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val gradient: Brush,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onCheckPlant: () -> Unit,
    onBestCrops: () -> Unit,
    onTalkAI: () -> Unit,
    onWeather: () -> Unit,
    onMaps: () -> Unit,
    onSettings: () -> Unit,
    onNotes: () -> Unit,
    onCommunity: () -> Unit   // <-- new callback for the Community Marketplace
) {
    val items = listOf(
        DashboardItem(
            icon = Icons.Default.CameraAlt,
            title = stringResource(R.string.check_plant),
            subtitle = "Diagnose diseases",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF00BFA5), Color(0xFF1DE9B6))),
            onClick = onCheckPlant
        ),
        DashboardItem(
            icon = Icons.Default.LocalFlorist,
            title = stringResource(R.string.best_crops),
            subtitle = "Market & soil",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF43A047), Color(0xFF81C784))),
            onClick = onBestCrops
        ),
        DashboardItem(
            icon = Icons.Default.Chat,
            title = stringResource(R.string.talk_ai),
            subtitle = "AI Expert Chat",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF7C4DFF), Color(0xFFB388FF))),
            onClick = onTalkAI
        ),
        DashboardItem(
            icon = Icons.Default.Thermostat,
            title = "Live Weather",
            subtitle = "Current conditions",
            gradient = Brush.horizontalGradient(listOf(Color(0xFFFFA726), Color(0xFFFFCC80))),
            onClick = onWeather
        ),
        DashboardItem(
            icon = Icons.Default.Terrain,
            title = "Nearby Shops",
            subtitle = "Vet & agrovet",
            gradient = Brush.horizontalGradient(listOf(Color(0xFFFFA726), Color(0xFFFFCC80))),
            onClick = onMaps
        ),
        DashboardItem(
            icon = Icons.Default.Edit,
            title = "My Notes",
            subtitle = "Field observations",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF42A5F5), Color(0xFF90CAF9))),
            onClick = onNotes
        ),
        // ─── NEW Community Marketplace card ───
        DashboardItem(
            icon = Icons.Default.Groups,
            title = "Community",
            subtitle = "Marketplace & Q&A",
            gradient = Brush.horizontalGradient(listOf(Color(0xFFE65100), Color(0xFFFFA726))),
            onClick = onCommunity
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard), fontWeight = FontWeight.Bold, color = Color.White) },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E5A2E))
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                ModernDashboardCard(item)
            }
        }
    }
}

@Composable
fun ModernDashboardCard(item: DashboardItem) {
    Card(
        onClick = item.onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .background(item.gradient)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = item.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
            }
        }
    }
}