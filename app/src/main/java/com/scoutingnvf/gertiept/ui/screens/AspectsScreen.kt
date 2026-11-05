package com.scoutingnvf.gertiept.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Score
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.getOnderdeelColorHex
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun AspectsScreen(
    aspects: List<ScoringAspect>,
    activeEditionName: String = "RSW 2027",
    onAddAspect: (ScoringAspect) -> Unit,
    onRemoveAspect: (String) -> Unit,
    onImportCsv: (String) -> Int,
    onResetToDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showPasteCsvDialog by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var importStatusText by remember { mutableStateOf("Bezig met inlezen en verwerken van gegevens...") }

    // Bestandszoeker voor MEERDERE CSV-bestanden tegelijk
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
                        "Succesvol $totalCount onderdelen en bijbehorende data uit $filesProcessed bestand(en) geïmporteerd!",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Fout bij lezen bestand: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    isImporting = false
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Onderdeel toevoegen")
            }
        }
    ) { _ ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Samenvatting met actieve kampnaam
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
                        text = "Beoordelingsonderdelen — $activeEditionName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${aspects.size} onderdelen geconfigureerd (${aspects.sumOf { it.maxPoints }} max punten totaal)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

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
                            Text("Bestand(en)")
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

            // Lijst met onderdelen
            if (aspects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nog geen onderdelen ingesteld.\nUpload een of meerdere CSV-bestanden of tik op + om een onderdeel toe te voegen!",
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
                    items(aspects, key = { it.id }) { aspect ->
                        AspectItemCard(
                            aspect = aspect,
                            onDelete = { onRemoveAspect(aspect.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddAspectDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newAspect ->
                onAddAspect(newAspect)
                showAddDialog = false
            }
        )
    }

    if (showPasteCsvDialog) {
        PasteCsvDialog(
            title = "Onderdelen (en optioneel scores) importeren via CSV",
            placeholder = "Datum;Jurymoment;Onderdeel;Onderwerp;Max aantal Punten;Uitleg;#01;#02...\n2027-04-09;Vrijdagavond;Op/Afbouw;Materiaalzorg;8.0;Word er goed met de materialen omgegaan?\n2027-04-10;Zaterdagochtend;Logboek;Omslag;16.0;Is de omslag creatief?",
            onDismiss = { showPasteCsvDialog = false },
            onConfirm = { csv ->
                showPasteCsvDialog = false
                scope.launch {
                    isImporting = true
                    importStatusText = "Verwerken van CSV onderdelen en scores..."
                    try {
                        var count = 0
                        withContext(Dispatchers.IO) {
                            count = onImportCsv(csv)
                        }
                        Toast.makeText(context, "$count onderdelen en bijbehorende data verwerkt!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Fout bij verwerken: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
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

@Composable
fun AspectItemCard(
    aspect: ScoringAspect,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onderdeelColor = androidx.compose.ui.graphics.Color(getOnderdeelColorHex(aspect.category))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Puntenbadge
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(onderdeelColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${aspect.maxPoints}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = onderdeelColor
                    )
                    Text(
                        text = "ptn",
                        style = MaterialTheme.typography.labelSmall,
                        color = onderdeelColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = aspect.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (aspect.category.isNotBlank()) {
                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(
                                    aspect.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = androidx.compose.ui.graphics.Color.White
                                )
                            },
                            colors = androidx.compose.material3.SuggestionChipDefaults.suggestionChipColors(
                                containerColor = onderdeelColor
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    if (aspect.juryMoment.isNotBlank()) {
                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(
                                    aspect.juryMoment,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }

                if (aspect.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = aspect.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Onderdeel verwijderen",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun AddAspectDialog(
    onDismiss: () -> Unit,
    onConfirm: (ScoringAspect) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var maxPointsStr by remember { mutableStateOf("8") }
    var category by remember { mutableStateOf("Op/Afbouw") }
    var juryMoment by remember { mutableStateOf("Vrijdagavond") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Onderdeel toevoegen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Onderwerp / Naam *") },
                    placeholder = { Text("bijv. Materiaalzorg") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = juryMoment,
                    onValueChange = { juryMoment = it },
                    label = { Text("Jurymoment") },
                    placeholder = { Text("bijv. Vrijdagavond, Zaterdagochtend") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Onderdeel (Kampement, Hike, Maaltijd, Op/Afbouw, Thema, Spellen, Logboek, Uniform, Tijd, Rust)") },
                    placeholder = { Text("bijv. Op/Afbouw") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = maxPointsStr,
                    onValueChange = { maxPointsStr = it },
                    label = { Text("Max punten *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Score, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Uitleg / Omschrijving") },
                    placeholder = { Text("Waar de jury op let...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxPoints = maxPointsStr.toIntOrNull() ?: 8
                    if (name.isNotBlank()) {
                        onConfirm(
                            ScoringAspect(
                                name = name.trim(),
                                maxPoints = maxPoints,
                                category = category.trim().ifBlank { "Algemeen" },
                                juryMoment = juryMoment.trim(),
                                description = description.trim()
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

@Composable
fun PasteCsvDialog(
    title: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text(
                    text = "Plak regels gescheiden door komma's of puntkomma's:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text(placeholder) },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(rawText) },
                enabled = rawText.isNotBlank()
            ) {
                Text("Importeren")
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
fun ImportProgressDialog(
    statusText: String = "Bezig met inlezen en verwerken van gegevens..."
) {
    AlertDialog(
        onDismissRequest = {},
        confirmButton = {},
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 3.dp
                )
                Text(
                    text = "Gegevens inlezen...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun AspectsScreenPreview() {
    GertieTheme {
        AspectsScreen(
            aspects = SampleData.defaultAspects,
            activeEditionName = "RSW 2027",
            onAddAspect = {},
            onRemoveAspect = {},
            onImportCsv = { 0 },
            onResetToDefaults = {}
        )
    }
}
