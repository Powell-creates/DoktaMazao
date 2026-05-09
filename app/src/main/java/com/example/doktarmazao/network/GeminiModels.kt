package com.example.doktamazao.network

data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: Instruction? = null
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null   // for images if needed later
)

data class InlineData(
    val mimeType: String,
    val data: String   // Base64
)

data class Instruction(
    val parts: List<Part>
)

data class GeminiResponse(
    val candidates: List<Candidate>?
)

data class Candidate(
    val content: Content
)