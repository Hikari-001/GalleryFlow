package com.galleryflow.data.api

import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit interface for DeepSeek API.
 * DeepSeek is OpenAI-compatible — uses /v1/chat/completions endpoint.
 */
interface DeepSeekApi {

    @POST("v1/chat/completions")
    suspend fun curate(@Body request: CurationRequest): CurationResponse
}
