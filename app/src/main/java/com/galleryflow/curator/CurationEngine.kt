package com.galleryflow.curator

import com.galleryflow.data.model.Exhibition
import com.galleryflow.data.model.Photo
import java.util.concurrent.TimeUnit

/**
 * Fallback rule-based curation engine.
 * Groups photos by time proximity when AI is unavailable.
 */
class CurationEngine {

    companion object {
        private val TIME_GAP_THRESHOLD = TimeUnit.HOURS.toMillis(4)
        private val EXHIBITION_NAMES = listOf(
            "Morning Light" to "warmth",
            "Day Unfolding" to "journey",
            "Golden Hour" to "memory",
            "Evening Quiet" to "solitude",
            "Night Drift" to "night",
            "City Pulse" to "city",
            "Quiet Moments" to "stillness",
            "Gathered Light" to "light",
            "Days Passing" to "time",
            "Untitled Memory" to "memory"
        )
    }

    /**
     * Group photos into exhibitions based on time gaps.
     * Photos taken within TIME_GAP_THRESHOLD of each other
     * are grouped together.
     */
    fun curateByTimeGroups(photos: List<Photo>): List<Exhibition> {
        if (photos.isEmpty()) return emptyList()

        // Sort by timestamp ascending
        val sorted = photos.sortedBy { it.timestamp }

        // Group by time proximity
        val groups = mutableListOf<MutableList<Photo>>()
        var currentGroup = mutableListOf(sorted.first())
        groups.add(currentGroup)

        for (i in 1 until sorted.size) {
            val gap = sorted[i - 1].timestamp - sorted[i].timestamp
            if (kotlin.math.abs(gap) <= TIME_GAP_THRESHOLD) {
                currentGroup.add(sorted[i])
            } else {
                currentGroup = mutableListOf(sorted[i])
                groups.add(currentGroup)
            }
        }

        // Convert groups to exhibitions
        return groups
            .filter { it.size >= 2 }
            .mapIndexed { index, groupPhotos ->
                val nameIndex = index % EXHIBITION_NAMES.size
                val (title, theme) = EXHIBITION_NAMES[nameIndex]

                // Generate a simple narrative based on the time range
                val firstTime = groupPhotos.first().timestamp
                val lastTime = groupPhotos.last().timestamp
                val narrative = generateNarrative(groupPhotos.size, firstTime, lastTime, theme)

                Exhibition(
                    id = "time_${index}_${firstTime}",
                    title = title,
                    narrative = narrative,
                    theme = theme,
                    photos = groupPhotos.sortedByDescending { it.timestamp }
                )
            }
    }

    private fun generateNarrative(
        photoCount: Int,
        firstTimestamp: Long,
        lastTimestamp: Long,
        theme: String
    ): String {
        val dateFormat = java.text.SimpleDateFormat(
            "MMM d",
            java.util.Locale.getDefault()
        )
        val firstDate = dateFormat.format(java.util.Date(lastTimestamp))
        val lastDate = dateFormat.format(java.util.Date(firstTimestamp))

        val timePhrases = when {
            firstDate == lastDate -> "on $firstDate"
            else -> "from $lastDate to $firstDate"
        }

        return when (theme) {
            "night" -> "Moments captured in the quiet darkness $timePhrases."
            "morning" -> "The world waking up, one frame at a time $timePhrases."
            "memory" -> "Fragments of time preserved in $photoCount frames $timePhrases."
            "journey" -> "A path unfolding through $photoCount moments $timePhrases."
            "warmth" -> "Light and warmth gathered across $photoCount images $timePhrases."
            "solitude" -> "Quiet reflections in a world of their own $timePhrases."
            else -> "$photoCount moments woven together $timePhrases."
        }
    }
}
