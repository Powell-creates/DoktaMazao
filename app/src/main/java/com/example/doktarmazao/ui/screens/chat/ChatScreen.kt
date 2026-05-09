package com.example.doktamazao.ui.screens.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doktamazao.ui.viewmodel.DiagnosisViewModel
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

data class ChatMessage(val text: String, val isUser: Boolean)

// ─── African palette ───
private val Terracotta = Color(0xFFCC6B49)
private val Gold = Color(0xFFDAA520)
private val DeepGreen = Color(0xFF2E5A2E)
private val Cream = Color(0xFFFFF8E7)
private val DarkBrown = Color(0xFF4A332D)
private val KenteRed = Color(0xFFB22222)
private val KenteBlue = Color(0xFF1E90FF)
private val Earth = Color(0xFF8B7355)

@Composable
fun ChatScreen(apiKey: String, viewModel: DiagnosisViewModel = viewModel()) {
    var message by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val aiResponse by viewModel.aiResponse.collectAsState()
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val listState = rememberLazyListState()

    // Add AI response to messages
    LaunchedEffect(aiResponse) {
        aiResponse?.let {
            messages.add(ChatMessage(it, isUser = false))
            viewModel.reset()
        }
    }

    // Auto-scroll
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    // Voice input launcher
    val voiceInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spokenText.isNullOrBlank()) {
            messages.add(ChatMessage(spokenText, isUser = true))
            viewModel.diagnose(apiKey, spokenText)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // ── Kente‑inspired header ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Terracotta, Gold, DeepGreen)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column {
                Text(
                    "🌍 Wangari AI Expert",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                // Decorative Kente strip (simulated with small colored rectangles)
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(12) { i ->
                        Box(
                            modifier = Modifier
                                .height(3.dp)
                                .width(8.dp)
                                .background(
                                    when (i % 3) {
                                        0 -> KenteRed
                                        1 -> Gold
                                        else -> KenteBlue
                                    }
                                )
                        )
                    }
                }
            }
        }

        // ── Message list (translucent to show savanna) ──
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .background(Color.Black.copy(alpha = 0.05f))  // very faint tint for readability
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                WangariMessageBubble(msg)
            }
        }

        // Typing indicator
        AnimatedVisibility(visible = isLoading) {
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Text("Wangari is thinking…", style = MaterialTheme.typography.bodySmall, color = DarkBrown)
            }
        }

        // ── Input area with African fabric feel ──
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.9f), Cream.copy(alpha = 0.7f))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                placeholder = { Text("Ask Wangari about your crop…") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.8f),
                    unfocusedContainerColor = Cream.copy(alpha = 0.6f),
                    focusedIndicatorColor = Gold,
                    cursorColor = Terracotta
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // --- Microphone button (NEW) ---
            IconButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sw-KE")   // Swahili
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ongea sasa...")
                    }
                    voiceInputLauncher.launch(intent)
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Speak to Wangari", tint = Gold)
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Golden send button with woven border illusion
            IconButton(
                onClick = {
                    if (message.isNotBlank()) {
                        messages.add(ChatMessage(message, isUser = true))
                        viewModel.diagnose(apiKey, message)
                        message = ""
                    }
                },
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Gold, Terracotta),
                            start = Offset(0f, 0f),
                            end = Offset(1f, 1f)
                        ),
                        CircleShape
                    )
                    .size(48.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun WangariMessageBubble(chatMessage: ChatMessage) {
    val alignment = if (chatMessage.isUser) Alignment.End else Alignment.Start
    val bubbleColors = if (chatMessage.isUser)
        Brush.horizontalGradient(listOf(Terracotta, Gold))
    else
        Brush.horizontalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2)))  // warm cream

    val textColor = if (chatMessage.isUser) Color.White else DarkBrown

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (chatMessage.isUser) 16.dp else 4.dp,
                        bottomEnd = if (chatMessage.isUser) 4.dp else 16.dp
                    )
                )
                .background(bubbleColors)
        ) {
            Text(
                text = chatMessage.text,
                modifier = Modifier.padding(14.dp),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        // Tiny Kente tag underneath AI messages
        if (!chatMessage.isUser) {
            Row(
                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(
                                when (i % 2) {
                                    0 -> Gold
                                    else -> Terracotta
                                }
                            )
                    )
                }
            }
        }
    }
}