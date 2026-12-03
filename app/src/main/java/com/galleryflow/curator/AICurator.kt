package com.galleryflow.curator

import com.galleryflow.data.api.*
import com.galleryflow.data.model.Exhibition
import com.galleryflow.data.model.Photo
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * AI-powered photo curator using DeepSeek API.
 * Sends photo metadata to the AI and parses the exhibition groupings.
 */
class AICurator(private val api: DeepSeekApi) {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val curationAdapter = moshi.adapter(CurationResult::class.java)

    /**
     * Send photo metadata to DeepSeek and parse the curation result.
     */
    suspend fun curate(photos: List<Photo>): Result<List<Exhibition>> =
        withContext(Dispatchers.IO) {
            try {
                val prompt = buildCurationPrompt(photos)
                val request = CurationRequest(
                    model = "deepseek-chat",
                    messages = listOf(
                        CurationMessage(
                            role = "system",
                            content = CURATION_SYSTEM_PROMPT
                        ),
                        CurationMessage(
                            role = "user",
                            content = prompt
                        )
                    ),
                    temperature = 0.7,
                    maxTokens = 2048
                )

                val response = api.curate(request)

                val content = response.choices
                    .firstOrNull()
                    ?.message
                    ?.content

                if (content.isNullOrBlank()) {
                    return@withContext Result.failure(
                        Exception("Empty response from AI curator")
                    )
                }

                val curationResult = curationAdapter.fromJson(content)
                    ?: return@withContext Result.failure(
                        Exception("Failed to parse AI curator response")
                    )

                val exhibitions = curationResult.exhibitions.mapNotNull { group ->
                    val exhibitionPhotos = group.photoIndexes.mapNotNull { index ->
                        photos.getOrNull(index)
                    }
                    if (exhibitionPhotos.isEmpty()) null
                    else Exhibition(
                        id = "ai_${group.title.hashCode()}_${System.currentTimeMillis()}",
                        title = group.title,
                        narrative = group.narrative,
                        theme = group.theme,
                        photos = exhibitionPhotos
                    )
                }

                Result.success(exhibitions)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Build the curation prompt from photo metadata.
     */
    private fun buildCurationPrompt(photos: List<Photo>): String {
        val photoList = photos.mapIndexed { index, photo ->
            val date = java.text.SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                java.util.Locale.getDefault()
            ).format(java.util.Date(photo.timestamp))

            buildString {
                append("Photo $index: ")
                append("date=$date, ")
                append("name=${photo.displayName}")
                if (photo.width > 0 && photo.height > 0) {
                    append(", dimensions=${photo.width}x${photo.height}")
                }
            }
        }.joinToString("\n")

        return "Curate the following ${photos.size} photos into meaningful exhibitions:\n\n$photoList"
    }

    companion object {
        private val CURATION_SYSTEM_PROMPT = """
You are a cinematic photography curator with the eye of a film director and the soul of a museum curator.

Your task: Group a user's personal photos into meaningful visual exhibitions.

Rules:
- Group by time proximity, lighting mood, emotional tone, and visual scene coherence
- Each group must feel like a film sequence or an art exhibition — not just a folder
- Generate for each group:
  * title: A minimal, cinematic title (3-5 words max, evocative, like a film or art piece)
  * narrative: A 1-2 sentence emotional, film-like narration (like a voiceover or gallery wall text)
  * theme: A single-word theme label (e.g., night, city, memory, warmth, solitude, joy, journey)
  * photo_indexes: Array of photo indices that belong to this group

- Keep output minimal, elegant, and emotionally grounded
- Do NOT hallucinate visual details you cannot infer from metadata
- Group at least 3 photos per exhibition when possible
- Every photo should belong to exactly one exhibition
- Output valid JSON only — no markdown, no commentary

Output format:
{
  "exhibitions": [
    {
      "title": "Night Drift",
      "narrative": "A quiet journey through city lights and empty streets after midnight.",
      "theme": "night",
      "photo_indexes": [0, 2, 5]
    }
  ]
}
""".trimIndent()
    }
}
