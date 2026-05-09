package com.example.doktamazao.ui.screens.community

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberImagePainter
import com.example.doktamazao.ui.viewmodel.CommunityViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CreatePostScreen(onBack: () -> Unit, onPostCreated: () -> Unit) {
    val context = LocalContext.current
    val viewModel: CommunityViewModel = viewModel()
    var type by remember { mutableStateOf("question") }
    var content by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (!success) imageUri = null
    }

    val requestCameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermissionGranted = granted
        if (granted) {
            val photoFile = createImageFile(context)
            imageUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            cameraLauncher.launch(imageUri!!)
        } else {
            Toast.makeText(context, "Camera permission is required to take a photo.", Toast.LENGTH_LONG).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { imageUri = it }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("New Post", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Type toggle
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(selected = type == "question", onClick = { type = "question" },
                label = { Text("Question") },
                leadingIcon = if (type == "question") {{ Icon(Icons.Default.QuestionAnswer, null, Modifier.size(16.dp)) }} else null)
            FilterChip(selected = type == "product", onClick = { type = "product" },
                label = { Text("Product") },
                leadingIcon = if (type == "product") {{ Icon(Icons.Default.ShoppingCart, null, Modifier.size(16.dp)) }} else null)
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = content, onValueChange = { content = it },
            label = { Text(if (type == "question") "Your question..." else "Describe your product...") },
            modifier = Modifier.fillMaxWidth(), minLines = 3)
        Spacer(modifier = Modifier.height(12.dp))

        if (type == "product") {
            OutlinedTextField(value = price, onValueChange = { price = it },
                label = { Text("Price (KES)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(value = contact, onValueChange = { contact = it },
            label = { Text("WhatsApp number (optional)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            leadingIcon = { Icon(Icons.Default.Phone, null) })
        Spacer(modifier = Modifier.height(12.dp))

        // Image upload row
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    if (cameraPermissionGranted) {
                        val photoFile = createImageFile(context)
                        imageUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                        cameraLauncher.launch(imageUri!!)
                    } else {
                        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.CameraAlt, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Take Photo")
            }
            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Image, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gallery")
            }
        }

        // Image preview
        imageUri?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Box {
                Image(
                    painter = rememberImagePainter(it),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = { imageUri = null },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // ---- HUGE POST BUTTON ----
        Button(
            onClick = {
                viewModel.createPost(
                    type = type,
                    content = content,
                    price = price,
                    imageUrl = imageUri.toString(),
                    contact = contact
                ) {
                    onPostCreated()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),   // taller
            enabled = content.isNotBlank(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
        ) {
            Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("POST", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}

private fun createImageFile(context: android.content.Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    return File.createTempFile("JPEG_${timeStamp}_", ".jpg", dir)
}