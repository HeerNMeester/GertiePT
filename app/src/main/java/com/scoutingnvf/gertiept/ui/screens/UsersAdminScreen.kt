package com.scoutingnvf.gertiept.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cabin
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Gite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.CampEdition
import com.scoutingnvf.gertiept.model.DeviceStats
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.RolePermission
import com.scoutingnvf.gertiept.model.ScoreAuditLog
import com.scoutingnvf.gertiept.model.ScoreEntry
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.Subcamp
import com.scoutingnvf.gertiept.model.getTeamColorHex
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import java.io.BufferedReader
import java.io.InputStreamReader

val subcampColorOptions = listOf(
    0xFFD32F2F, // Rood
    0xFF1976D2, // Blauw
    0xFF388E3C, // Groen
    0xFFE65100, // Oranje
    0xFF7B1FA2, // Paars
    0xFF5D4037, // Bruin
    0xFF00796B, // Teal
    0xFFFBC02D  // Geel
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersAdminScreen(
    currentUserId: String,
    masterAdminUids: Set<String>,
    activeTenantConfig: com.scoutingnvf.gertiept.data.FirebaseTenantConfig,
    users: List<JuryMember>,
    subcamps: List<Subcamp> = SampleData.defaultSubcamps,
    patrols: List<Patrol> = emptyList(),
    aspects: List<ScoringAspect> = emptyList(),
    scores: List<ScoreEntry> = emptyList(),
    programs: List<Program> = SampleData.defaultPrograms,
    rolePermissions: List<RolePermission> = SampleData.defaultRolePermissions,
    campEditions: List<CampEdition> = emptyList(),
    activeEditionId: String = "2027",
    onSelectCampEdition: (String) -> Unit = {},
    onAddCampEdition: (year: Int, name: String, startDate: String, endDate: String, badgeImageUrl: String) -> Result<Unit> = { _, _, _, _, _ -> Result.success(Unit) },
    onUpdateCampEdition: (CampEdition) -> Unit = {},
    onDeleteCampEdition: (String) -> Boolean = { true },
    onAddUser: (name: String, email: String, role: String, isAdmin: Boolean, isJury: Boolean, onResult: (Result<Unit>) -> Unit) -> Unit,
    onUpdateUser: (JuryMember) -> Result<Unit> = { Result.success(Unit) },
    onApproveUser: (user: JuryMember, approved: Boolean) -> Unit = { _, _ -> },
    onRefreshUsers: () -> Unit = {},
    onSendPasswordReset: (email: String, onResult: (Result<Unit>) -> Unit) -> Unit = { _, cb -> cb(Result.success(Unit)) },
    onVerifyPassword: (password: String, onResult: (Boolean, String?) -> Unit) -> Unit = { _, cb -> cb(true, null) },
    onDeleteUser: (userId: String) -> Boolean,
    onAddSubcamp: (name: String, colorHex: Long) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onUpdateSubcamp: (Subcamp) -> Unit = {},
    onDeleteSubcamp: (subcampId: String) -> Unit = {},
    onResetSubcamps: () -> Unit = {},
    onImportProgramCsv: (String) -> Int = { 0 },
    onAddProgram: (Program) -> Unit = {},
    onUpdateProgram: (Program) -> Unit = {},
    onDeleteProgram: (String) -> Unit = {},
    onClearAllPrograms: () -> Unit = {},
    onUpdateRolePermission: (RolePermission) -> Unit = {},
    onResetRolePermissions: () -> Unit = {},
    auditLogs: List<ScoreAuditLog> = emptyList(),
    auditNotificationsEnabled: Boolean = true,
    auditLoggingEnabled: Boolean = true,
    firestoreReadsCount: Long = 0L,
    firestoreWritesCount: Long = 0L,
    allDeviceStats: List<DeviceStats> = emptyList(),
    isLeaderboardVisible: Boolean = false,
    onToggleLeaderboardVisibility: (Boolean) -> Unit = {},
    onRefreshFirestoreCounters: () -> Unit = {},
    onToggleAuditNotifications: (Boolean) -> Unit = {},
    onToggleAuditLogging: (Boolean) -> Unit = {},
    onClearAuditLogs: () -> Unit = {},
    onRefreshAuditLogs: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex == 5) onRefreshAuditLogs()
        if (selectedTabIndex == 6) onRefreshFirestoreCounters()
    }

    var showAddEditionDialog by remember { mutableStateOf(false) }
    var editionToEdit by remember { mutableStateOf<CampEdition?>(null) }
    var editionToDelete by remember { mutableStateOf<CampEdition?>(null) }

    var showAddUserDialog by remember { mutableStateOf(false) }
    var userToEdit by remember { mutableStateOf<JuryMember?>(null) }
    var userToSendReset by remember { mutableStateOf<JuryMember?>(null) }
    var userToDelete by remember { mutableStateOf<JuryMember?>(null) }

    var showAddSubcampDialog by remember { mutableStateOf(false) }
    var subcampToEdit by remember { mutableStateOf<Subcamp?>(null) }
    var showPasteProgramCsvDialog by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var importStatusText by remember { mutableStateOf("Bezig met inlezen van programma...") }

    val programFilePickerLauncher = rememberLauncherForActivityResult(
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
                                val count = onImportProgramCsv(content)
                                totalCount += count
                                filesProcessed++
                            }
                        }
                    }
                    Toast.makeText(context, "Succesvol $totalCount programma-onderdelen uit $filesProcessed bestand(en) geïmporteerd!", Toast.LENGTH_SHORT).show()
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
            if (selectedTabIndex == 0) {
                FloatingActionButton(
                    onClick = { showAddEditionDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Kamp/Editie toevoegen")
                }
            } else if (selectedTabIndex == 1) {
                FloatingActionButton(
                    onClick = { showAddUserDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Gebruiker toevoegen")
                }
            } else if (selectedTabIndex == 2) {
                FloatingActionButton(
                    onClick = { showAddSubcampDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Subkamp toevoegen")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Kampen (${campEditions.size})", maxLines = 1) },
                    icon = { Icon(Icons.Default.Cabin, contentDescription = null) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Gebruikers (${users.size})", maxLines = 1) },
                    icon = { Icon(Icons.Default.People, contentDescription = null) }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Subkampen (${subcamps.size})", maxLines = 1) },
                    icon = { Icon(Icons.Default.Gite, contentDescription = null) }
                )
                Tab(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    text = { Text("Programma CSV", maxLines = 1) },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
                )
                Tab(
                    selected = selectedTabIndex == 4,
                    onClick = { selectedTabIndex = 4 },
                    text = { Text("Rollen & Rechten", maxLines = 1) },
                    icon = { Icon(Icons.Default.Security, contentDescription = null) }
                )
                Tab(
                    selected = selectedTabIndex == 5,
                    onClick = { selectedTabIndex = 5 },
                    text = { Text("Score Logboek (${auditLogs.size})", maxLines = 1) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) }
                )
                Tab(
                    selected = selectedTabIndex == 6,
                    onClick = { selectedTabIndex = 6 },
                    text = { Text("Firebase Teller", maxLines = 1) },
                    icon = { Icon(Icons.Default.CloudSync, contentDescription = null) }
                )
            }

            when (selectedTabIndex) {
                0 -> {
                    CampEditionsAdminTab(
                        campEditions = campEditions,
                        activeEditionId = activeEditionId,
                        activePatrolsCount = patrols.size,
                        activeAspectsCount = aspects.size,
                        activeProgramsCount = programs.size,
                        activeScoresCount = scores.size,
                        isLeaderboardVisible = isLeaderboardVisible,
                        onToggleLeaderboardVisibility = onToggleLeaderboardVisibility,
                        onSelectEdition = {
                            onSelectCampEdition(it)
                            Toast.makeText(context, "Actief kamp ingesteld!", Toast.LENGTH_SHORT).show()
                        },
                        onEditEdition = { editionToEdit = it },
                        onDeleteEdition = { editionToDelete = it }
                    )
                }

                1 -> {
                    UsersAdminTab(
                        currentUserId = currentUserId,
                        masterAdminUids = masterAdminUids,
                        activeTenantConfig = activeTenantConfig,
                        users = users,
                        onApproveUser = onApproveUser,
                        onRefreshUsers = onRefreshUsers,
                        onEditUser = { userToEdit = it },
                        onSendReset = { userToSendReset = it },
                        onDeleteUser = { userToDelete = it }
                    )
                }

                2 -> {
                    SubcampsAdminTab(
                        subcamps = subcamps,
                        onEditSubcamp = { subcampToEdit = it },
                        onDeleteSubcamp = onDeleteSubcamp,
                        onResetSubcamps = onResetSubcamps
                    )
                }

                3 -> {
                    ProgramAdminTab(
                        programs = programs,
                        onImportFile = { programFilePickerLauncher.launch("*/*") },
                        onPasteCsv = { showPasteProgramCsvDialog = true },
                        onAddProgram = onAddProgram,
                        onUpdateProgram = onUpdateProgram,
                        onDeleteProgram = onDeleteProgram,
                        onClearAllPrograms = onClearAllPrograms
                    )
                }

                4 -> {
                    RolePermissionsAdminTab(
                        rolePermissions = rolePermissions,
                        onUpdatePermission = onUpdateRolePermission,
                        onResetToDefaults = onResetRolePermissions
                    )
                }

                5 -> {
                    ScoreAuditLogAdminTab(
                        auditLogs = auditLogs,
                        notificationsEnabled = auditNotificationsEnabled,
                        loggingEnabled = auditLoggingEnabled,
                        onToggleNotifications = onToggleAuditNotifications,
                        onToggleLogging = onToggleAuditLogging,
                        onClearLogs = onClearAuditLogs,
                        onRefreshLogs = onRefreshAuditLogs
                    )
                }

                6 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 10.dp)
                    ) {
                        FirebaseRequestCounterCard(
                            readsCount = firestoreReadsCount,
                            writesCount = firestoreWritesCount,
                            allDeviceStats = allDeviceStats,
                            onRefreshCounters = onRefreshFirestoreCounters
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddEditionDialog) {
        AddCampEditionDialog(
            onDismiss = { showAddEditionDialog = false },
            onConfirm = { year, name, start, end, badgeUrl ->
                val res = onAddCampEdition(year, name, start, end, badgeUrl)
                res.onSuccess {
                    Toast.makeText(context, "Nieuwe kamp-editie $name aangemaakt!", Toast.LENGTH_SHORT).show()
                    showAddEditionDialog = false
                }.onFailure {
                    Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (editionToEdit != null) {
        EditCampEditionDialog(
            edition = editionToEdit!!,
            onDismiss = { editionToEdit = null },
            onConfirm = { updated ->
                onUpdateCampEdition(updated)
                editionToEdit = null
                Toast.makeText(context, "Editie ${updated.name} bijgewerkt!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (editionToDelete != null) {
        DeleteCampConfirmDialog(
            edition = editionToDelete!!,
            onVerifyPassword = onVerifyPassword,
            onDismiss = { editionToDelete = null },
            onConfirmDelete = {
                val edName = editionToDelete!!.displayTitle
                val ok = onDeleteCampEdition(editionToDelete!!.id)
                if (ok) {
                    Toast.makeText(context, "Kamp '$edName' en alle bijbehorende data verwijderd!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Kan de laatste kamp-editie niet verwijderen!", Toast.LENGTH_LONG).show()
                }
                editionToDelete = null
            }
        )
    }

    if (showAddUserDialog) {
        AddUserDialog(
            onDismiss = { showAddUserDialog = false },
            onAddUser = onAddUser,
            onSuccess = { name ->
                Toast.makeText(context, "Gebruiker $name aangemaakt en wachtwoord-instelmail verstuurd!", Toast.LENGTH_LONG).show()
                showAddUserDialog = false
            }
        )
    }

    if (userToEdit != null) {
        EditUserDialog(
            user = userToEdit!!,
            masterAdminUids = masterAdminUids,
            onDismiss = { userToEdit = null },
            onConfirm = { updated ->
                val result = onUpdateUser(updated)
                result.onSuccess {
                    Toast.makeText(context, "Gebruiker ${updated.name} bijgewerkt!", Toast.LENGTH_SHORT).show()
                    userToEdit = null
                }.onFailure { ex ->
                    Toast.makeText(context, ex.message, Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (userToSendReset != null) {
        val target = userToSendReset!!
        AlertDialog(
            onDismissRequest = { userToSendReset = null },
            title = { Text("Wachtwoord-resetmail sturen") },
            text = {
                Text(
                    if (target.email.isNotBlank()) {
                        "Wil je een wachtwoord-resetmail sturen naar ${target.name} (${target.email})?"
                    } else {
                        "Deze gebruiker heeft nog geen e-mailadres gekoppeld."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendPasswordReset(target.email) { res ->
                            res.onSuccess {
                                Toast.makeText(context, "Resetmail verstuurd naar ${target.email}", Toast.LENGTH_LONG).show()
                            }.onFailure { ex ->
                                Toast.makeText(context, ex.message ?: "Versturen mislukt.", Toast.LENGTH_LONG).show()
                            }
                        }
                        userToSendReset = null
                    },
                    enabled = target.email.isNotBlank()
                ) { Text("Versturen") }
            },
            dismissButton = {
                TextButton(onClick = { userToSendReset = null }) { Text("Annuleren") }
            }
        )
    }

    if (userToDelete != null) {
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Gebruiker verwijderen") },
            text = { Text("Weet je zeker dat je account '${userToDelete?.name}' uit de lijst wilt verwijderen?") },
            confirmButton = {
                Button(
                    onClick = {
                        userToDelete?.let {
                            val success = onDeleteUser(it.id)
                            if (success) {
                                Toast.makeText(context, "Gebruiker verwijderd", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Kan jezelf, een hoofd-admin of de laatste beheerder niet verwijderen!", Toast.LENGTH_LONG).show()
                            }
                        }
                        userToDelete = null
                    }
                ) { Text("Verwijderen") }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) { Text("Annuleren") }
            }
        )
    }

    if (showAddSubcampDialog) {
        AddSubcampDialog(
            onDismiss = { showAddSubcampDialog = false },
            onConfirm = { name, color ->
                onAddSubcamp(name, color)
                showAddSubcampDialog = false
            }
        )
    }

    if (subcampToEdit != null) {
        EditSubcampDialog(
            subcamp = subcampToEdit!!,
            onDismiss = { subcampToEdit = null },
            onConfirm = { updated ->
                onUpdateSubcamp(updated)
                subcampToEdit = null
            }
        )
    }

    if (showPasteProgramCsvDialog) {
        PasteCsvDialog(
            title = "Programma importeren via CSV",
            placeholder = "Datum;Starttijd;Eindtijd;Notificatie;Titel;Omschrijving;Locatie;PaRoBa's;OrganisatieTeam;Spelteam;Theaterteam;Hiketeam;JuryTeam;Subkampleiding;Kookstaf;Handjes",
            onDismiss = { showPasteProgramCsvDialog = false },
            onConfirm = { csv ->
                showPasteProgramCsvDialog = false
                scope.launch {
                    isImporting = true
                    importStatusText = "Verwerken van geplakte programma CSV-data..."
                    try {
                        var count = 0
                        withContext(Dispatchers.IO) {
                            count = onImportProgramCsv(csv)
                        }
                        Toast.makeText(context, "$count programma-onderdelen geïmporteerd!", Toast.LENGTH_SHORT).show()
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
                            containerColor = if (isActive) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceContainer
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
                                            color = if (isActive) Color(0xFFC8E6C9) else MaterialTheme.colorScheme.primaryContainer,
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
                                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFFC8E6C9)),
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

@Composable
fun RolePermissionsAdminTab(
    rolePermissions: List<RolePermission>,
    onUpdatePermission: (RolePermission) -> Unit,
    onResetToDefaults: () -> Unit,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rollen, Rechten & Privacy",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Stel per medewerkersrol in welke schermen en gegevens toegankelijk zijn.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sorteer op alfabet, maar behoud logische groepering via oplopende bevoegdheden (aantal rechten)
            val sortedPermissions = rolePermissions.sortedWith(compareBy({ -listOf(it.canViewAdmin, it.canViewJury, it.canViewMedicalNotes, it.canViewScoutDetailsAndAllergies, it.canViewPatrols, it.canViewProgram).count { bool -> bool } }, { it.roleName }))
            items(sortedPermissions, key = { it.roleName }) { perm ->
                RolePermissionCard(
                    permission = perm,
                    onUpdate = onUpdatePermission
                )
            }
        }
    }
}

@Composable
fun RolePermissionCard(
    permission: RolePermission,
    onUpdate: (RolePermission) -> Unit,
    modifier: Modifier = Modifier
) {
    val roleColor = Color(getTeamColorHex(permission.roleName))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(roleColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = permission.roleName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (permission.description.isNotBlank()) {
                Text(
                    text = permission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            // Schakelaars
            PermissionToggleRow(
                label = "📅 Programma inzien",
                checked = permission.canViewProgram,
                onCheckedChange = { onUpdate(permission.copy(canViewProgram = it)) }
            )

            PermissionToggleRow(
                label = "👥 PaRoBa's inzien",
                checked = permission.canViewPatrols,
                onCheckedChange = { onUpdate(permission.copy(canViewPatrols = it)) }
            )

            PermissionToggleRow(
                label = "🏥 Scout-details & Allergieën inzien",
                checked = permission.canViewScoutDetailsAndAllergies,
                onCheckedChange = { onUpdate(permission.copy(canViewScoutDetailsAndAllergies = it)) }
            )

            PermissionToggleRow(
                label = "💊 Medische informatie inzien (Medicatie, astma, etc.)",
                checked = permission.canViewMedicalNotes,
                onCheckedChange = { onUpdate(permission.copy(canViewMedicalNotes = it)) }
            )

            PermissionToggleRow(
                label = "⚖️ Jury-onderdelen (Scoren, Klassement, Aspecten)",
                checked = permission.canViewJury,
                onCheckedChange = { onUpdate(permission.copy(canViewJury = it)) }
            )

            PermissionToggleRow(
                label = "🛡️ Beheerderstoegang",
                checked = permission.canViewAdmin,
                onCheckedChange = { onUpdate(permission.copy(canViewAdmin = it)) }
            )
        }
    }
}

@Composable
fun PermissionToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun UsersAdminTab(
    currentUserId: String,
    masterAdminUids: Set<String>,
    activeTenantConfig: com.scoutingnvf.gertiept.data.FirebaseTenantConfig,
    users: List<JuryMember>,
    onApproveUser: (JuryMember, Boolean) -> Unit,
    onRefreshUsers: () -> Unit,
    onEditUser: (JuryMember) -> Unit,
    onSendReset: (JuryMember) -> Unit,
    onDeleteUser: (JuryMember) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val pendingUsers = remember(users) { users.filter { !it.approved }.sortedBy { it.name } }
    val approvedUsers = remember(users) {
        users.filter { it.approved }.sortedWith(
            compareBy(
                { -listOf(it.isAdmin, it.role.contains("Organisatie", ignoreCase = true), it.role.contains("Jury", ignoreCase = true)).count { bool -> bool } },
                { it.name }
            )
        )
    }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gebruikers- & Medewerkersbeheer",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${approvedUsers.size} goedgekeurd (${approvedUsers.count { it.isJury }} juryleden, ${approvedUsers.count { it.isAdmin }} beheerders)" +
                            if (pendingUsers.isNotEmpty()) " • ${pendingUsers.size} in afwachting" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    onRefreshUsers()
                    Toast.makeText(context, "Gebruikerslijst vernieuwd", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Gebruikers vernieuwen",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        val jsonConfig = org.json.JSONObject().apply {
            put("name", activeTenantConfig.name)
            put("apiKey", activeTenantConfig.apiKey)
            put("projectId", activeTenantConfig.projectId)
            put("appId", activeTenantConfig.appId)
            put("authDomain", activeTenantConfig.authDomain)
            put("storageBucket", activeTenantConfig.storageBucket)
        }.toString()

        val rawBase64 = android.util.Base64.encodeToString(
            jsonConfig.toByteArray(Charsets.UTF_8),
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        val encodedConnectParam = java.net.URLEncoder.encode(rawBase64, "UTF-8")
        val connectUrl = "https://gertie-rswnvf.web.app/?connect=$encodedConnectParam"

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "share_env_card") {
                val ctx = androidx.compose.ui.platform.LocalContext.current
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Omgeving delen",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Deel deze koppeling met jouw staf of juryleden zodat ze in deze omgeving ('${activeTenantConfig.name.takeIf { it.isNotBlank() } ?: activeTenantConfig.projectId}') inloggen:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = connectUrl,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(48.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val clipboard = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Koppel-link", connectUrl))
                                    Toast.makeText(ctx, "Koppel-link gekopieerd!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Kopiëren")
                            }
                        }
                    }
                }
            }

            if (pendingUsers.isNotEmpty()) {
                item(key = "pending_header") {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Wachten op goedkeuring (${pendingUsers.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                items(pendingUsers, key = { "pending_${it.id}" }) { user ->
                    UserCard(
                        user = user,
                        masterAdminUids = masterAdminUids,
                        isCurrentUser = user.id == currentUserId,
                        onApprove = {
                            onApproveUser(user, true)
                            Toast.makeText(context, "${user.name} goedgekeurd!", Toast.LENGTH_SHORT).show()
                        },
                        onEdit = { onEditUser(user) },
                        onSendReset = { onSendReset(user) },
                        onDelete = { onDeleteUser(user) }
                    )
                }

                item(key = "approved_header") {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }

            items(approvedUsers, key = { it.id }) { user ->
                UserCard(
                    user = user,
                    masterAdminUids = masterAdminUids,
                    isCurrentUser = user.id == currentUserId,
                    onApprove = {
                        onApproveUser(user, true)
                        Toast.makeText(context, "${user.name} goedgekeurd!", Toast.LENGTH_SHORT).show()
                    },
                    onEdit = { onEditUser(user) },
                    onSendReset = { onSendReset(user) },
                    onDelete = { onDeleteUser(user) }
                )
            }
        }
    }
}

@Composable
fun UserCard(
    user: JuryMember,
    masterAdminUids: Set<String>,
    isCurrentUser: Boolean,
    onApprove: () -> Unit,
    onEdit: () -> Unit,
    onSendReset: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val teamColor = Color(getTeamColorHex(user.role))
    val isMasterAdmin = user.id in masterAdminUids

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!user.approved) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(user.avatarColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.name.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isCurrentUser) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(Jij)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (user.email.isNotBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(user.role) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = teamColor.copy(alpha = 0.2f),
                                labelColor = teamColor
                            ),
                            modifier = Modifier.height(24.dp)
                        )

                        if (user.isAdmin) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text(if (isMasterAdmin) "Hoofd-admin" else "Admin") },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                                    labelColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                        }

                        if (!user.approved) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text("Wacht op akkoord") },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Gebruiker bewerken",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                    }

                    if (user.email.isNotBlank()) {
                        IconButton(onClick = onSendReset) {
                            Icon(
                                imageVector = Icons.Default.LockReset,
                                contentDescription = "Wachtwoord-resetmail sturen",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (!isCurrentUser && !isMasterAdmin) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Gebruiker verwijderen",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            if (!user.approved) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Goedkeuren")
                    }
                    if (!isCurrentUser && !isMasterAdmin) {
                        OutlinedButton(
                            onClick = onDelete,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Weigeren")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onAddUser: (name: String, email: String, role: String, isAdmin: Boolean, isJury: Boolean, onResult: (Result<Unit>) -> Unit) -> Unit,
    onSuccess: (name: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(SampleData.standardTeamRoles[4]) } // Default JuryTeam
    var isAdmin by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Gebruiker toevoegen") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Naam *") },
                    placeholder = { Text("bijv. Robin") },
                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text("E-mailadres *") },
                    placeholder = { Text("naam@voorbeeld.nl") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { if (!isSubmitting) dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Functie / Rol *") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        SampleData.standardTeamRoles.forEach { option ->
                            val optionColor = Color(getTeamColorHex(option))
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(optionColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(option)
                                    }
                                },
                                onClick = {
                                    role = option
                                    if (!option.contains("Organisatie", ignoreCase = true)) {
                                        isAdmin = false
                                    }
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                val canBeAdmin = role.contains("Organisatie", ignoreCase = true)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isAdmin && canBeAdmin,
                        onCheckedChange = { if (canBeAdmin && !isSubmitting) isAdmin = it },
                        enabled = canBeAdmin && !isSubmitting
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("Beheerder (toegang tot Beheer)")
                        if (!canBeAdmin) {
                            Text(
                                text = "Alleen leden van het OrganisatieTeam kunnen Beheerder zijn.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Text(
                    text = "Er wordt een Firebase-account aangemaakt en een e-mail verstuurd zodat deze medewerker zelf een wachtwoord kan instellen.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    val canBeAdmin = role.contains("Organisatie", ignoreCase = true)
                    val finalIsAdmin = isAdmin && canBeAdmin
                    val computedIsJury = role.contains("Jury", ignoreCase = true) || canBeAdmin || finalIsAdmin
                    isSubmitting = true
                    errorMessage = null
                    val cleanName = name.trim()
                    onAddUser(cleanName, email.trim(), role.trim(), finalIsAdmin, computedIsJury) { res ->
                        isSubmitting = false
                        res.onSuccess {
                            onSuccess(cleanName)
                        }.onFailure { ex ->
                            errorMessage = ex.message ?: "Aanmaken mislukt."
                        }
                    }
                },
                enabled = name.isNotBlank() && email.isNotBlank() && !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Toevoegen")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Annuleren")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUserDialog(
    user: JuryMember,
    masterAdminUids: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (JuryMember) -> Unit
) {
    val isMasterAdmin = user.id in masterAdminUids
    var name by remember { mutableStateOf(user.name) }
    var role by remember { mutableStateOf(user.role) }
    var isAdmin by remember { mutableStateOf(user.isAdmin || isMasterAdmin) }
    var approved by remember { mutableStateOf(user.approved || isMasterAdmin) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gebruiker bewerken") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Naam *") },
                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (user.email.isNotBlank()) {
                    OutlinedTextField(
                        value = user.email,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("E-mailadres") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { if (!isMasterAdmin) dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        enabled = !isMasterAdmin,
                        label = { Text("Functie / Rol *") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        SampleData.standardTeamRoles.forEach { option ->
                            val optionColor = Color(getTeamColorHex(option))
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(optionColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(option)
                                    }
                                },
                                onClick = {
                                    role = option
                                    if (!option.contains("Organisatie", ignoreCase = true)) {
                                        isAdmin = false
                                    }
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                val canBeAdmin = role.contains("Organisatie", ignoreCase = true)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isAdmin && canBeAdmin,
                        onCheckedChange = { if (canBeAdmin && !isMasterAdmin) isAdmin = it },
                        enabled = canBeAdmin && !isMasterAdmin
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("Beheerder (toegang tot Beheer)")
                        if (isMasterAdmin) {
                            Text(
                                text = "Hoofd-admin status is beschermd.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else if (!canBeAdmin) {
                            Text(
                                text = "Alleen leden van het OrganisatieTeam kunnen Beheerder zijn.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = approved,
                        onCheckedChange = { if (!isMasterAdmin) approved = it },
                        enabled = !isMasterAdmin
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Account goedgekeurd voor app-toegang")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val canBeAdmin = role.contains("Organisatie", ignoreCase = true)
                        val finalIsAdmin = isMasterAdmin || (isAdmin && canBeAdmin)
                        val computedIsJury = role.contains("Jury", ignoreCase = true) || canBeAdmin || finalIsAdmin
                        val updated = user.copy(
                            name = name.trim(),
                            role = if (isMasterAdmin) "OrganisatieTeam" else role.trim(),
                            isAdmin = finalIsAdmin,
                            isJury = computedIsJury,
                            approved = if (isMasterAdmin) true else approved,
                            avatarColorHex = getTeamColorHex(if (isMasterAdmin) "OrganisatieTeam" else role.trim())
                        )
                        onConfirm(updated)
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
fun SubcampsAdminTab(
    subcamps: List<Subcamp>,
    onEditSubcamp: (Subcamp) -> Unit,
    onDeleteSubcamp: (String) -> Unit,
    onResetSubcamps: () -> Unit,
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
                    text = "Subkampen Beheer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${subcamps.size} subkampen geconfigureerd",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(subcamps, key = { it.id }) { subcamp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(subcamp.colorHex))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = subcamp.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onEditSubcamp(subcamp) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Subkamp bewerken", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteSubcamp(subcamp.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Subkamp verwijderen", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgramAdminTab(
    programs: List<Program>,
    onImportFile: () -> Unit,
    onPasteCsv: () -> Unit,
    onAddProgram: (Program) -> Unit = {},
    onUpdateProgram: (Program) -> Unit = {},
    onDeleteProgram: (String) -> Unit = {},
    onClearAllPrograms: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var programToDelete by remember { mutableStateOf<Program?>(null) }
    var programToEdit by remember { mutableStateOf<Program?>(null) }
    var showAddProgramDialog by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }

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
                    text = "Programma Importeren & Beheren",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${programs.size} programma-onderdelen geladen.",
                    style = MaterialTheme.typography.bodyMedium,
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
                        Text("Bestand")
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

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showAddProgramDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nieuw Onderdeel Handmatig Toevoegen")
                }

                if (programs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showClearAllConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Programma leegmaken (${programs.size} onderdelen)")
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(programs, key = { it.id }) { prog ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prog.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (prog.displayTime.isNotBlank()) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(prog.displayTime, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.height(26.dp)
                                    )
                                }
                                IconButton(onClick = { programToEdit = prog }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Bewerken",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { programToDelete = prog }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Verwijderen",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        if (prog.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prog.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (prog.requiredTeams.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Teams: ${prog.requiredTeams.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddProgramDialog) {
        EditProgramDialog(
            program = Program(date = "2027-04-09", startTime = "12:00"),
            isNew = true,
            onDismiss = { showAddProgramDialog = false },
            onConfirm = { newProg ->
                onAddProgram(newProg)
                showAddProgramDialog = false
            }
        )
    }

    if (programToEdit != null) {
        EditProgramDialog(
            program = programToEdit!!,
            isNew = false,
            onDismiss = { programToEdit = null },
            onConfirm = { updatedProg ->
                onUpdateProgram(updatedProg)
                programToEdit = null
            }
        )
    }

    if (programToDelete != null) {
        AlertDialog(
            onDismissRequest = { programToDelete = null },
            title = { Text("Programma-onderdeel verwijderen") },
            text = { Text("Weet je zeker dat je '${programToDelete?.title}' wilt verwijderen uit het programma?") },
            confirmButton = {
                Button(
                    onClick = {
                        programToDelete?.let { onDeleteProgram(it.id) }
                        programToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Verwijderen")
                }
            },
            dismissButton = {
                TextButton(onClick = { programToDelete = null }) {
                    Text("Annuleren")
                }
            }
        )
    }

    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = { Text("Programma leegmaken") },
            text = { Text("Weet je zeker dat je ALLE ${programs.size} programma-onderdelen wilt verwijderen?") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllPrograms()
                        showClearAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Alles Wissen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) {
                    Text("Annuleren")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProgramDialog(
    program: Program,
    isNew: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (Program) -> Unit
) {
    var title by remember { mutableStateOf(program.title) }
    var date by remember { mutableStateOf(program.date) }
    var startTime by remember { mutableStateOf(program.startTime) }
    var endTime by remember { mutableStateOf(program.endTime) }
    var description by remember { mutableStateOf(program.description) }
    var location by remember { mutableStateOf(program.location) }
    var selectedTeams by remember { mutableStateOf(program.requiredTeams.toSet()) }

    val availableTeams = listOf(
        "OrganisatieTeam", "Spelteam", "Theaterteam", "Hiketeam",
        "JuryTeam", "Subkampleiding", "Kookstaf", "Handjes"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Programma-onderdeel Toevoegen" else "Programma-onderdeel Bewerken") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titel / Naam *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Datum (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Locatie") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Starttijd (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("Eindtijd (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Omschrijving / Uitleg") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Gevraagde Teams:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableTeams.forEach { team ->
                        val isSelected = selectedTeams.contains(team)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedTeams = if (isSelected) {
                                    selectedTeams - team
                                } else {
                                    selectedTeams + team
                                }
                            },
                            label = { Text(team, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        program.copy(
                            title = title.trim(),
                            date = date.trim(),
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            description = description.trim(),
                            location = location.trim(),
                            requiredTeams = selectedTeams.toList()
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) {
                Text(if (isNew) "Toevoegen" else "Opslaan")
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
fun ScoreAuditLogAdminTab(
    auditLogs: List<ScoreAuditLog>,
    notificationsEnabled: Boolean,
    loggingEnabled: Boolean,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleLogging: (Boolean) -> Unit,
    onClearLogs: () -> Unit,
    onRefreshLogs: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showClearConfirm by remember { mutableStateOf(false) }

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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Score-Wijzigingen & Audit Logboek",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedButton(
                        onClick = onRefreshLogs,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verversen", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(
                    text = "Leden van het OT krijgen een melding wanneer een ingevulde score meer dan 15 minuten na eerste opslag wordt aangepast.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notificaties voor OT inschakelen", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Toon live meldingen bij score-herziening >= 15 min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Wijzigingen in logboek opslaan", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Bewaar historie van aangepaste scores in de database", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = loggingEnabled,
                        onCheckedChange = onToggleLogging
                    )
                }

                if (auditLogs.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Logboek Opschonen (${auditLogs.size} meldingen)")
                    }
                }
            }
        }

        if (auditLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Er zijn geen score-herzieningen vastgelegd.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(auditLogs, key = { it.id }) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = log.judgeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                SuggestionChip(
                                    onClick = {},
                                    label = {
                                        Text(
                                            "${log.oldPoints} ➔ ${log.newPoints} pt",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    modifier = Modifier.height(26.dp)
                                )
                            }

                            Text(
                                text = "PaRoBa: ${log.patrolTitle} • Onderdeel: ${log.aspectName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Eerste opslag: ${log.displayTimeFirst}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Nieuwe opslag: ${log.displayTimeNew}",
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

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Logboek Opschonen") },
            text = { Text("Weet je zeker dat je alle ${auditLogs.size} vastgelegde score-herzieningen wilt wissen?") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearLogs()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Wissen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Annuleren")
                }
            }
        )
    }
}

@Composable
fun AddSubcampDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(subcampColorOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Subkamp toevoegen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Naam subkamp *") },
                    placeholder = { Text("bijv. Subkamp Geel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kies Subkampkleur:")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    subcampColorOptions.forEach { colorHex ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(colorHex))
                                .clickable { selectedColor = colorHex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim(), selectedColor) },
                enabled = name.isNotBlank()
            ) { Text("Toevoegen") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuleren") }
        }
    )
}

@Composable
fun EditSubcampDialog(
    subcamp: Subcamp,
    onDismiss: () -> Unit,
    onConfirm: (Subcamp) -> Unit
) {
    var name by remember { mutableStateOf(subcamp.name) }
    var selectedColor by remember { mutableStateOf(subcamp.colorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Subkamp bewerken") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Naam subkamp *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kies Subkampkleur:")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    subcampColorOptions.forEach { colorHex ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(colorHex))
                                .clickable { selectedColor = colorHex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(subcamp.copy(name = name.trim(), colorHex = selectedColor))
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
fun FirebaseRequestCounterCard(
    readsCount: Long,
    writesCount: Long,
    allDeviceStats: List<DeviceStats> = emptyList(),
    onRefreshCounters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxDailyReads = 50000L
    val maxDailyWrites = 20000L

    val todayDeviceStats = remember(allDeviceStats) {
        val nowCal = java.util.Calendar.getInstance()
        allDeviceStats.filter { stats ->
            if (stats.lastUpdatedTimestamp <= 0) return@filter false
            val statsCal = java.util.Calendar.getInstance().apply { timeInMillis = stats.lastUpdatedTimestamp }
            statsCal.get(java.util.Calendar.YEAR) == nowCal.get(java.util.Calendar.YEAR) &&
            statsCal.get(java.util.Calendar.DAY_OF_YEAR) == nowCal.get(java.util.Calendar.DAY_OF_YEAR)
        }
    }

    val projectTotalReads = todayDeviceStats.sumOf { it.readsCount }.coerceAtLeast(readsCount)
    val projectTotalWrites = todayDeviceStats.sumOf { it.writesCount }.coerceAtLeast(writesCount)
    val activeDevicesCount = todayDeviceStats.size.coerceAtLeast(1)

    val readsProgress = (projectTotalReads.toFloat() / maxDailyReads.toFloat()).coerceIn(0f, 1f)
    val writesProgress = (projectTotalWrites.toFloat() / maxDailyWrites.toFloat()).coerceIn(0f, 1f)

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔥 Firebase Request Teller ($activeDevicesCount toestellen)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedButton(
                    onClick = onRefreshCounters,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verversen", style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                text = "Livetelling van alle leesoopdrachten (Reads) en schrijfopdrachten (Writes) van álle actieve telefoons/webgebruikers samen, vergeleken met de gratis Firebase daglimiet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 1. Reads Meter (Project Totaal)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("📖 Totaal Reads (Alle toestellen):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("$projectTotalReads / 50.000", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { readsProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Text(
                    text = "Dit toestel: $readsCount Reads",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // 2. Writes Meter (Project Totaal)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("✏️ Totaal Writes (Alle toestellen):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("$projectTotalWrites / 20.000", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                LinearProgressIndicator(
                    progress = { writesProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Text(
                    text = "Dit toestel: $writesCount Writes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UsersAdminScreenPreview() {
    GertieTheme {
        UsersAdminScreen(
            currentUserId = SampleData.defaultJuryMembers[0].id,
            masterAdminUids = setOf(SampleData.defaultJuryMembers[0].id),
            activeTenantConfig = com.scoutingnvf.gertiept.data.FirebaseTenantConfig.default(),
            users = SampleData.defaultJuryMembers,
            subcamps = SampleData.defaultSubcamps,
            programs = SampleData.defaultPrograms,
            rolePermissions = SampleData.defaultRolePermissions,
            campEditions = SampleData.defaultCampEditions,
            activeEditionId = "2027",
            onAddUser = { _, _, _, _, _, cb -> cb(Result.success(Unit)) },
            onDeleteUser = { true }
        )
    }
}
