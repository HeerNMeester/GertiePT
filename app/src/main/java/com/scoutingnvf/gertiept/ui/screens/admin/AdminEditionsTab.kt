package com.scoutingnvf.gertiept.ui.screens.admin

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.scoutingnvf.gertiept.model.CampEdition

@Composable
fun CampEditionsAdminTab(
    campEditions: List<CampEdition>,
    activeEditionId: String,
    activePatrolsCount: Int = 0,
    activeAspectsCount: Int = 0,
    activeProgramsCount: Int = 0,
    activeScoresCount: Int = 0,
    isLeaderboardVisible: Boolean = false,
    onToggleLeaderboardVisibility: (Boolean) -> Unit = {},
    onSelectEdition: (String) -> Unit,
    onEditEdition: (CampEdition) -> Unit,
    onDeleteEdition: (CampEdition) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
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
                    text = "Kamp-Edities & Jaartallen",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Schakel tussen kampen of maak een nieuw kamp/jaartal aan. Alle data (programma, PaRoBa's, scores) worden per editie bewaard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🏆 Klassement Openbaar Zichtbaar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isLeaderboardVisible)
                            "Zichtbaar voor alle juryleden in het menu. Schakel uit om de uitslag te verbergen tot de prijsuitreiking."
                        else
                            "Verborgen voor juryleden. Alleen beheerders kunnen de tussenstand momenteel inzien.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = isLeaderboardVisible,
                    onCheckedChange = onToggleLeaderboardVisibility,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = Color(0xFF2E7D32)
                    )
                )
            }
        }

        if (campEditions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Er zijn momenteel geen kampen geconfigureerd.\nTik op + om een nieuw kamp aan te maken.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(campEditions, key = { it.id }) { edition ->
                    val isActive = edition.id == activeEditionId
                    val livePatrolsCount = if (isActive) activePatrolsCount else edition.effectivePatrolsCount
                    val liveAspectsCount = if (isActive) activeAspectsCount else edition.effectiveAspectsCount
                    val liveProgramsCount = if (isActive) activeProgramsCount else edition.effectiveProgramsCount
                    val liveScoresCount = if (isActive) activeScoresCount else edition.effectiveScoresCount

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (edition.badgeImageUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = edition.badgeImageUrl,
                                            contentDescription = "Kamp Badge Embleem",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.WorkspacePremium,
                                                    contentDescription = "Kamp Badge Embleem",
                                                    tint = if (isActive) Color(0xFF1B5E20) else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = edition.displayTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (isActive) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text("🟢 ACTIEF KAMP", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20)) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                        modifier = Modifier.height(26.dp)
                                    )
                                } else {
                                    Button(
                                        onClick = { onSelectEdition(edition.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(30.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text("Schakelen")
                                    }
                                }
                            }

                            Text(
                                text = "Datums: ${edition.startDate} t/m ${edition.endDate}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "$livePatrolsCount PaRoBa's • $liveAspectsCount onderdelen • $liveProgramsCount programma-items • $liveScoresCount ingevulde scores",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { onEditEdition(edition) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editie bewerken", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteEdition(edition) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Editie verwijderen", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddCampEditionDialog(
    onDismiss: () -> Unit,
    onConfirm: (year: Int, name: String, startDate: String, endDate: String, badgeImageUrl: String) -> Unit
) {
    var yearStr by remember { mutableStateOf("2028") }
    var name by remember { mutableStateOf("RSW 2028 - Ruimteavontuur") }
    var startDate by remember { mutableStateOf("2028-04-14") }
    var endDate by remember { mutableStateOf("2028-04-16") }
    var badgeImageUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nieuw Kamp / Jaartal Toevoegen") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = yearStr,
                    onValueChange = { yearStr = it },
                    label = { Text("Jaartal *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Kamp / Editie Naam *") },
                    placeholder = { Text("bijv. RSW 2028 - Ruimteavontuur") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Begindatum (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("Einddatum (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = badgeImageUrl,
                    onValueChange = { badgeImageUrl = it },
                    label = { Text("Badge / Embleem Afbeelding URL (Optioneel)") },
                    placeholder = { Text("https://.../embleem.png") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val year = yearStr.toIntOrNull() ?: 2028
                    if (name.isNotBlank()) {
                        onConfirm(year, name.trim(), startDate.trim(), endDate.trim(), badgeImageUrl.trim())
                    }
                },
                enabled = name.isNotBlank() && yearStr.isNotBlank()
            ) {
                Text("Aanmaken")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuleren") }
        }
    )
}

@Composable
fun EditCampEditionDialog(
    edition: CampEdition,
    onDismiss: () -> Unit,
    onConfirm: (CampEdition) -> Unit
) {
    var yearStr by remember { mutableStateOf(edition.year.toString()) }
    var name by remember { mutableStateOf(edition.name) }
    var startDate by remember { mutableStateOf(edition.startDate) }
    var endDate by remember { mutableStateOf(edition.endDate) }
    var badgeImageUrl by remember { mutableStateOf(edition.badgeImageUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kamp Editie Bewerken") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = yearStr,
                    onValueChange = { yearStr = it },
                    label = { Text("Jaartal *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Kamp Naam *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Begindatum (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("Einddatum (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = badgeImageUrl,
                    onValueChange = { badgeImageUrl = it },
                    label = { Text("Badge / Embleem Afbeelding URL (Optioneel)") },
                    placeholder = { Text("https://.../embleem.png") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val year = yearStr.toIntOrNull() ?: edition.year
                    if (name.isNotBlank()) {
                        onConfirm(
                            edition.copy(
                                year = year,
                                name = name.trim(),
                                startDate = startDate.trim(),
                                endDate = endDate.trim(),
                                badgeImageUrl = badgeImageUrl.trim()
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("Opslaan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuleren") }
        }
    )
}

@Composable
fun DeleteCampConfirmDialog(
    edition: CampEdition,
    onVerifyPassword: (password: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isVerifying) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kamp Verwijderen")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Weet je zeker dat je kamp '${edition.displayTitle}' en ALLE bijbehorende data (PaRoBa's, onderdelen, scores, programma) definitief wilt verwijderen?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Bevestig met je eigen accountwachtwoord om de verwijdering uit te voeren:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Beheerder Wachtwoord *") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    enabled = !isVerifying,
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
                    isVerifying = true
                    errorMessage = null
                    onVerifyPassword(password) { ok, err ->
                        isVerifying = false
                        if (ok) {
                            onConfirmDelete()
                        } else {
                            errorMessage = err ?: "Onjuist wachtwoord!"
                        }
                    }
                },
                enabled = password.isNotBlank() && !isVerifying,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onError,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Definitief Verwijderen")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isVerifying
            ) {
                Text("Annuleren")
            }
        }
    )
}
