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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.getTeamColorHex
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun isProgramActiveNow(program: Program): Boolean {
    try {
        val now = Calendar.getInstance()
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdfDate.format(now.time)

        val programDate = program.date.trim()
        if (programDate.isNotBlank() && programDate != todayStr) {
            return false
        }

        val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
        val nowTimeStr = sdfTime.format(now.time)
        val currentTime = sdfTime.parse(nowTimeStr) ?: return false

        val startTime = if (program.startTime.isNotBlank()) sdfTime.parse(program.startTime) else null
        val endTime = if (program.endTime.isNotBlank()) sdfTime.parse(program.endTime) else null

        if (startTime != null && endTime != null) {
            return !currentTime.before(startTime) && !currentTime.after(endTime)
        }
    } catch (e: Exception) {
        return false
    }
    return false
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgramScreen(
    programs: List<Program>,
    userRole: String? = null,
    onProgramSelected: (Program) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDayFilter by remember { mutableStateOf("Alle") }
    var selectedTeamFilter by remember { mutableStateOf("Alle") }

    val availableDates = remember(programs) {
        val dates = programs.map { it.formattedDate }.filter { it.isNotBlank() }.distinct()
        listOf("Alle") + dates
    }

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
                    text = "#RSW_NVF Draaiboek",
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
                                containerColor = if (isActive) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = if (isActive) BorderStroke(2.dp, Color(0xFF2E7D32)) else null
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
                                                containerColor = Color(0xFFC8E6C9)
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

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val timeStr = program.displayTime
                                    if (timeStr.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = if (isActive) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (program.formattedDate.isNotBlank() && selectedDayFilter == "Alle")
                                                "${program.formattedDate} • $timeStr"
                                            else
                                                timeStr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isActive) Color(0xFF1B5E20) else MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (program.location.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(16.dp))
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
