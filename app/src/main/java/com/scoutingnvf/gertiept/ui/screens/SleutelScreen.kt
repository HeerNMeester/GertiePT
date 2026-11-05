package com.scoutingnvf.gertiept.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.CalculatedSummary
import com.scoutingnvf.gertiept.model.CategoryWeight
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.getOnderdeelColorHex
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import java.util.Locale
import kotlin.math.roundToInt

// Standaard maximale punten zonder sleutel uit de officiële template
val defaultRawMaxMap = mapOf(
    "Kampement" to 237,
    "Hike" to 510,
    "Maaltijd" to 104,
    "Op/Afbouw" to 76,
    "Thema" to 68,
    "Spellen" to 387,
    "Logboek" to 84,
    "Uniform" to 18,
    "Tijd" to 64,
    "Rust" to 28
)

@Composable
fun SleutelScreen(
    aspects: List<ScoringAspect>,
    categoryWeights: List<CategoryWeight>,
    registeredUsers: List<JuryMember> = emptyList(),
    calculatedSummary: CalculatedSummary = CalculatedSummary(),
    isCalculating: Boolean = false,
    onSaveCategoryWeights: (List<CategoryWeight>) -> Unit,
    onResetCategoryWeights: () -> Unit = {},
    onRecalculateScores: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showOtPinDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var isEditingEnabled by remember { mutableStateOf(false) }

    val allCategories = remember(aspects, categoryWeights) {
        val aspectCategories = aspects.map { it.category }.filter { it.isNotBlank() }.distinct()
        val weightCategories = categoryWeights.map { it.categoryName }
        (aspectCategories + weightCategories).distinct()
    }

    val draftWeights = remember(categoryWeights, allCategories) {
        mutableStateMapOf<String, Float>().apply {
            allCategories.forEach { category ->
                val existing = categoryWeights.find { it.categoryName.equals(category, ignoreCase = true) }
                this[category] = existing?.percentage ?: 10f
            }
        }
    }

    val totalPercentage = draftWeights.values.sum()
    val isTotalValid = totalPercentage.roundToInt() == 100

    // Bereken het totale aantal punten zonder sleutel
    val totalRawPoints = allCategories.sumOf { cat ->
        val aspectMax = aspects.filter { it.category.equals(cat, ignoreCase = true) }.sumOf { it.maxPoints }
        if (aspectMax > 0) aspectMax else (defaultRawMaxMap[cat] ?: 100)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Kopkaart met uitleg (percentage en gelijk verdelen knopje verwijderd op verzoek)
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VpnKey,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sleutel & Weging Template",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Per onderdeel wordt berekend hoeveel de ruwe punten (zonder sleutel) worden omgeschaald via de Sleutel-factor naar de gewenste %Max van de 1337 totaalpunten.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Laatste herberekening:\n${calculatedSummary.formattedTimestamp}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onRecalculateScores,
                            enabled = !isCalculating,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            if (isCalculating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Herberekenen", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        IconButton(
                            onClick = {
                                isEditingEnabled = !isEditingEnabled
                                val msg = if (isEditingEnabled) "Sleutel bewerken vrijgegeven" else "Sleutel bewerken vergrendeld"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isEditingEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            Icon(
                                imageVector = if (isEditingEnabled) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = if (isEditingEnabled) "Bewerken vergrendelen" else "Bewerken vrijgeven",
                                tint = if (isEditingEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { showResetConfirmDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Standaard herstellen",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Tabel Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Onderdeel",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.3f)
                )
                Text(
                    text = "Max Zonder",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = "Sleutel",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(0.8f)
                )
                Text(
                    text = "Max Incl",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = "%Max",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.8f)
                )
            }
        }

        // Tabel Rijen
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(allCategories, key = { it }) { category ->
                val currentPct = draftWeights[category] ?: 0f
                val onderdeelColor = Color(getOnderdeelColorHex(category))

                val aspectMax = aspects.filter { it.category.equals(category, ignoreCase = true) }.sumOf { it.maxPoints }
                val rawMax = if (aspectMax > 0) aspectMax else (defaultRawMaxMap[category] ?: 100)

                val maxInclSleutel = (currentPct / 100.0) * 1337.0
                val sleutelFactor = if (rawMax > 0) maxInclSleutel / rawMax else 0.0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1.3f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(onderdeelColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic
                                )
                            }

                            Text(
                                text = "$rawMax",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(0.8f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .padding(vertical = 2.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2f", sleutelFactor),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }

                            Text(
                                text = String.format(Locale.US, "%.1f", maxInclSleutel),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )

                            Text(
                                text = String.format(Locale.US, "%.1f%%", currentPct),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = onderdeelColor,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.8f)
                            )
                        }

                        Slider(
                            value = currentPct,
                            onValueChange = { draftWeights[category] = it },
                            valueRange = 0f..50f,
                            steps = 99,
                            enabled = isEditingEnabled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                        )
                    }
                }
            }

            // Totaalrij onderaan de tabel
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Totaal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "$totalRawPoints",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = "Totaal",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.weight(0.8f)
                        )
                        Text(
                            text = "1337",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2E7D32),
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = String.format(Locale.US, "%.0f%%", totalPercentage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isTotalValid) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
            }
        }

        // Bottom Opslaanknop (opent OT PIN bevestiging)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Totaal: ${String.format(Locale.US, "%.1f%%", totalPercentage)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isTotalValid) Color(0xFF1B5E20) else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Vaste eindscore: 1337 punten",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { showOtPinDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTotalValid) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sleutel Opslaan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Dialoogvenster ter bevestiging met OT PIN
    if (showOtPinDialog) {
        OtPinConfirmDialog(
            registeredUsers = registeredUsers,
            onDismiss = { showOtPinDialog = false },
            onConfirmSave = { otMemberName ->
                val updatedList = allCategories.map { cat ->
                    CategoryWeight(categoryName = cat, percentage = draftWeights[cat] ?: 0f)
                }
                onSaveCategoryWeights(updatedList)
                Toast.makeText(
                    context,
                    "Sleutel geautoriseerd door $otMemberName en opgeslagen!",
                    Toast.LENGTH_LONG
                ).show()
                showOtPinDialog = false
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Standaard Sleutel Herstellen") },
            text = { Text("Weet je zeker dat je de sleutel-verdeling wilt herstellen naar de standaard RSW percentages?") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetCategoryWeights()
                        Toast.makeText(context, "Standaard sleutel hersteld", Toast.LENGTH_SHORT).show()
                        showResetConfirmDialog = false
                    }
                ) {
                    Text("Herstellen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Annuleren")
                }
            }
        )
    }
}

