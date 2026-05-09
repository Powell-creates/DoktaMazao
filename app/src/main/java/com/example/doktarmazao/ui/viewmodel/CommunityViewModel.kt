package com.example.doktamazao.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doktamazao.models.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CommunityViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                db.collection("posts")
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            _isLoading.value = false
                            return@addSnapshotListener
                        }
                        val list = mutableListOf<Post>()
                        snapshot?.documents?.forEach { doc ->
                            val post = doc.toObject(Post::class.java)?.copy(id = doc.id)
                            if (post != null) list.add(post)
                        }
                        _posts.value = list
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    fun createPost(
        type: String,
        content: String,
        price: String,
        imageUrl: String,
        contact: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val user = auth.currentUser
            val post = Post(
                userId = user?.uid ?: "unknown",
                userName = user?.email?.substringBefore("@") ?: "Farmer",
                type = type,
                content = content,
                price = price,
                imageUrl = imageUrl,
                contact = contact,
                timestamp = System.currentTimeMillis()
            )
            db.collection("posts").add(post).await()
            onComplete()
        }
    }

    // Delete function – inside the class
    fun deletePost(postId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            db.collection("posts").document(postId).delete().await()
            onComplete()
        }
    }
}