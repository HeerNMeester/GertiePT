package com.scoutingnvf.gertiept.ui.screens

import android.widget.Toast
import kotlin.math.roundToInt
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.ScoreEntry
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.getOnderdeelColorHex
import com.scoutingnvf.gertiept.ui.theme.GertieTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoringScreen(
    currentJury: JuryMember?,
    patrols: List<Patrol>,
    aspects: List<ScoringAspect>,
    getScore: (patrolId: String, aspectId: String) -> ScoreEntry?,
    onSubmitScore: (patrolId: String, aspectId: String, points: Int, notes: String) -> Unit,
    onSubmitMomentScores: (patrolId: String, juryMoment: String, momentScoresMap: Map<String, Pair<Int, String>>) -> Unit = { _, _, _ -> },
    onShowMessage: ((message: String, actionLabel: String?, onAction: (() -> Unit)?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedJuryMoment by remember { mutableStateOf<String?>(null) }

    if (patrols.isEmpty() || aspects.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (patrols.isEmpty())
                    "Nog geen patrouilles beschikbaar. Voeg eerst patrouilles toe."
                else
                    "Nog geen onderdelen ingesteld. Voeg eerst onderdelen toe.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        return
    }

    // FASE 2: ALS ER EEN JURYMOMENT IS GESELECTEERD: TOON ALLEEN DE ONDERDELEN VAN DIT JURYMOMENT
    if (selectedJuryMoment != null) {
        BackHandler {
            selectedJuryMoment = null
        }

        JuryMomentScoringDetailView(
            juryMoment = selectedJuryMoment!!,
            currentJury = currentJury,
            patrols = patrols,
            aspects = aspects,
            getScore = getScore,
            onSubmitScore = onSubmitScore,
            onSubmitMomentScores = onSubmitMomentScores,
            onShowMessage = onShowMessage,
            onBack = { selectedJuryMoment = null },
            modifier = modifier
        )
        return
    }

    // FASE 1: OVERZICHT MET KAARTEN PER JURYMOMENT (STRIKT ALFABETISCH/NUMERIEK GESORTEERD)
    val sortedJuryMoments = remember(aspects) {
        val list = aspects.map { it.juryMoment.trim().ifBlank { "Algemeen" } }.distinct()
        com.scoutingnvf.gertiept.model.sortJuryMoments(list)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Beoordelen als: ${currentJury?.name ?: "Jurylid"}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Selecteer een Jurymoment om te scoren:",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(sortedJuryMoments, key = { _, moment -> moment }) { index, moment ->
                val momentAspects = aspects.filter { (it.juryMoment.trim().ifBlank { "Algemeen" }) == moment }
                val totalOpen = momentAspects.sumOf { aspect -> patrols.count { patrol -> getScore(patrol.id, aspect.id) == null } }
                val totalRequired = momentAspects.size * patrols.size
                val isComplete = totalOpen == 0 && totalRequired > 0

                val categories = momentAspects.map { it.category }.distinct()

                val rainbowColor = remember(index, sortedJuryMoments.size) {
                    val total = sortedJuryMoments.size
                    if (total <= 1) {
                        Color.hsv(0f, 0.85f, 0.85f)
                    } else {
                        val fraction = index.toFloat() / (total - 1).toFloat()
                        val hue = fraction * 285f
                        Color.hsv(hue, 0.85f, 0.85f)
                    }
                }

                ElevatedCard(
                    onClick = { selectedJuryMoment = moment },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (isComplete) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(50.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (isComplete) MaterialTheme.colorScheme.primary else rainbowColor)
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isComplete) Icons.Default.CheckCircle else Icons.Default.Event,
                                    contentDescription = null,
                                    tint = if (isComplete) MaterialTheme.colorScheme.primary else rainbowColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = moment,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isComplete) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${momentAspects.size} onderdelen • ${categories.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val doneCount = (totalRequired - totalOpen).coerceAtLeast(0)
                            val progress = if (totalRequired > 0) doneCount.toFloat() / totalRequired.toFloat() else 0f
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(horizontalAlignment = Alignment.End) {
                            if (isComplete) {
                                SuggestionChip(
                                    onClick = { selectedJuryMoment = moment },
                                    label = { Text("🟢 Compleet", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier.height(28.dp)
                                )
                            } else {
                                SuggestionChip(
                                    onClick = { selectedJuryMoment = moment },
                                    label = { Text("$totalOpen openst.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
                                    modifier = Modifier.height(28.dp)
                                )
                            }
                            Text(
                                text = "${totalRequired - totalOpen}/$totalRequired ingevuld",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuryMomentScoringDetailView(
    juryMoment: String,
    currentJury: JuryMember?,
    patrols: List<Patrol>,
    aspects: List<ScoringAspect>,
    getScore: (patrolId: String, aspectId: String) -> ScoreEntry?,
    onSubmitScore: (patrolId: String, aspectId: String, points: Int, notes: String) -> Unit,
    onSubmitMomentScores: (patrolId: String, juryMoment: String, momentScoresMap: Map<String, Pair<Int, String>>) -> Unit,
    onShowMessage: ((message: String, actionLabel: String?, onAction: (() -> Unit)?) -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val momentAspects = remember(aspects, juryMoment) {
        aspects.filter { (it.juryMoment.trim().ifBlank { "Algemeen" }) == juryMoment }
    }

    // Verdeel PaRoBa's in onvolledig en compleet voor dit specifieke jurymoment
    val uncompletedPatrols = remember(patrols, momentAspects) {
        val filtered = patrols.filter { patrol ->
            val totalAspects = momentAspects.size
            val scoredCount = momentAspects.count { aspect -> getScore(patrol.id, aspect.id) != null }
            val openCount = (totalAspects - scoredCount).coerceAtLeast(0)
            openCount > 0 || totalAspects == 0
        }
        com.scoutingnvf.gertiept.model.sortPatrols(filtered)
    }

    val completedPatrols = remember(patrols, momentAspects) {
        val filtered = patrols.filter { patrol ->
            val totalAspects = momentAspects.size
            val scoredCount = momentAspects.count { aspect -> getScore(patrol.id, aspect.id) != null }
            val openCount = (totalAspects - scoredCount).coerceAtLeast(0)
            openCount == 0 && totalAspects > 0
        }
        com.scoutingnvf.gertiept.model.sortPatrols(filtered)
    }

    val allPatrolsGrouped = remember(uncompletedPatrols, completedPatrols) {
        uncompletedPatrols + completedPatrols
    }

    var selectedPatrolId by remember(allPatrolsGrouped) {
        mutableStateOf(allPatrolsGrouped.firstOrNull()?.id ?: patrols.first().id)
    }
    val selectedPatrol = patrols.find { it.id == selectedPatrolId } ?: patrols.first()

    val selectedTotalAspects = momentAspects.size
    val selectedScoredCount = remember(selectedPatrol, momentAspects) {
        momentAspects.count { aspect -> getScore(selectedPatrol.id, aspect.id) != null }
    }
    val selectedOpenCount = (selectedTotalAspects - selectedScoredCount).coerceAtLeast(0)
    val isSelectedPatrolComplete = selectedOpenCount == 0 && selectedTotalAspects > 0

    val sortedAspectsInMoment = remember(momentAspects, selectedPatrol.id) {
        momentAspects.sortedBy { aspect -> getScore(selectedPatrol.id, aspect.id) != null }
    }

    var patrolDropdownExpanded by remember { mutableStateOf(false) }

    val draftPointsMap = remember(selectedPatrol.id, juryMoment) { mutableStateMapOf<String, Int>() }
    val draftNotesMap = remember(selectedPatrol.id, juryMoment) { mutableStateMapOf<String, String>() }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Regel 1: Terugknop + Voortgang
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kies ander moment", style = MaterialTheme.typography.labelMedium)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "Jurymoment: $juryMoment",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Regel 2: PaRoBa Selectie Dropdown met Vorige/Volgende snelknoppen
                val currentPatrolIndex = patrols.indexOfFirst { it.id == selectedPatrol.id }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            if (currentPatrolIndex > 0) {
                                selectedPatrolId = patrols[currentPatrolIndex - 1].id
                            }
                        },
                        enabled = currentPatrolIndex > 0,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Vorige PaRoBa")
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        ExposedDropdownMenuBox(
                            expanded = patrolDropdownExpanded,
                            onExpandedChange = { patrolDropdownExpanded = !patrolDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val selectedTitle = selectedPatrol.displayTitle
                            val displayText = if (isSelectedPatrolComplete)
                                "$selectedTitle (✓)"
                            else
                                "$selectedTitle ($selectedOpenCount open)"

                            OutlinedTextField(
                                value = displayText,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                maxLines = 1,
                                label = { Text("PaRoBa (${patrols.size})", maxLines = 1) },
                                leadingIcon = {
                                    if (isSelectedPatrolComplete) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(selectedPatrol.subcampColorHex))
                                        )
                                    }
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = patrolDropdownExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (isSelectedPatrolComplete) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = if (isSelectedPatrolComplete) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    focusedBorderColor = if (isSelectedPatrolComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = if (isSelectedPatrolComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = patrolDropdownExpanded,
                                onDismissRequest = { patrolDropdownExpanded = false }
                            ) {
                                if (uncompletedPatrols.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "⏳ Openstaand (${uncompletedPatrols.size})",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                        },
                                        onClick = {},
                                        enabled = false
                                    )

                                    uncompletedPatrols.forEach { patrol ->
                                        val open = momentAspects.count { getScore(patrol.id, it.id) == null }
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(10.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(patrol.subcampColorHex))
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = patrol.displayTitle,
                                                            fontWeight = if (patrol.id == selectedPatrolId) FontWeight.Bold else FontWeight.Normal,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    Text(
                                                        text = "$open open",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.error,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1
                                                    )
                                                }
                                            },
                                            onClick = {
                                                selectedPatrolId = patrol.id
                                                patrolDropdownExpanded = false
                                            }
                                        )
                                    }
                                }

                                if (uncompletedPatrols.isNotEmpty() && completedPatrols.isNotEmpty()) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                }

                                if (completedPatrols.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "✓ Compleet (${completedPatrols.size})",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                        },
                                        onClick = {},
                                        enabled = false
                                    )

                                    completedPatrols.forEach { patrol ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = patrol.displayTitle,
                                                            fontWeight = if (patrol.id == selectedPatrolId) FontWeight.Bold else FontWeight.Normal,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    Text(
                                                        text = "✓",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                            },
                                            onClick = {
                                                selectedPatrolId = patrol.id
                                                patrolDropdownExpanded = false
                                            },
                                            modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                        )
                                    }
                                }
                            }
                        }
                    }

                    FilledTonalIconButton(
                        onClick = {
                            if (currentPatrolIndex >= 0 && currentPatrolIndex < patrols.size - 1) {
                                selectedPatrolId = patrols[currentPatrolIndex + 1].id
                            }
                        },
                        enabled = currentPatrolIndex >= 0 && currentPatrolIndex < patrols.size - 1,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Volgende PaRoBa")
                    }
                }
            }
        }

        // Onderwerpenlijst voor dit specifieke Jurymoment
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sortedAspectsInMoment, key = { it.id }) { aspect ->
                val existingScore = getScore(selectedPatrol.id, aspect.id)
                val draftPoints = draftPointsMap[aspect.id] ?: (existingScore?.points ?: (aspect.maxPoints / 2))
                val draftNotes = draftNotesMap[aspect.id] ?: (existingScore?.notes ?: "")

                AspectScoreCard(
                    aspect = aspect,
                    existingScore = existingScore,
                    draftPoints = draftPoints,
                    draftNotes = draftNotes,
                    showJuryMomentTag = false,
                    onPointsChange = { newPts -> draftPointsMap[aspect.id] = newPts },
                    onNotesChange = { newNotes -> draftNotesMap[aspect.id] = newNotes }
                )
            }
        }

        // Opslaan onderaan voor alle onderdelen in dit jurymoment
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedPatrol.displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$juryMoment • ${momentAspects.size} onderwerpen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        val momentMap = mutableMapOf<String, Pair<Int, String>>()
                        momentAspects.forEach { aspect ->
                            val pts = draftPointsMap[aspect.id] ?: (getScore(selectedPatrol.id, aspect.id)?.points ?: (aspect.maxPoints / 2))
                            val nts = draftNotesMap[aspect.id] ?: (getScore(selectedPatrol.id, aspect.id)?.notes ?: "")
                            momentMap[aspect.id] = Pair(pts, nts)
                        }
                        onSubmitMomentScores(selectedPatrol.id, juryMoment, momentMap)

                        val nextOpenPatrol = uncompletedPatrols.firstOrNull { it.id != selectedPatrol.id }
                        val msg = "Scores opgeslagen voor ${selectedPatrol.displayTitle} ($juryMoment)!"

                        if (onShowMessage != null) {
                            if (nextOpenPatrol != null) {
                                onShowMessage(msg, "Volgende open →") {
                                    selectedPatrolId = nextOpenPatrol.id
                                }
                            } else {
                                onShowMessage(msg, null, null)
                            }
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Alles Opslaan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AspectScoreCard(
    aspect: ScoringAspect,
    existingScore: ScoreEntry?,
    draftPoints: Int,
    draftNotes: String,
    showJuryMomentTag: Boolean = false,
    onPointsChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNotesField by remember(draftNotes) { mutableStateOf(draftNotes.isNotBlank()) }
    val isScored = existingScore != null

    val onderdeelColor = Color(getOnderdeelColorHex(aspect.category))
    val cardBgColor = if (isScored) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = cardBgColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(onderdeelColor)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(onderdeelColor)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = aspect.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    if (showJuryMomentTag && aspect.juryMoment.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = aspect.juryMoment,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = aspect.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )

                    IconButton(
                        onClick = { showNotesField = !showNotesField },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Notitie toevoegen",
                            tint = if (draftNotes.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (aspect.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = aspect.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (draftPoints > 0) onPointsChange(draftPoints - 1) },
                        enabled = draftPoints > 0,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isScored) Color(0xFFC8E6C9) else MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Verlagen", modifier = Modifier.size(16.dp))
                    }

                    Slider(
                        value = draftPoints.toFloat(),
                        onValueChange = { onPointsChange(it.toInt()) },
                        valueRange = 0f..aspect.maxPoints.toFloat().coerceAtLeast(1f),
                        steps = if (aspect.maxPoints > 1) aspect.maxPoints - 1 else 0,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = { if (draftPoints < aspect.maxPoints) onPointsChange(draftPoints + 1) },
                        enabled = draftPoints < aspect.maxPoints,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isScored) Color(0xFFC8E6C9) else MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Verhogen", modifier = Modifier.size(16.dp))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "$draftPoints/${aspect.maxPoints}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = onderdeelColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val p25 = (aspect.maxPoints * 0.25f).roundToInt()
                    val p50 = (aspect.maxPoints * 0.50f).roundToInt()
                    val p75 = (aspect.maxPoints * 0.75f).roundToInt()

                    FilterChip(
                        selected = draftPoints == 0,
                        onClick = { onPointsChange(0) },
                        label = { Text("0 pt", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(26.dp)
                    )
                    if (p25 > 0 && p25 < p50) {
                        FilterChip(
                            selected = draftPoints == p25,
                            onClick = { onPointsChange(p25) },
                            label = { Text("25% ($p25 pt)", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(26.dp)
                        )
                    }
                    if (p50 > 0 && p50 < aspect.maxPoints) {
                        FilterChip(
                            selected = draftPoints == p50,
                            onClick = { onPointsChange(p50) },
                            label = { Text("50% ($p50 pt)", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(26.dp)
                        )
                    }
                    if (p75 > p50 && p75 < aspect.maxPoints) {
                        FilterChip(
                            selected = draftPoints == p75,
                            onClick = { onPointsChange(p75) },
                            label = { Text("75% ($p75 pt)", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(26.dp)
                        )
                    }
                    FilterChip(
                        selected = draftPoints == aspect.maxPoints,
                        onClick = { onPointsChange(aspect.maxPoints) },
                        label = { Text("Max (${aspect.maxPoints} pt)", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(26.dp)
                    )
                }

                if (showNotesField) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = draftNotes,
                        onValueChange = onNotesChange,
                        label = { Text("Opmerking / Feedback") },
                        placeholder = { Text("bijv. Goede samenwerking...") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (existingScore != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Beoordeeld door ${existingScore.judgeName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScoringScreenPreview() {
    GertieTheme {
        ScoringScreen(
            currentJury = SampleData.defaultJuryMembers.first(),
            patrols = SampleData.defaultPatrols,
            aspects = SampleData.defaultAspects,
            getScore = { _, _ -> null },
            onSubmitScore = { _, _, _, _ -> }
        )
    }
}
