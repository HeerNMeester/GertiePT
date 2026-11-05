package com.scoutingnvf.gertiept.model

import androidx.annotation.Keep
import java.util.UUID

@Keep
data class Program(
    val id: String = UUID.randomUUID().toString(),
    val date: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val notification: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val requiredTeams: List<String> = emptyList(),
    val time: String = ""
) {
    val formattedDate: String
        get() = when (date.trim()) {
            "2026-04-10" -> "Vrijdag 10 april"
            "2026-04-11" -> "Zaterdag 11 april"
            "2026-04-12" -> "Zondag 12 april"
            else -> date.trim()
        }

    val displayTime: String
        get() = when {
            time.isNotBlank() -> time
            startTime.isNotBlank() && endTime.isNotBlank() -> "$startTime - $endTime"
            startTime.isNotBlank() -> startTime
            else -> ""
        }
}