@Composable
fun OtPinConfirmDialog(
    registeredUsers: List<JuryMember>,
    onDismiss: () -> Unit,
    onConfirmSave: (otMemberName: String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("OT Autorisatie Vereist")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Het opslaan van een nieuwe sleutel herbereken direct de uitslag van het gehele kamp. Voer de pincode in van een OrganisatieTeam (OT) lid ter autorisatie:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 8) {
                            pin = it
                            errorMessage = null
                        }
                    },
                    label = { Text("OT Pincode *") },
                    placeholder = { Text("Pincode van OT-lid") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val otUser = registeredUsers.find {
                        (it.isAdmin || it.role.contains("Organisatie", ignoreCase = true)) && it.pin == pin.trim()
                    }
                    if (otUser != null) {
                        onConfirmSave(otUser.name)
                    } else {
                        errorMessage = "Onjuiste pincode of geen OrganisatieTeam-rechten!"
                    }
                },
                enabled = pin.isNotBlank()
            ) {
                Text("Autoriseren & Opslaan")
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
fun SleutelScreenPreview() {
    GertieTheme {
        SleutelScreen(
            aspects = SampleData.defaultAspects,
            categoryWeights = SampleData.defaultCategoryWeights,
            registeredUsers = SampleData.defaultJuryMembers,
            onSaveCategoryWeights = {},
            onResetCategoryWeights = {}
        )
    }
}
