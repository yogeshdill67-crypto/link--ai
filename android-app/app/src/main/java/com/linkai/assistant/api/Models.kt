package com.linkai.assistant.api

import java.io.Serializable

data class Trend(
    val source: String,
    val title: String,
    val summary: String,
    val url: String,
    val publishedAt: String
) : Serializable

data class EnhanceRequest(
    val topic: String,
    val rawContent: String,
    val tone: String = "professional"
)

data class EnhanceResponse(
    val enhancedPost: String
)

data class SaveDraftRequest(
    val topic: String,
    val originalSummary: String,
    val enhancedPost: String
)

data class SaveDraftResponse(
    val id: String,
    val message: String
)
