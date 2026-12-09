package com.scoutingnvf.gertiept.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cabin
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Gite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.scoutingnvf.gertiept.ui.screens.admin.AddCampEditionDialog
import com.scoutingnvf.gertiept.ui.screens.admin.AddSubcampDialog
import com.scoutingnvf.gertiept.ui.screens.admin.AddUserDialog
import com.scoutingnvf.gertiept.ui.screens.admin.CampEditionsAdminTab
import com.scoutingnvf.gertiept.ui.screens.admin.DeleteCampConfirmDialog
import com.scoutingnvf.gertiept.ui.screens.admin.EditCampEditionDialog
import com.scoutingnvf.gertiept.ui.screens.admin.EditSubcampDialog
import com.scoutingnvf.gertiept.ui.screens.admin.EditUserDialog
import com.scoutingnvf.gertiept.ui.screens.admin.FirebaseAdminTab
import com.scoutingnvf.gertiept.ui.screens.admin.FirebaseRequestCounterCard
import com.scoutingnvf.gertiept.ui.screens.admin.ImportProgressDialog
import com.scoutingnvf.gertiept.ui.screens.admin.PasteCsvDialog
import com.scoutingnvf.gertiept.ui.screens.admin.ProgramAdminTab
import com.scoutingnvf.gertiept.ui.screens.admin.RolePermissionsAdminTab
import com.scoutingnvf.gertiept.ui.screens.admin.ScoreAuditLogAdminTab
import com.scoutingnvf.gertiept.ui.screens.admin.SubcampsAdminTab
import com.scoutingnvf.gertiept.ui.screens.admin.UsersAdminTab
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
                    text = { Text("Firebase", maxLines = 1) },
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
                    FirebaseAdminTab(
                        activeTenantConfig = activeTenantConfig,
                        readsCount = firestoreReadsCount,
                        writesCount = firestoreWritesCount,
                        allDeviceStats = allDeviceStats,
                        onRefreshCounters = onRefreshFirestoreCounters
                    )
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
