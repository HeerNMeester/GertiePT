package com.scoutingnvf.gertiept.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.ParobaMember
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.Subcamp
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun PatrolsScreen(
    patrols: List<Patrol>,
    subcamps: List<Subcamp> = SampleData.defaultSubcamps,
    canViewScoutDetailsAndAllergies: Boolean = true,
    canViewMedicalNotes: Boolean = false,
    canManagePatrols: Boolean = false,
    activeEditionName: String = "RSW 2027",
    onAddPatrol: (Patrol) -> Unit,
    onUpdatePatrol: (Patrol) -> Unit,
    onRemovePatrol: (String) -> Unit,
    onImportCsv: (String) -> Int,
    onResetToDefaults: () -> Unit,
    getPatrolScore: (String) -> Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showPasteCsvDialog by remember { mutableStateOf(false) }
    var selectedParobaForDetails by remember { mutableStateOf<Patrol?>(null) }
    var parobaToEdit by remember { mutableStateOf<Patrol?>(null) }
    var patrolToDelete by remember { mutableStateOf<Patrol?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var importStatusText by remember { mutableStateOf("Bezig met inlezen van PaRoBa's...") }

    // Ondersteunt het selecteren van MEERDERE CSV-bestanden tegelijk
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isImporting = true
                importStatusText = "Bezig met inlezen van ${uris.size} bestand(en)..."
                try {
                    var totalCount = 0
                    var filesProcessed = 0
                    withContext(Dispatchers.IO) {
                        uris.forEach { uri ->
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                val content = BufferedReader(InputStreamReader(stream)).readText()
                                val count = onImportCsv(content)
                                totalCount += count
                                filesProcessed++
                            }
                        }
                    }
                    Toast.makeText(
                        context,
                        "Succesvol $totalCount PaRoBa('s) uit $filesProcessed bestand(en) geïmporteerd!",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Fout bij importeren: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                } finally {
                    isImporting = false
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (canManagePatrols) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "PaRoBa toevoegen")
                }
            }
        }
    ) { _ ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Samenvattingskaart met actieve kampnaam
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PaRoBa's — $activeEditionName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${patrols.size} PaRoBa's geregistreerd (${patrols.sumOf { it.membersCount }} deelnemende scouts)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (canManagePatrols) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { filePickerLauncher.launch("*/*") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.FileUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RSW CSV(s)")
                            }

                            OutlinedButton(
                                onClick = { showPasteCsvDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.Description,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Plak CSV")
                            }
                        }
                    }
                }
            }

            val sortedPatrols = remember(patrols) {
                com.scoutingnvf.gertiept.model.sortPatrols(patrols)
            }

            if (sortedPatrols.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (canManagePatrols)
                            "Nog geen PaRoBa's toegevoegd.\nUpload een of meerdere RSW inschrijfformulieren (.csv) of tik op + om een PaRoBa aan te maken!"
                        else
                            "Nog geen PaRoBa's toegevoegd.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sortedPatrols, key = { it.id }) { patrol ->
                        ParobaItemCard(
                            patrol = patrol,
                            currentScore = getPatrolScore(patrol.id),
                            canViewScoutDetailsAndAllergies = canViewScoutDetailsAndAllergies,
                            canViewMedicalNotes = canViewMedicalNotes,
                            canManagePatrols = canManagePatrols,
                            onClick = { selectedParobaForDetails = patrol },
                            onEdit = { parobaToEdit = patrol },
                            onDelete = { patrolToDelete = patrol }
                        )
                    }
                }
            }
        }
    }

    // Detailvenster
    if (selectedParobaForDetails != null) {
        ParobaDetailsDialog(
            patrol = selectedParobaForDetails!!,
            currentScore = getPatrolScore(selectedParobaForDetails!!.id),
            canViewScoutDetailsAndAllergies = canViewScoutDetailsAndAllergies,
            canViewMedicalNotes = canViewMedicalNotes,
            canManagePatrols = canManagePatrols,
            onEdit = {
                val p = selectedParobaForDetails!!
                selectedParobaForDetails = null
                parobaToEdit = p
            },
            onDismiss = { selectedParobaForDetails = null }
        )
    }

    // Bevestigingsvenster voor Verwijderen (Alleen voor beheerders)
    if (patrolToDelete != null && canManagePatrols) {
        AlertDialog(
            onDismissRequest = { patrolToDelete = null },
            title = { Text("PaRoBa Verwijderen") },
            text = {
                Text("Weet je zeker dat je PaRoBa '${patrolToDelete?.displayTitle}' wilt verwijderen? Alle ingevulde scores voor deze PaRoBa worden hiermee ook gewist.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        patrolToDelete?.let { p ->
                            onRemovePatrol(p.id)
                            Toast.makeText(context, "${p.displayTitle} verwijderd!", Toast.LENGTH_SHORT).show()
                        }
                        patrolToDelete = null
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Verwijderen")
                }
            },
            dismissButton = {
                TextButton(onClick = { patrolToDelete = null }) {
                    Text("Annuleren")
                }
            }
        )
    }

    // Bewerkvenster (Alleen voor beheerders)
    if (parobaToEdit != null && canManagePatrols) {
        EditParobaDialog(
            initialPatrol = parobaToEdit!!,
            subcamps = subcamps,
            onDismiss = { parobaToEdit = null },
            onConfirm = { updated ->
                onUpdatePatrol(updated)
                parobaToEdit = null
                Toast.makeText(context, "${updated.name} bijgewerkt!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Toevoegvenster (Alleen voor beheerders)
    if (showAddDialog && canManagePatrols) {
        AddParobaDialog(
            subcamps = subcamps,
            onDismiss = { showAddDialog = false },
            onConfirm = { newPatrol ->
                onAddPatrol(newPatrol)
                showAddDialog = false
            }
        )
    }

    if (showPasteCsvDialog && canManagePatrols) {
        PasteCsvDialog(
            title = "PaRoBa importeren via CSV",
            placeholder = "Plak de inhoud van het RSW Inschrijfformulier of een lijst van ploegen...",
            onDismiss = { showPasteCsvDialog = false },
            onConfirm = { csv ->
                showPasteCsvDialog = false
                scope.launch {
                    isImporting = true
                    importStatusText = "Verwerken van geplakte PaRoBa CSV-data..."
                    try {
                        var count = 0
                        withContext(Dispatchers.IO) {
                            count = onImportCsv(csv)
                        }
                        Toast.makeText(context, "$count PaRoBa('s) geladen!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Fout bij importeren: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        isImporting = false
                    }
                }
            }
        )
    }

    if (isImporting) {
        ImportProgressDialog(statusText = importStatusText)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParobaItemCard(
    patrol: Patrol,
    currentScore: Int,
    canViewScoutDetailsAndAllergies: Boolean = true,
    canViewMedicalNotes: Boolean = false,
    canManagePatrols: Boolean = false,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plMember = patrol.members.find { it.role.contains("Ploegleider", ignoreCase = true) || it.role.contains("PL", ignoreCase = true) }
    val notesCount = if (canViewScoutDetailsAndAllergies) {
        patrol.members.count {
            it.effectiveDietNotes.isNotBlank() || (canViewMedicalNotes && it.effectiveMedicalNotes.isNotBlank())
        }
    } else 0

    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nummer & Kleur Avatar
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(patrol.subcampColorHex)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (patrol.number.isNotBlank()) {
                        Text(
                            text = "#${patrol.number}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    } else {
                        Text(
                            text = patrol.name.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = patrol.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Scoutinggroep & Plaats
                if (patrol.scoutingGroup.isNotBlank() || patrol.city.isNotBlank()) {
                    val locationText = listOf(patrol.scoutingGroup, patrol.city)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    Text(
                        text = locationText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // FlowRow zorgt dat badges netjes naar een 2e regel wikkelen op smalle schermen
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Subkamp Badge
                    if (patrol.subcamp.isNotBlank()) {
                        SuggestionChip(
                            onClick = onClick,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(patrol.subcampColorHex))
                                )
                            },
                            label = { Text(patrol.subcamp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Color(patrol.subcampColorHex).copy(alpha = 0.15f),
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    SuggestionChip(
                        onClick = onClick,
                        label = { Text("${patrol.membersCount} scouts") },
                        modifier = Modifier.height(24.dp)
                    )

                    SuggestionChip(
                        onClick = onClick,
                        label = { Text("$currentScore ptn") },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.height(24.dp)
                    )

                    if (notesCount > 0) {
                        SuggestionChip(
                            onClick = onClick,
                            icon = {
                                Icon(
                                    Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(12.dp)
                                )
                            },
                            label = { Text("$notesCount dieet/med") },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Color(0xFFFFF3E0),
                                labelColor = Color(0xFFBF360C)
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    val lswWarnings = remember(patrol) { com.scoutingnvf.gertiept.model.checkLswCompliance(patrol) }
                    if (lswWarnings.isNotEmpty()) {
                        SuggestionChip(
                            onClick = onClick,
                            icon = {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(12.dp)
                                )
                            },
                            label = { Text("⚠️ LSW (${lswWarnings.size})", fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                                labelColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }

                if (plMember != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PL: ${plMember.fullName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Knoppen: Bewerken & Verwijderen (Alleen voor Beheerders)
            if (canManagePatrols) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "PaRoBa bewerken",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "PaRoBa verwijderen",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Gedetailleerd overzicht van een PaRoBa.
 */
@Composable
fun ParobaDetailsDialog(
    patrol: Patrol,
    currentScore: Int,
    canViewScoutDetailsAndAllergies: Boolean = true,
    canViewMedicalNotes: Boolean = false,
    canManagePatrols: Boolean = false,
    onEdit: () -> Unit,
    onDismiss: () -> Unit
) {
    val sortedMembers = remember(patrol.members) { patrol.sortedMembers }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (patrol.number.isNotBlank()) {
                            Text(
                                text = "#${patrol.number} ",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(patrol.subcampColorHex)
                            )
                        }
                        Text(
                            text = patrol.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (patrol.scoutingGroup.isNotBlank()) {
                        Text(
                            text = "${patrol.scoutingGroup} • ${patrol.city}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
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
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LSW Deelname Eisen Waarschuwingen (indien aanwezig)
                val lswWarnings = remember(patrol) { com.scoutingnvf.gertiept.model.checkLswCompliance(patrol) }
                if (lswWarnings.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("⚠️ LSW DEELNAME-EISEN WAARSCHUWING:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            lswWarnings.forEach { warning ->
                                Text("• $warning", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }
                // Algemene Info & Subkamp
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(patrol.subcampColorHex))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Subkamp: ${patrol.subcamp.ifBlank { "Niet toegewezen" }}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Score tot nu toe: $currentScore punten", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        }

                        if (patrol.mealBox.isNotBlank()) {
                            Text(
                                text = "Maaltijdbox: ${patrol.mealBox}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (patrol.motto.isNotBlank()) {
                            Text(
                                text = "Yell: \"${patrol.motto}\"",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Contactpersoon Leiding
                if (patrol.contactPerson != null && patrol.contactPerson.name.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Contactpersoon Leiding:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(patrol.contactPerson.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                            if (patrol.contactPerson.phone.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(patrol.contactPerson.phone, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (patrol.contactPerson.email.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(patrol.contactPerson.email, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                // Deelnemers
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Deelnemers (${if (sortedMembers.isNotEmpty()) sortedMembers.size else patrol.membersCount} scouts):",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (!canViewScoutDetailsAndAllergies) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "🔒 Scout-details en allergieën zijn uit privacyoverwegingen afgeschermd voor jouw rol.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else if (sortedMembers.isEmpty()) {
                        Text(
                            text = "Geen afzonderlijke deelnemerslijst beschikbaar. (${patrol.membersCount} geregistreerd)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        sortedMembers.forEachIndexed { index, member ->
                            ParobaMemberItem(
                                index = index + 1,
                                member = member,
                                canViewMedicalNotes = canViewMedicalNotes
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Sluiten")
            }
        },
        dismissButton = {
            if (canManagePatrols) {
                OutlinedButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bewerken")
                }
            }
        }
    )
}

@Composable
fun ParobaMemberItem(
    index: Int,
    member: ParobaMember,
    canViewMedicalNotes: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$index. ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = member.fullName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                SuggestionChip(
                    onClick = {},
                    label = { Text(member.role, style = MaterialTheme.typography.labelSmall) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = if (member.role.contains("PL", ignoreCase = true))
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    modifier = Modifier.height(24.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (member.gender.isNotBlank()) {
                    Text(member.gender, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text("•", color = MaterialTheme.colorScheme.outline)
                }
                if (member.birthDate.isNotBlank()) {
                    Text(member.birthDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
                if (member.memberNumber.isNotBlank()) {
                    Text("•", color = MaterialTheme.colorScheme.outline)
                    Text("Lidnr: ${member.memberNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
            }

            if (member.phone.isNotBlank()) {
                Text(
                    text = "Tel: ${member.phone}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (member.emergencyPhone.isNotBlank()) {
                Text(
                    text = "Noodnr: ${member.emergencyPhone}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Dieetwensen / Allergieën
            if (member.effectiveDietNotes.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Dieet: ${member.effectiveDietNotes}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFBF360C)
                        )
                    }
                }
            }

            // Medicijnen & Medische informatie (ALLEEN als canViewMedicalNotes true is!)
            if (canViewMedicalNotes && member.effectiveMedicalNotes.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Medisch: ${member.effectiveMedicalNotes}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialoog om nummer, subkamp, kleur en gegevens van een bestaande PaRoBa aan te passen.
 */
@Composable
fun EditParobaDialog(
    initialPatrol: Patrol,
    subcamps: List<Subcamp> = SampleData.defaultSubcamps,
    onDismiss: () -> Unit,
    onConfirm: (Patrol) -> Unit
) {
    var number by remember { mutableStateOf(initialPatrol.number) }
    var name by remember { mutableStateOf(initialPatrol.name) }
    var scoutingGroup by remember { mutableStateOf(initialPatrol.scoutingGroup) }
    var city by remember { mutableStateOf(initialPatrol.city) }
    var subcamp by remember { mutableStateOf(initialPatrol.subcamp) }
    var selectedColor by remember { mutableStateOf(initialPatrol.subcampColorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PaRoBa bewerken") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it },
                        label = { Text("Nummer") },
                        placeholder = { Text("01") },
                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.width(110.dp)
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Naam *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = subcamp,
                    onValueChange = { subcamp = it },
                    label = { Text("Subkamp") },
                    placeholder = { Text("bijv. Subkamp Oranje") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Subkamp snelle presets
                Text(
                    text = "Subkamp Preset:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(subcamps, key = { it.id }) { preset ->
                        FilterChip(
                            selected = selectedColor == preset.colorHex,
                            onClick = {
                                selectedColor = preset.colorHex
                                subcamp = preset.name
                            },
                            label = { Text(preset.name.removePrefix("Subkamp ").trim()) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.colorHex))
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = scoutingGroup,
                    onValueChange = { scoutingGroup = it },
                    label = { Text("Scoutinggroep") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Plaats") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            initialPatrol.copy(
                                number = number.trim(),
                                name = name.trim(),
                                scoutingGroup = scoutingGroup.trim(),
                                city = city.trim(),
                                subcamp = subcamp.trim(),
                                subcampColorHex = selectedColor,
                                colorHex = selectedColor
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Opslaan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}

@Composable
fun AddParobaDialog(
    subcamps: List<Subcamp> = SampleData.defaultSubcamps,
    onDismiss: () -> Unit,
    onConfirm: (Patrol) -> Unit
) {
    var number by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var scoutingGroup by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var subcamp by remember { mutableStateOf(subcamps.firstOrNull()?.name ?: "Subkamp Oranje") }
    var membersCountStr by remember { mutableStateOf("6") }
    var motto by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(subcamps.firstOrNull()?.colorHex ?: 0xFFE65100) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nieuwe PaRoBa toevoegen") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it },
                        label = { Text("Nr") },
                        placeholder = { Text("01") },
                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("PaRoBa naam *") },
                        placeholder = { Text("De Vallende Sterren") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = subcamp,
                    onValueChange = { subcamp = it },
                    label = { Text("Subkamp") },
                    placeholder = { Text("Subkamp Oranje") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Subkamp presets
                Text(
                    text = "Subkamp Preset:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(subcamps, key = { it.id }) { preset ->
                        FilterChip(
                            selected = selectedColor == preset.colorHex,
                            onClick = {
                                selectedColor = preset.colorHex
                                subcamp = preset.name
                            },
                            label = { Text(preset.name.removePrefix("Subkamp ").trim()) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.colorHex))
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = scoutingGroup,
                    onValueChange = { scoutingGroup = it },
                    label = { Text("Scoutinggroep") },
                    placeholder = { Text("bijv. Ascanengroep") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Plaats") },
                    placeholder = { Text("bijv. Lelystad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = membersCountStr,
                    onValueChange = { membersCountStr = it },
                    label = { Text("Aantal scouts") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = motto,
                    onValueChange = { motto = it },
                    label = { Text("Yell / Motto") },
                    placeholder = { Text("bijv. Stralend door de nacht!") },
                    leadingIcon = { Icon(Icons.Default.FormatQuote, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            Patrol(
                                number = number.trim(),
                                name = name.trim(),
                                scoutingGroup = scoutingGroup.trim(),
                                city = city.trim(),
                                subcamp = subcamp.trim(),
                                subcampColorHex = selectedColor,
                                colorHex = selectedColor,
                                membersCount = membersCountStr.toIntOrNull() ?: 6,
                                motto = motto.trim()
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Toevoegen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PatrolsScreenPreview() {
    GertieTheme {
        PatrolsScreen(
            patrols = SampleData.defaultPatrols,
            canManagePatrols = true,
            activeEditionName = "RSW 2027",
            onAddPatrol = {},
            onUpdatePatrol = {},
            onRemovePatrol = {},
            onImportCsv = { 0 },
            onResetToDefaults = {},
            getPatrolScore = { 44 }
        )
    }
}
