package com.example.doktamazao.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.doktamazao.R
import com.example.doktamazao.ui.auth.AuthViewModel

// ── Contact details ──
private fun contactItems() = listOf(
    ContactItem("Phone", "++254 793889259", Icons.Default.Call, "tel:+254 793889259"),
    ContactItem("WhatsApp", "+254 793889259", Icons.Default.Phone, "https://wa.me/254793889259"),
    ContactItem("Email", "powellcreates@gmail.com", Icons.Default.Email, "powellcreates@gmail.com"),
    ContactItem("Office", "Nairobi, Kenya", Icons.Default.LocationOn, null)
)

private fun helpItems() = listOf(
    ContactItem("Phone", "+254 793889259", Icons.Default.Call, "tel:+254793889259"),
    ContactItem("Email", "powellcreates@gmail.com", Icons.Default.Email, "powellcreates@gmail.com"),
    ContactItem("WhatsApp", "+254 793889259", Icons.Default.Phone, "https://wa.me/254793889259"),
)

data class ContactItem(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val actionUrl: String?   // e.g., tel:, mailto:, https://wa.me/
)

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onLoggedOut: () -> Unit,
    onGift: () -> Unit,
    onChangeLanguage: () -> Unit,
    onProfile: () -> Unit
) {
    var showTermsDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }  // <-- New

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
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
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B3A1A)
                )
                Spacer(modifier = Modifier.height(24.dp))

                // My Profile
                OutlinedButton(
                    onClick = onProfile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF388E3C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("My Profile", color = Color(0xFF333333))
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Terms and Conditions
                OutlinedButton(
                    onClick = { showTermsDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Article, contentDescription = null, tint = Color(0xFF388E3C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.terms_title), color = Color(0xFF333333))
                }
                Spacer(modifier = Modifier.height(12.dp))

                // About Dokta Mazao
                OutlinedButton(
                    onClick = { showAboutDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF388E3C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("About Dokta Mazao", color = Color(0xFF333333))
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Contact Us
                OutlinedButton(
                    onClick = { showContactDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = Color(0xFF388E3C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contact Us", color = Color(0xFF333333))
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Help Centre
                OutlinedButton(
                    onClick = { showHelpDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Help, contentDescription = null, tint = Color(0xFF388E3C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Help Centre", color = Color(0xFF333333))
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Change Language
                OutlinedButton(
                    onClick = onChangeLanguage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = Color(0xFF388E3C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Language", color = Color(0xFF333333))
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Gift button
                Button(
                    onClick = onGift,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFF69B4), Color(0xFFFFA500))
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Send a Gift – KES 10",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                // Logout
                OutlinedButton(
                    onClick = {
                        authViewModel.logout()
                        onLoggedOut()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color(0xFFB00020))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", color = Color(0xFFB00020), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // ─── Terms Dialog ───
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text(stringResource(R.string.terms_title)) },
            text = {
                Text(
                    text = stringResource(R.string.terms_text),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) { Text("Close") }
            }
        )
    }

    // ─── Contact Us Dialog ───
    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Contact Dokta Mazao", fontWeight = FontWeight.Bold, color = Color(0xFF1B3A1A)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    contactItems().forEach { item ->
                        ContactRow(item)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false }) { Text("Close") }
            }
        )
    }

    // ─── Help Centre Dialog ───
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help Centre", fontWeight = FontWeight.Bold, color = Color(0xFF1B3A1A)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    helpItems().forEach { item ->
                        ContactRow(item)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Close") }
            }
        )
    }

    // ─── About Dialog ───
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text("About Dokta Mazao", fontWeight = FontWeight.Bold, color = Color(0xFF1B3A1A))
            },
            text = {
                Text(
                    text = "Dokta Mazao is a smart farming assistant built for Kenyan farmers. " +
                            "It helps diagnose crop diseases, recommends the best crops based on " +
                            "soil and market, provides live weather updates, and connects you to " +
                            "a vibrant community of farmers. With voice‑powered AI and M‑Pesa " +
                            "integration, your farm's success is just a tap away.\n\n" +
                            "Version 1.0 · Developed with ❤️ in Kenya",
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ContactRow(contact: ContactItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = contact.icon,
                contentDescription = null,
                tint = Color(0xFF388E3C),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = contact.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.DarkGray
                )
                Text(
                    text = contact.value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1B3A1A)
                )
            }
        }
    }
}