package com.example.doktamazao.ui.screens.payment

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doktamazao.ui.viewmodel.MpesaViewModel
import com.example.doktamazao.ui.viewmodel.PaymentState

@Composable
fun MpesaPaymentScreen(
    mpesaViewModel: MpesaViewModel,
    amount: String = "100",
    onPaymentSuccess: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    val paymentState by mpesaViewModel.paymentResult.collectAsState()

    // Handle success navigation
    LaunchedEffect(paymentState) {
        if (paymentState is PaymentState.Success) {
            mpesaViewModel.resetState()
            onPaymentSuccess()
        }
    }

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
                        listOf(Color(0xFFFFFFFF), Color(0xFFF5F5F5))
                    )
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "M‑PESA",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF008000)
                )
                Text("Lipa Na M‑Pesa", style = MaterialTheme.typography.titleMedium, color = Color(0xFF333333))
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Amount to Pay", style = MaterialTheme.typography.labelLarge, color = Color(0xFF666666))
                        Text(
                            text = "KES $amount",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF008000)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone number (e.g., 254712345678)") },
                    leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color(0xFF008000)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Animated transition for loading/error/success
                AnimatedVisibility(visible = paymentState is PaymentState.Loading) {
                    CircularProgressIndicator(color = Color(0xFF008000))
                }
                AnimatedVisibility(visible = paymentState is PaymentState.Error) {
                    Text(
                        (paymentState as? PaymentState.Error)?.message ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = { mpesaViewModel.initiatePayment(phone, amount) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = phone.isNotEmpty() && paymentState !is PaymentState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008000))
                ) {
                    Text("Send Payment Request", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF008000), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Secured by Safaricom", style = MaterialTheme.typography.labelSmall, color = Color(0xFF666666))
                }
            }
        }
    }
}