package com.scoutingnvf.gertiept.model

import androidx.annotation.Keep
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

fun formatProgramDate(rawDate: String): String {
    val clean = rawDate.trim()
    if (clean.isBlank()) return ""

    when (clean) {
        "2026-04-10", "10-04-2026" -> return "Vrijdag 10 april"
        "2026-04-11", "11-04-2026" -> return "Zaterdag 11 april"
        "2026-04-12", "12-04-2026" -> return "Zondag 12 april"
        "2027-04-09", "09-04-2027" -> return "Vrijdag 9 april"
        "2027-04-10", "10-04-2027" -> return "Zaterdag 10 april"
        "2027-04-11", "11-04-2027" -> return "Zondag 11 april"
    }

    val formats = listOf(
        "yyyy-MM-dd",
        "dd-MM-yyyy",
        "yyyy/MM/dd",
        "dd/MM/yyyy"
    )

    for (fmt in formats) {
        try {
            val sdf = SimpleDateFormat(fmt, Locale.getDefault())
            val parsedDate = sdf.parse(clean)
            if (parsedDate != null) {
                val outSdf = SimpleDateFormat("EEEE d MMMM", Locale.forLanguageTag("nl-NL"))
                val formatted = outSdf.format(parsedDate)
                return formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
        } catch (_: Exception) {}
    }

    return clean
}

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
        get() = formatProgramDate(date)

    val displayTime: String
        get() = when {
            time.isNotBlank() -> time
            startTime.isNotBlank() && endTime.isNotBlank() -> "$startTime - $endTime"
            startTime.isNotBlank() -> startTime
            else -> ""
        }
}
