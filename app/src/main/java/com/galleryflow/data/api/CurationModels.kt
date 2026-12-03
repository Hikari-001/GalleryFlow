package com.galleryflow.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Request sent to DeepSeek API for photo curation.
 */
@JsonClass(generateAdapter = true)
data class CurationRequest(
    @Json(name = "model") val model: String = "deepseek-chat",
    @Json(name = "messages") val messages: List<CurationMessage>,
    @Json(name = "temperature") val temperature: Double = 0.7,
    @Json(name = "max_tokens") val maxTokens: Int = 2048,
    @Json(name = "response_format") val responseFormat: ResponseFormat = ResponseFormat()
)

@JsonClass(generateAdapter = true)
data class CurationMessage(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

@JsonClass(generateAdapter = true)
data class ResponseFormat(
    @Json(name = "type") val type: String = "json_object"
)

/**
 * Response from DeepSeek API.
 */
@JsonClass(generateAdapter = true)
data class CurationResponse(
    @Json(name = "id") val id: String? = null,
    @Json(name = "choices") val choices: List<CurationChoice> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CurationChoice(
    @Json(name = "message") val message: CurationResponseMessage = CurationResponseMessage()
)

@JsonClass(generateAdapter = true)
data class CurationResponseMessage(
    @Json(name = "content") val content: String = ""
)

/**
 * The parsed JSON structure expected from AI curation output.
 */
@JsonClass(generateAdapter = true)
data class CurationResult(
    @Json(name = "exhibitions") val exhibitions: List<ExhibitionGroup> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ExhibitionGroup(
    @Json(name = "title") val title: String,
    @Json(name = "narrative") val narrative: String,
    @Json(name = "theme") val theme: String,
    @Json(name = "photo_indexes") val photoIndexes: List<Int> = emptyList()
)
