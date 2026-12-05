package com.scoutingnvf.gertiept.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.Subcamp
import com.scoutingnvf.gertiept.ui.theme.GertieTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KitchenScreen(
    patrols: List<Patrol>,
    subcamps: List<Subcamp> = SampleData.defaultSubcamps,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubcampFilter by remember { mutableStateOf("Alle") }
    var showOnlyDiets by remember { mutableStateOf(false) }

    // Statistieken berekenen (Exclusief voor Kookstaf: alleen dieetwensen/allergieën, GEEN medicijnen)
    val totalEters = remember(patrols) {
        patrols.sumOf { if (it.sortedMembers.isNotEmpty()) it.sortedMembers.size else it.membersCount }
    }

    val totalScoutsWithDiets = remember(patrols) {
        patrols.sumOf { patrol -> patrol.sortedMembers.count { it.effectiveDietNotes.isNotBlank() } }
    }

    val mealBoxCounts = remember(patrols) {
        patrols.map { it.mealBox.trim().ifBlank { "Standaard Maaltijdbox" } }
            .groupingBy { it }
            .eachCount()
    }

    val availableSubcamps = remember(subcamps) {
        listOf("Alle") + subcamps.map { it.name.removePrefix("Subkamp ").trim() }
    }

    // Gefilterde patrouilles
    val filteredPatrols = remember(patrols, searchQuery, selectedSubcampFilter, showOnlyDiets) {
        val filtered = patrols.filter { patrol ->
            val matchesSubcamp = if (selectedSubcampFilter == "Alle") {
                true
            } else {
                patrol.subcamp.contains(selectedSubcampFilter, ignoreCase = true)
            }

            val hasDietNotes = patrol.sortedMembers.any { it.effectiveDietNotes.isNotBlank() }
            val matchesDietFilter = if (showOnlyDiets) hasDietNotes else true

            val query = searchQuery.trim().lowercase()
            val matchesSearch = if (query.isBlank()) {
                true
            } else {
                patrol.name.lowercase().contains(query) ||
                        patrol.number.contains(query) ||
                        patrol.subcamp.lowercase().contains(query) ||
                        patrol.mealBox.lowercase().contains(query) ||
                        patrol.scoutingGroup.lowercase().contains(query) ||
                        patrol.sortedMembers.any { m ->
                            m.fullName.lowercase().contains(query) || m.effectiveDietNotes.lowercase().contains(query)
                        }
            }

            matchesSubcamp && matchesDietFilter && matchesSearch
        }
        com.scoutingnvf.gertiept.model.sortPatrols(filtered)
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
            // Header
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Kookstaf Overzicht",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Eters, maaltijdboxen & dieetwensen/allergieën",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val textSummary = buildKitchenSummaryText(patrols)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Kookstaf Overzicht", textSummary)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Keukenoverzicht gekopieerd naar klembord!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Kopiëren", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Statistieken Banners
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatChip(
                            icon = Icons.Default.Group,
                            count = "$totalEters",
                            label = "Eters Totaal",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )

                        StatChip(
                            icon = Icons.Default.Restaurant,
                            count = "${patrols.size}",
                            label = "PaRoBa's",
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )

                        StatChip(
                            icon = Icons.Default.Restaurant,
                            count = "$totalScoutsWithDiets",
                            label = "Dieetwensen",
                            color = Color(0xFFE65100), // Oranje voor Dieet
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Menuboxen opsomming
                    if (mealBoxCounts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Menuboxen verdeling:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            mealBoxCounts.forEach { (boxName, count) ->
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text("$boxName: $count PaRoBa's", style = MaterialTheme.typography.labelSmall) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.height(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Zoekbalk & Filters
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Zoek op PaRoBa, subkamp, dieet, vegetarisch...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subkamp Filter Chips
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(availableSubcamps) { subName ->
                        FilterChip(
                            selected = selectedSubcampFilter == subName,
                            onClick = { selectedSubcampFilter = subName },
                            label = { Text(if (subName == "Alle") "Alle Subkampen" else subName) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                FilterChip(
                    selected = showOnlyDiets,
                    onClick = { showOnlyDiets = !showOnlyDiets },
                    label = { Text("🥗 Alleen Dieetwensen") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFFFE0B2),
                        selectedLabelColor = Color(0xFFE65100)
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lijst van PaRoBa's
            if (filteredPatrols.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Geen PaRoBa's gevonden voor dit filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPatrols, key = { it.id }) { patrol ->
                        KitchenPatrolCard(patrol = patrol)
                    }
                }
            }
        }
    }
}

@Composable
fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = count, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
            }
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KitchenPatrolCard(
    patrol: Patrol,
    modifier: Modifier = Modifier
) {
    val sortedMembers = remember(patrol.members) { patrol.sortedMembers }
    val etersCount = if (sortedMembers.isNotEmpty()) sortedMembers.size else patrol.membersCount
    val membersWithDiets = remember(sortedMembers) { sortedMembers.filter { it.effectiveDietNotes.isNotBlank() } }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Regel 1: PaRoBa ID, Naam & Subkamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(patrol.subcampColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (patrol.number.isNotBlank()) "#${patrol.number}" else patrol.name.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = patrol.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (patrol.scoutingGroup.isNotBlank()) {
                            Text(
                                text = "${patrol.scoutingGroup} • ${patrol.city}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (patrol.subcamp.isNotBlank()) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(patrol.subcamp) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = Color(patrol.subcampColorHex).copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }

            // Regel 2: Aantal eters & Menubox keuze
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SuggestionChip(
                    onClick = {},
                    icon = { Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    label = { Text("$etersCount eters", fontWeight = FontWeight.Bold) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.height(28.dp)
                )

                if (patrol.mealBox.isNotBlank()) {
                    SuggestionChip(
                        onClick = {},
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        label = { Text("Box: ${patrol.mealBox}", fontWeight = FontWeight.SemiBold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.height(28.dp)
                    )
                }
            }

            // Regel 3: Dieetwensen & Allergieën (EXCLUSIEF voor Keuken: GEEN Medicijnen)
            if (membersWithDiets.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0) // Warm Oranje voor Dieetwensen
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Dieetwensen & Allergieën (${membersWithDiets.size} scouts):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }

                        membersWithDiets.forEach { member ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier
                                        .size(14.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = "${member.fullName} (${member.role}):",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100)
                                    )
                                    Text(
                                        text = member.effectiveDietNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFBF360C)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Geen specifieke dieetwensen of allergieën gemeld.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }
    }
}

private fun buildKitchenSummaryText(patrols: List<Patrol>): String {
    val sb = StringBuilder()
    sb.appendLine("=== KOOKSTAF OVERZICHT - RSW NVF ===")
    sb.appendLine("Totaal eters: ${patrols.sumOf { if (it.sortedMembers.isNotEmpty()) it.sortedMembers.size else it.membersCount }}")
    sb.appendLine("Totaal PaRoBa's: ${patrols.size}")
    sb.appendLine()

    patrols.forEach { patrol ->
        val eters = if (patrol.sortedMembers.isNotEmpty()) patrol.sortedMembers.size else patrol.membersCount
        val title = if (patrol.number.isNotBlank()) "#${patrol.number} ${patrol.name}" else patrol.name
        sb.appendLine("----------------------------------------")
        sb.appendLine("PaRoBa: $title")
        sb.appendLine("Subkamp: ${patrol.subcamp.ifBlank { "Niet toegewezen" }}")
        sb.appendLine("Aantal eters: $eters")
        if (patrol.mealBox.isNotBlank()) {
            sb.appendLine("Maaltijdbox: ${patrol.mealBox}")
        }

        val diets = patrol.sortedMembers.filter { it.effectiveDietNotes.isNotBlank() }
        if (diets.isNotEmpty()) {
            sb.appendLine("DIEETWENSEN & ALLERGIEËN (${diets.size} scouts):")
            diets.forEach { m ->
                sb.appendLine("  - ${m.fullName} (${m.role}): ${m.effectiveDietNotes}")
            }
        } else {
            sb.appendLine("Dieetwensen: Geen gemeld")
        }
        sb.appendLine()
    }

    return sb.toString()
}

@Preview(showBackground = true)
@Composable
fun KitchenScreenPreview() {
    GertieTheme {
        KitchenScreen(patrols = SampleData.defaultPatrols)
    }
}
