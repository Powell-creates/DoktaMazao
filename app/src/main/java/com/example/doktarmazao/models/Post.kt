package com.example.doktamazao.models

data class Post(
    val id: String = "",
    val userId: String = "",
    val userName: String = "Farmer",
    val type: String = "question", // "question" or "product"
    val content: String = "",
    val price: String = "",        // only for products
    val imageUrl: String = "",     // optional image
    val contact: String = "",      // WhatsApp number
    val timestamp: Long = System.currentTimeMillis()
)