package com.linkai.assistant.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("trends")
    suspend fun getTrends(): List<Trend>

    @POST("enhance")
    suspend fun enhancePost(@Body request: EnhanceRequest): EnhanceResponse

    @POST("drafts")
    suspend fun saveDraft(@Body request: SaveDraftRequest): SaveDraftResponse
}
