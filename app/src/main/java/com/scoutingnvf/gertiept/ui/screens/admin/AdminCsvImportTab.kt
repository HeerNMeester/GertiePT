package com.scoutingnvf.gertiept.ui.screens.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Score
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.model.CategoryWeight
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.ScoringAspect
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CsvImportType {
    PROGRAM,
    PATROLS,
    ASPECTS,
    CATEGORY_WEIGHTS
}

@Composable
fun AdminCsvImportTab(
    programs: List<Program>,
    patrols: List<Patrol>,
    aspects: List<ScoringAspect>,
    categoryWeights: List<CategoryWeight>,
    onImportProgramCsv: (String) -> Int,
    onImportPatrolsCsv: (String) -> Int,
    onImportAspectsCsv: (String) -> Int,
    onImportCategoryWeightsCsv: (String) -> Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activePasteType by remember { mutableStateOf<CsvImportType?>(null) }
    var activeFileType by remember { mutableStateOf<CsvImportType?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        val type = activeFileType ?: return@rememberLauncherForActivityResult
        if (uris.isNotEmpty()) {
            scope.launch {
                try {
                    var totalCount = 0
                    withContext(Dispatchers.IO) {
                        uris.forEach { uri ->
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                val content = BufferedReader(InputStreamReader(stream)).readText()
                                val count = when (type) {
                                    CsvImportType.PROGRAM -> onImportProgramCsv(content)
                                    CsvImportType.PATROLS -> onImportPatrolsCsv(content)
                                    CsvImportType.ASPECTS -> onImportAspectsCsv(content)
                                    CsvImportType.CATEGORY_WEIGHTS -> onImportCategoryWeightsCsv(content)
                                }
                                totalCount += count
                            }
                        }
                    }
                    val typeName = when (type) {
                        CsvImportType.PROGRAM -> "programma-items"
                        CsvImportType.PATROLS -> "PaRoBa's/leden"
                        CsvImportType.ASPECTS -> "beoordelingsonderdelen"
                        CsvImportType.CATEGORY_WEIGHTS -> "categorieën/sleutels"
                    }
                    Toast.makeText(context, "Succesvol $totalCount $typeName geïmporteerd!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Fout bij inlezen CSV: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Centraliseer alle CSV-Imports",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Beheer en vul het kamp via CSV-bestanden of gekopieerde Excel-gegevens.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            CsvImportCard(
                title = "1. Programma & Draaiboek CSV",
                subtitle = "${programs.size} programma-onderdelen geladen in het draaiboek.",
                icon = Icons.Default.CalendarMonth,
                onImportFile = {
                    activeFileType = CsvImportType.PROGRAM
                    filePickerLauncher.launch("*/*")
                },
                onPasteCsv = { activePasteType = CsvImportType.PROGRAM }
            )
        }

        item {
            CsvImportCard(
                title = "2. PaRoBa's & Deelnemers CSV",
                subtitle = "${patrols.size} PaRoBa's en bijbehorende scouts/leiding geladen.",
                icon = Icons.Default.Groups,
                onImportFile = {
                    activeFileType = CsvImportType.PATROLS
                    filePickerLauncher.launch("*/*")
                },
                onPasteCsv = { activePasteType = CsvImportType.PATROLS }
            )
        }

        item {
            CsvImportCard(
                title = "3. Jurymomenten & Beoordelingsonderdelen CSV",
                subtitle = "${aspects.size} jurymomenten en onderwerpen geladen.",
                icon = Icons.Default.Score,
                onImportFile = {
                    activeFileType = CsvImportType.ASPECTS
                    filePickerLauncher.launch("*/*")
                },
                onPasteCsv = { activePasteType = CsvImportType.ASPECTS }
            )
        }

        item {
            CsvImportCard(
                title = "4. Categorieën & Sleutel-percentages CSV",
                subtitle = "${categoryWeights.size} categorie-wegingen ingesteld.",
                icon = Icons.Default.Category,
                onImportFile = {
                    activeFileType = CsvImportType.CATEGORY_WEIGHTS
                    filePickerLauncher.launch("*/*")
                },
                onPasteCsv = { activePasteType = CsvImportType.CATEGORY_WEIGHTS }
            )
        }
    }

    if (activePasteType != null) {
        val (title, placeholder, onConfirm) = when (activePasteType!!) {
            CsvImportType.PROGRAM -> Triple(
                "Programma Importeren via CSV",
                "Format: Datum;Starttijd;Eindtijd;Titel;Omschrijving;Locatie;Teams...",
                { csv: String ->
                    val count = onImportProgramCsv(csv)
                    Toast.makeText(context, "$count programma-items geïmporteerd!", Toast.LENGTH_SHORT).show()
                }
            )
            CsvImportType.PATROLS -> Triple(
                "PaRoBa's & Scouts Importeren via CSV",
                "Format: SOL Inschrijfformulier of Subkamp;Ploegnr;Ploegnaam...",
                { csv: String ->
                    val count = onImportPatrolsCsv(csv)
                    Toast.makeText(context, "$count PaRoBa's geïmporteerd!", Toast.LENGTH_SHORT).show()
                }
            )
            CsvImportType.ASPECTS -> Triple(
                "Jurymomenten & Onderdelen Importeren via CSV",
                "Format: Jurymoment;Categorie;Onderdeel;MaxPunten;Toelichting",
                { csv: String ->
                    val count = onImportAspectsCsv(csv)
                    Toast.makeText(context, "$count beoordelingsonderdelen geïmporteerd!", Toast.LENGTH_SHORT).show()
                }
            )
            CsvImportType.CATEGORY_WEIGHTS -> Triple(
                "Categorieën & Sleutel Importeren via CSV",
                "Format: Naam Categorie;Standaard Sleutel Percentage\nBijv:\nKampement;16.5\nHike;16.0",
                { csv: String ->
                    val count = onImportCategoryWeightsCsv(csv)
                    Toast.makeText(context, "$count categorie-wegingen geïmporteerd!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        PasteCsvDialog(
            title = title,
            placeholder = placeholder,
            onDismiss = { activePasteType = null },
            onConfirm = { csv ->
                activePasteType = null
                onConfirm(csv)
            }
        )
    }
}

@Composable
private fun CsvImportCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onImportFile: () -> Unit,
    onPasteCsv: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onImportFile,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bestand CSV")
                }
                OutlinedButton(
                    onClick = onPasteCsv,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Plak CSV")
                }
            }
        }
    }
}
