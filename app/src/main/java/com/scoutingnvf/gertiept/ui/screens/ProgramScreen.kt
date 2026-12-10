package com.scoutingnvf.gertiept.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.getTeamColorHex
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun parseProgramDateTimeToCalendar(dateStr: String, timeStr: String, now: Calendar): Calendar? {
    if (timeStr.isBlank()) return null
    val cleanTime = timeStr.trim()
    val cleanDate = dateStr.trim()

    val timeMatch = Regex("(\\d{1,2}):(\\d{2})").find(cleanTime) ?: return null
    val hour = timeMatch.groupValues[1].toIntOrNull() ?: return null
    val minute = timeMatch.groupValues[2].toIntOrNull() ?: return null

    if (cleanDate.isBlank()) {
        return null
    }

    // 1. YYYY-MM-DD of YYYY/MM/DD
    val yyyyMmDd = Regex("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})").find(cleanDate)
    if (yyyyMmDd != null) {
        val (y, m, d) = yyyyMmDd.destructured
        return Calendar.getInstance().apply {
            set(y.toInt(), m.toInt() - 1, d.toInt(), hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    // 2. DD-MM-YYYY of DD/MM/YYYY
    val ddMmYyyy = Regex("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{4})").find(cleanDate)
    if (ddMmYyyy != null) {
        val (d, m, y) = ddMmYyyy.destructured
        return Calendar.getInstance().apply {
            set(y.toInt(), m.toInt() - 1, d.toInt(), hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    // 3. Nederlandse tekst datums (bijv. "Vrijdag 10 april 2026", "10 april", "Zaterdag 11 april")
    val monthNames = mapOf(
        "januari" to 0, "jan" to 0,
        "februari" to 1, "feb" to 1,
        "maart" to 2, "mrt" to 2,
        "april" to 3, "apr" to 3,
        "mei" to 4,
        "juni" to 5, "jun" to 5,
        "juli" to 6, "jul" to 6,
        "augustus" to 7, "aug" to 7,
        "september" to 8, "sep" to 8, "sept" to 8,
        "oktober" to 9, "okt" to 9,
        "november" to 10, "nov" to 10,
        "december" to 11, "dec" to 11
    )

    val cleanLower = cleanDate.lowercase()
    val dayMatch = Regex("(\\d{1,2})\\s+([a-z]+)(\\s+(\\d{4}))?").find(cleanLower)
    if (dayMatch != null) {
        val dayNum = dayMatch.groupValues[1].toIntOrNull()
        val monthStr = dayMatch.groupValues[2]
        val yearStr = dayMatch.groupValues[4]
        val monthNum = monthNames[monthStr]

        if (dayNum != null && monthNum != null) {
            val yearNum = yearStr.toIntOrNull() ?: now.get(Calendar.YEAR)
            return Calendar.getInstance().apply {
                set(yearNum, monthNum, dayNum, hour, minute, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }

    return null
}

fun isProgramActiveNow(program: Program): Boolean {
    try {
        val now = Calendar.getInstance()
        val startTime = program.startTime.trim()
        val endTime = program.endTime.trim()
        if (startTime.isBlank() || program.date.isBlank()) return false

        val startCal = parseProgramDateTimeToCalendar(program.date, startTime, now) ?: return false
        val endCal = if (endTime.isNotBlank()) {
            parseProgramDateTimeToCalendar(program.date, endTime, now) ?: (startCal.clone() as Calendar).apply { add(Calendar.HOUR_OF_DAY, 1) }
        } else {
            (startCal.clone() as Calendar).apply { add(Calendar.HOUR_OF_DAY, 1) }
        }

        return !now.before(startCal) && !now.after(endCal)
    } catch (_: Exception) {
        return false
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgramScreen(
    programs: List<Program>,
    userRole: String? = null,
    onProgramSelected: (Program) -> Unit,
    modifier: Modifier = Modifier
) {
    val availableDates = remember(programs) {
        val dates = programs.map { it.formattedDate }.filter { it.isNotBlank() }.distinct()
        if (dates.isNotEmpty()) dates + "Alle" else listOf("Alle")
    }

    var selectedDayFilter by remember(availableDates) {
        val now = Calendar.getInstance()
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayIso = sdfDate.format(now.time)
        val todayProgramDate = programs.find { it.date.trim() == todayIso }?.formattedDate

        val defaultDay = if (todayProgramDate != null && availableDates.contains(todayProgramDate)) {
            todayProgramDate
        } else {
            availableDates.firstOrNull() ?: "Alle"
        }
        mutableStateOf(defaultDay)
    }
    var selectedTeamFilter by remember { mutableStateOf("Alle") }

    val availableTeams = remember(userRole) {
        if (!userRole.isNullOrBlank()) {
            listOf("Alle", "Mijn Rol")
        } else {
            listOf("Alle")
        }
    }

    val filteredPrograms = remember(programs, selectedDayFilter, selectedTeamFilter, userRole) {
        programs.filter { program ->
            val matchesDay = if (selectedDayFilter == "Alle") true else program.formattedDate == selectedDayFilter
            val matchesTeam = when (selectedTeamFilter) {
                "Mijn Rol" -> !userRole.isNullOrBlank() && program.requiredTeams.any {
                    it.contains(userRole, ignoreCase = true) || userRole.contains(it, ignoreCase = true)
                }
                else -> true
            }
            matchesDay && matchesTeam
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                Text(
                    text = "Kampprogramma",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Draaiboek",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dag Filter
            if (availableDates.size > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "Filter op dag: ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(availableDates) { date ->
                            FilterChip(
                                selected = selectedDayFilter == date,
                                onClick = { selectedDayFilter = date },
                                label = { Text(date) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Team Filter
            if (availableTeams.size > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Filter op team: ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    availableTeams.forEach { team ->
                        val isMyRole = team == "Mijn Rol"
                        FilterChip(
                            selected = selectedTeamFilter == team,
                            onClick = { selectedTeamFilter = team },
                            label = {
                                Text(
                                    if (isMyRole) "⭐ Mijn Rol ($userRole)" else "Alle Teams"
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (filteredPrograms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = if (programs.isEmpty())
                                "Het programma wordt later ingevuld."
                            else
                                "Geen programma-onderdelen gevonden voor dit filter.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (programs.isEmpty()) {
                            Text(
                                text = "Een beheerder kan het programma of draaiboek uploaden via CSV in het Beheer menu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredPrograms, key = { it.id }) { program ->
                        val isActive = isProgramActiveNow(program)

                        Card(
                            onClick = { onProgramSelected(program) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = if (isActive) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = program.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (isActive) {
                                        SuggestionChip(
                                            onClick = {},
                                            label = {
                                                Text(
                                                    text = "🟢 NU BEZIG",
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1B5E20)
                                                )
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color(0xFF2E7D32),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer
                                            ),
                                            modifier = Modifier.height(28.dp)
                                        )
                                    }
                                }

                                if (program.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = program.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val timeStr = program.displayTime
                                    val dateStr = program.formattedDate.ifBlank { program.date }

                                    if (dateStr.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = if (isActive) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = dateStr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isActive) Color(0xFF1B5E20) else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }

                                    if (timeStr.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = if (isActive) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = timeStr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isActive) Color(0xFF1B5E20) else MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (program.location.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = program.location,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }

                                if (program.requiredTeams.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        program.requiredTeams.forEach { team ->
                                            val teamColor = Color(getTeamColorHex(team))
                                            val isUserRoleMatch = !userRole.isNullOrBlank() && (
                                                team.contains(userRole, ignoreCase = true) || userRole.contains(team, ignoreCase = true)
                                            )

                                            SuggestionChip(
                                                onClick = {},
                                                icon = {
                                                    if (isUserRoleMatch) {
                                                        Icon(
                                                            imageVector = Icons.Default.Star,
                                                            contentDescription = null,
                                                            tint = teamColor,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                },
                                                label = {
                                                    Text(
                                                        text = team,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = if (isUserRoleMatch) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                colors = SuggestionChipDefaults.suggestionChipColors(
                                                    containerColor = if (isUserRoleMatch) teamColor.copy(alpha = 0.25f) else teamColor.copy(alpha = 0.1f),
                                                    labelColor = teamColor
                                                ),
                                                modifier = Modifier.height(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
