package com.example.doktamazao.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doktamazao.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class DiagnosisViewModel : ViewModel() {
    // Simulated diagnosis (for camera)
    private val _simpleDiagnosis = MutableStateFlow<String?>(null)
    val simpleDiagnosis: StateFlow<String?> = _simpleDiagnosis.asStateFlow()

    private val _detailedDiagnosis = MutableStateFlow<String?>(null)
    val detailedDiagnosis: StateFlow<String?> = _detailedDiagnosis.asStateFlow()

    // Real AI chat response
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Custom OkHttp client with generous timeouts to prevent 504 errors
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)   // 3 minutes for AI to respond
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val api = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(client)   // use our custom client
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GeminiApiService::class.java)

    // Simulated camera diagnosis (unchanged)
    fun diagnose(imageUri: String) {
        _isLoading.value = true
        _simpleDiagnosis.value = "Early blight detected on tomato leaf."
        _detailedDiagnosis.value = """
            Early blight is caused by the fungus Alternaria solani. 
            It appears as dark spots with concentric rings on older leaves.
            Recommended action: Remove affected leaves, apply copper-based fungicide, 
            and ensure proper spacing for air circulation.
        """.trimIndent()
        _isLoading.value = false
    }

    // Real Gemini AI call (for chat) – now with longer timeout
    fun diagnose(apiKey: String, prompt: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiResponse.value = null
            try {
                val request = GeminiRequest(
                    contents = listOf(
                        Content(parts = listOf(Part(text = prompt)))
                    )
                )
                val response = api.generateContent(apiKey = apiKey, request = request)
                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "I couldn't analyse that. Please try again."
                _aiResponse.value = reply
            } catch (e: Exception) {
                _aiResponse.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun reset() {
        _simpleDiagnosis.value = null
        _detailedDiagnosis.value = null
        _aiResponse.value = null
        _isLoading.value = false
    }
}