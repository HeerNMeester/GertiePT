package com.scoutingnvf.gertiept

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.ui.AuthUiState
import com.scoutingnvf.gertiept.ui.CampViewModel
import com.scoutingnvf.gertiept.ui.screens.AspectsScreen
import com.scoutingnvf.gertiept.ui.screens.JuryLoginScreen
import com.scoutingnvf.gertiept.ui.screens.KitchenScreen
import com.scoutingnvf.gertiept.ui.screens.LeaderboardScreen
import com.scoutingnvf.gertiept.ui.screens.PatrolsScreen
import com.scoutingnvf.gertiept.ui.screens.ProgramScreen
import com.scoutingnvf.gertiept.ui.screens.ScoringScreen
import com.scoutingnvf.gertiept.ui.screens.SleutelScreen
import com.scoutingnvf.gertiept.ui.screens.UsersAdminScreen
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import kotlinx.coroutines.launch

fun showSystemNotification(context: android.content.Context, title: String, message: String, notificationId: Int) {
    try {
        val channelId = "program_reminders"
        val notificationManager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Draaiboek Herinneringen",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaties 15 minuten voor aanvang van programma-onderdelen"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    } catch (_: Exception) {}
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GertieTheme {
                val campViewModel: CampViewModel = viewModel()
                GertieApp(viewModel = campViewModel)
            }
        }
    }
}

enum class DestinationGroup(val label: String) {
    JURY("Jury"),
    GENERAL("Algemeen"),
    ADMIN("Beheer")
}

enum class CampDestination(
    val label: String,
    val icon: ImageVector,
    val group: DestinationGroup,
    val adminOnly: Boolean = false,
    val juryOnly: Boolean = false
) {
    // --- JURY ONDERDELEN ---
    SCORING("Scoren", Icons.Default.HowToVote, DestinationGroup.JURY, juryOnly = true),
    LEADERBOARD("Klassement", Icons.Default.EmojiEvents, DestinationGroup.JURY, juryOnly = true),
    KEY("Sleutel", Icons.Default.VpnKey, DestinationGroup.JURY, juryOnly = true),
    ASPECTS("Onderdelen", Icons.AutoMirrored.Filled.Assignment, DestinationGroup.JURY, juryOnly = true),

    // --- PROGRAMMA, PAROBA'S & KOOKSTAF ---
    PROGRAM("Programma", Icons.Default.ViewAgenda, DestinationGroup.GENERAL),
    PATROLS("PaRoBa's", Icons.Default.Groups, DestinationGroup.GENERAL),
    KITCHEN("Kookstaf", Icons.Default.SoupKitchen, DestinationGroup.GENERAL),

    // --- BEHEER ---
    USERS("Beheer", Icons.Default.AdminPanelSettings, DestinationGroup.ADMIN, adminOnly = true)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GertieApp(
    viewModel: CampViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    remember {
        viewModel.initSessionPersistence(context)
        true
    }

    val authUiState by viewModel.authUiState.collectAsState()
    val users by viewModel.users.collectAsState()
    val currentJury by viewModel.currentJuryMember.collectAsState()
    val subcamps by viewModel.subcamps.collectAsState()
    val programs by viewModel.programs.collectAsState()
    val aspects by viewModel.aspects.collectAsState()
    val patrols by viewModel.patrols.collectAsState()
    val scores by viewModel.scores.collectAsState()
    val rolePermissions by viewModel.rolePermissions.collectAsState()
    val categoryWeights by viewModel.categoryWeights.collectAsState()
    val campEditions by viewModel.campEditions.collectAsState()
    val activeTenantConfig by viewModel.activeTenantConfig.collectAsState()
    val activeEditionId by viewModel.activeEditionId.collectAsState()
    val activeEdition = campEditions.find { it.id == activeEditionId } ?: campEditions.firstOrNull()

    val auditLogs by viewModel.scoreAuditLogs.collectAsState()
    val auditNotificationsEnabled by viewModel.auditNotificationsEnabled.collectAsState()
    val auditLoggingEnabled by viewModel.auditLoggingEnabled.collectAsState()
    val latestAuditNotification by viewModel.latestAuditNotification.collectAsState()

    val calculatedSummary by viewModel.calculatedSummary.collectAsState()
    val isCalculatingScores by viewModel.isCalculatingScores.collectAsState()

    val firestoreReadsCount by viewModel.firestoreReadsCount.collectAsState()
    val firestoreWritesCount by viewModel.firestoreWritesCount.collectAsState()
    val allDeviceStats by viewModel.allDeviceStats.collectAsState()
    val isLeaderboardVisible by viewModel.isLeaderboardVisible.collectAsState()

    // Vraag notificatierechten op Android 13+ (API 33+)
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) {}
        LaunchedEffect(Unit) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Programma 15-minuten herinneringen per team (datum + tijd gecontroleerd)
    val notifiedProgramIds = remember { mutableStateListOf<String>() }
    var latestProgramReminder by remember { mutableStateOf<Pair<Program, Long>?>(null) }

    LaunchedEffect(programs, currentJury, activeEdition) {
        val userRole = currentJury?.role ?: return@LaunchedEffect
        while (true) {
            try {
                val now = Calendar.getInstance()

                programs.forEach { program ->
                    val isUserTeamRequired = program.requiredTeams.isEmpty() || program.requiredTeams.any { team ->
                        userRole.contains(team, ignoreCase = true) ||
                        team.contains(userRole, ignoreCase = true) ||
                        (team.equals("OT", ignoreCase = true) && userRole.contains("Organisatie", ignoreCase = true)) ||
                        (team.contains("Organisatie", ignoreCase = true) && userRole.contains("OT", ignoreCase = true))
                    }

                    if (isUserTeamRequired && program.startTime.isNotBlank()) {
                        val diffMinutes = calculateProgramDiffMinutes(program.date, program.startTime, now)

                        if (diffMinutes != null && diffMinutes in 0..15 && !notifiedProgramIds.contains(program.id)) {
                            notifiedProgramIds.add(program.id)

                            val notifTitle = "⏰ Draaiboek Herinnering ($diffMinutes min)"
                            val notifMsg = "${program.title} begint om ${program.startTime}${if (program.location.isNotBlank()) " bij ${program.location}" else ""}!"

                            showSystemNotification(context, notifTitle, notifMsg, program.id.hashCode())
                            latestProgramReminder = program to diffMinutes
                        }
                    }
                }
            } catch (_: Exception) {}
            kotlinx.coroutines.delay(30_000L)
        }
    }

    // Als jurylid/gebruiker niet is ingelogd of nog niet goedgekeurd, toon auth-scherm
    if (authUiState !is AuthUiState.Authenticated || currentJury == null) {
        val canClaimAsMasterAdmin by viewModel.canClaimAsMasterAdmin.collectAsState()

        JuryLoginScreen(
            authUiState = authUiState,
            activeTenantConfig = activeTenantConfig,
            canClaimAsMasterAdmin = canClaimAsMasterAdmin,
            onClaimMasterAdmin = { onResult ->
                viewModel.claimProjectAsMasterAdmin(onResult)
            },
            onSwitchTenant = { newConfig ->
                viewModel.switchTenant(context, newConfig)
            },
            onLogin = { email, password, onResult ->
                viewModel.loginWithEmail(email, password, onResult)
            },
            onRegister = { name, email, password, requestedRole, onResult ->
                viewModel.registerWithEmail(name, email, password, requestedRole, onResult)
            },
            onSendPasswordReset = { email, onResult ->
                viewModel.sendPasswordReset(email, onResult)
            },
            onResendVerification = { onResult ->
                viewModel.resendVerificationEmail(onResult)
            },
            onRefreshStatus = { onResult ->
                viewModel.refreshAuthStatus(onResult)
            },
            onLogout = {
                viewModel.logout()
            }
        )
        return
    }

    val userPermission = viewModel.getPermissionForUser(currentJury)
    val isJuryMember = userPermission.canViewJury
    val isAdmin = userPermission.canViewAdmin

    var currentDestination by rememberSaveable(currentJury?.id) {
        mutableStateOf(if (isJuryMember) CampDestination.SCORING else CampDestination.PROGRAM)
    }
    var juryExpanded by remember { mutableStateOf(true) }

    val bottomNavDestinations = remember(userPermission, isJuryMember, isAdmin) {
        if (isJuryMember) {
            val list = mutableListOf(CampDestination.SCORING, CampDestination.LEADERBOARD, CampDestination.PROGRAM)
            if (userPermission.canViewPatrols) {
                list.add(CampDestination.PATROLS)
            } else if (userPermission.canViewScoutDetailsAndAllergies || currentJury?.role?.contains("Kook", ignoreCase = true) == true) {
                list.add(CampDestination.KITCHEN)
            }
            list
        } else {
            val list = mutableListOf(CampDestination.PROGRAM)
            if (userPermission.canViewPatrols) {
                list.add(CampDestination.PATROLS)
            }
            if (userPermission.canViewScoutDetailsAndAllergies || currentJury?.role?.contains("Kook", ignoreCase = true) == true) {
                list.add(CampDestination.KITCHEN)
            }
            if (isAdmin) {
                list.add(CampDestination.USERS)
            }
            list
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val showSnackbar: (String, String?, (() -> Unit)?) -> Unit = { message, actionLabel, onAction ->
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onAction?.invoke()
            }
        }
    }

    val isOnlineState = remember { mutableStateOf(true) }
    DisposableEffect(context) {
        val connectivityManager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        val callback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                isOnlineState.value = true
            }
            override fun onLost(network: android.net.Network) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    val activeNetwork = connectivityManager?.activeNetwork
                    val caps = connectivityManager?.getNetworkCapabilities(activeNetwork)
                    isOnlineState.value = caps?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                }
            }
        }
        val request = android.net.NetworkRequest.Builder()
            .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            connectivityManager?.registerNetworkCallback(request, callback)
            val activeNetwork = connectivityManager?.activeNetwork
            val caps = connectivityManager?.getNetworkCapabilities(activeNetwork)
            isOnlineState.value = caps?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } catch (_: Exception) {}

        onDispose {
            try {
                connectivityManager?.unregisterNetworkCallback(callback)
            } catch (_: Exception) {}
        }
    }
    val isOnline by isOnlineState

    // Navigatiebeveiliging op basis van rechten
    if (currentDestination == CampDestination.USERS && !userPermission.canViewAdmin) {
        currentDestination = CampDestination.PROGRAM
    }
    if (currentDestination.juryOnly && !userPermission.canViewJury) {
        currentDestination = CampDestination.PROGRAM
    }
    if (currentDestination == CampDestination.PATROLS && !userPermission.canViewPatrols) {
        currentDestination = CampDestination.PROGRAM
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.gertiept_logo),
                                contentDescription = "GERTIE-PT Logo",
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "GERTIE-PT",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = activeTenantConfig.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Kamp Embleem Badge Card in Navigatiemenu Header
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!activeEdition?.badgeImageUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = activeEdition?.badgeImageUrl,
                                        contentDescription = "Kamp Embleem Badge",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.WorkspacePremium,
                                                contentDescription = "Kamp Embleem Badge",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = activeEdition?.displayTitle ?: "RSW 2027",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )

                                }
                            }
                        }

                        // Gebruikersprofiel Kaart in Navigatiemenu Header
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(currentJury?.avatarColorHex ?: 0xFF2E7D32)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentJury?.name?.take(1)?.uppercase() ?: "J",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = currentJury?.name ?: "Gebruiker",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isAdmin)
                                            "${currentJury?.role} (Beheerder)"
                                        else
                                            currentJury?.role ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // 1. JURY (Alleen zichtbaar als ingelogde persoon een jurylid is)
                        if (isJuryMember) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { juryExpanded = !juryExpanded }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Gavel,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Jury",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Icon(
                                    imageVector = if (juryExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Klap jury in of uit",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            AnimatedVisibility(visible = juryExpanded) {
                                Column(modifier = Modifier.padding(start = 8.dp)) {
                                    NavigationDrawerItem(
                                        label = { Text(CampDestination.SCORING.label) },
                                        icon = { Icon(CampDestination.SCORING.icon, contentDescription = null) },
                                        selected = currentDestination == CampDestination.SCORING,
                                        onClick = {
                                            currentDestination = CampDestination.SCORING
                                            scope.launch { drawerState.close() }
                                        }
                                    )

                                    NavigationDrawerItem(
                                        label = { Text(CampDestination.LEADERBOARD.label) },
                                        icon = { Icon(CampDestination.LEADERBOARD.icon, contentDescription = null) },
                                        selected = currentDestination == CampDestination.LEADERBOARD,
                                        onClick = {
                                            currentDestination = CampDestination.LEADERBOARD
                                            scope.launch { drawerState.close() }
                                        }
                                    )

                                    NavigationDrawerItem(
                                        label = { Text(CampDestination.KEY.label) },
                                        icon = { Icon(CampDestination.KEY.icon, contentDescription = null) },
                                        selected = currentDestination == CampDestination.KEY,
                                        onClick = {
                                            currentDestination = CampDestination.KEY
                                            scope.launch { drawerState.close() }
                                        }
                                    )

                                    NavigationDrawerItem(
                                        label = { Text(CampDestination.ASPECTS.label) },
                                        icon = { Icon(CampDestination.ASPECTS.icon, contentDescription = null) },
                                        selected = currentDestination == CampDestination.ASPECTS,
                                        onClick = {
                                            currentDestination = CampDestination.ASPECTS
                                            scope.launch { drawerState.close() }
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // 2. PROGRAMMA
                        NavigationDrawerItem(
                            label = { Text(CampDestination.PROGRAM.label) },
                            icon = { Icon(CampDestination.PROGRAM.icon, contentDescription = null) },
                            selected = currentDestination == CampDestination.PROGRAM,
                            onClick = {
                                currentDestination = CampDestination.PROGRAM
                                scope.launch { drawerState.close() }
                            }
                        )

                        // 3. PAROBA'S (Alleen zichtbaar als de rol toegang heeft tot PaRoBa's)
                        if (userPermission.canViewPatrols) {
                            NavigationDrawerItem(
                                label = { Text(CampDestination.PATROLS.label) },
                                icon = { Icon(CampDestination.PATROLS.icon, contentDescription = null) },
                                selected = currentDestination == CampDestination.PATROLS,
                                onClick = {
                                    currentDestination = CampDestination.PATROLS
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }

                        // 4. KOOKSTAF OVERZICHT
                        if (userPermission.canViewScoutDetailsAndAllergies || currentJury?.role?.contains("Kook", ignoreCase = true) == true) {
                            NavigationDrawerItem(
                                label = { Text(CampDestination.KITCHEN.label) },
                                icon = { Icon(CampDestination.KITCHEN.icon, contentDescription = null) },
                                selected = currentDestination == CampDestination.KITCHEN,
                                onClick = {
                                    currentDestination = CampDestination.KITCHEN
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }

                        // 5. BEHEER (Alleen zichtbaar als de rol beheerderstoegang heeft)
                        if (userPermission.canViewAdmin) {
                            Spacer(modifier = Modifier.height(8.dp))
                            NavigationDrawerItem(
                                label = { Text(CampDestination.USERS.label) },
                                icon = { Icon(CampDestination.USERS.icon, contentDescription = null) },
                                selected = currentDestination == CampDestination.USERS,
                                onClick = {
                                    currentDestination = CampDestination.USERS
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // VERSIE & BUILD DATUM WEERGAVE BOVEN UITLOGKNOP
                    val (appVersion, buildDate) = remember { getAppVersionAndBuildDate(context) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "GERTIE-PT v$appVersion",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Build: $buildDate",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // UITLOGGEN ONDERAAN IN HET MENU
                    NavigationDrawerItem(
                        label = { Text("Uitloggen (${currentJury?.name})", fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Uitloggen",
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.logout()
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                            unselectedTextColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open navigatiemenu"
                            )
                        }
                    },
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentDestination.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeEdition?.displayTitle ?: activeTenantConfig.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        if (isOnline) {
                            IconButton(onClick = {
                                showSnackbar("Verbonden — synchroniseert automatisch met cloud.", null, null)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = "Online",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .clickable {
                                        showSnackbar("Geen internet — scores worden lokaal opgeslagen en automatisch gesynct zodra je weer bereik hebt.", null, null)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = "Offline",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Offline",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    bottomNavDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination == destination,
                            onClick = { currentDestination = destination },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label, maxLines = 1) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (latestProgramReminder != null) {
                    val (remProgram, remMinutes) = latestProgramReminder!!
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "⏰ DRAAIBOEK HERINNERING (over $remMinutes min)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${remProgram.title} (Start: ${remProgram.startTime}${if (remProgram.location.isNotBlank()) " @ ${remProgram.location}" else ""})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            IconButton(onClick = { latestProgramReminder = null }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Sluiten",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                if (latestAuditNotification != null && (isAdmin || currentJury?.role?.contains("Organisatie", ignoreCase = true) == true)) {
                    val notif = latestAuditNotification!!
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "⚠️ SCORE HERZIEN (na >= 15 min)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = "${notif.judgeName} wijzigde '${notif.aspectName}' voor ${notif.patrolTitle}: van ${notif.oldPoints} ➔ ${notif.newPoints} pt.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = "1e opslag: ${notif.displayTimeFirst} • Nieuw: ${notif.displayTimeNew}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.clearLatestAuditNotification() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Sluiten",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (currentDestination) {
                    CampDestination.PROGRAM -> {
                        ProgramScreen(
                            programs = programs,
                            userRole = currentJury?.role,
                            onProgramSelected = { _ ->
                                // Actie bij selectie
                            }
                        )
                    }

                    CampDestination.SCORING -> {
                        ScoringScreen(
                            currentJury = currentJury,
                            patrols = patrols,
                            aspects = aspects,
                            getScore = { patrolId, aspectId ->
                                viewModel.getScoreFor(patrolId, aspectId)
                            },
                            onSubmitScore = { patrolId, aspectId, points, notes ->
                                viewModel.submitScore(patrolId, aspectId, points, notes)
                            },
                            onSubmitMomentScores = { patrolId, juryMoment, momentMap ->
                                viewModel.submitMomentScores(patrolId, juryMoment, momentMap)
                            },
                            onShowMessage = showSnackbar
                        )
                    }

                    CampDestination.LEADERBOARD -> {
                        LeaderboardScreen(
                            patrols = patrols,
                            aspects = aspects,
                            scores = scores,
                            categoryWeights = categoryWeights,
                            calculatedSummary = calculatedSummary,
                            isCalculating = isCalculatingScores,
                            isLeaderboardVisible = isLeaderboardVisible,
                            userIsAdmin = isAdmin,
                            onRecalculateScores = { viewModel.recalculateAllTotalScores() },
                            getPatrolTotalScore = { viewModel.getWeightedTotalScoreFor(it) }
                        )
                    }

                    CampDestination.KEY -> {
                        SleutelScreen(
                            aspects = aspects,
                            categoryWeights = categoryWeights,
                            isAdmin = isAdmin,
                            calculatedSummary = calculatedSummary,
                            isCalculating = isCalculatingScores,
                            onVerifyPassword = { password, onResult ->
                                viewModel.verifyCurrentPassword(password, onResult)
                            },
                            onSaveCategoryWeights = { viewModel.updateAllCategoryWeights(it) },
                            onResetCategoryWeights = { viewModel.resetCategoryWeightsToDefault() },
                            onRecalculateScores = { viewModel.recalculateAllTotalScores() }
                        )
                    }

                    CampDestination.PATROLS -> {
                        PatrolsScreen(
                            patrols = patrols,
                            subcamps = subcamps,
                            canViewScoutDetailsAndAllergies = userPermission.canViewScoutDetailsAndAllergies,
                            canViewMedicalNotes = userPermission.canViewMedicalNotes,
                            canManagePatrols = isAdmin,
                            activeEditionName = activeEdition?.displayTitle ?: "RSW 2027",
                            onAddPatrol = { viewModel.addPatrol(it) },
                            onUpdatePatrol = { viewModel.updatePatrol(it) },
                            onRemovePatrol = { viewModel.removePatrol(it) },
                            onImportCsv = { viewModel.importPatrolsFromCsv(it) },
                            onResetToDefaults = { viewModel.resetPatrolsToDefault() },
                            getPatrolScore = { viewModel.getTotalScoreFor(it) }
                        )
                    }

                    CampDestination.KITCHEN -> {
                        KitchenScreen(
                            patrols = patrols,
                            subcamps = subcamps
                        )
                    }

                    CampDestination.ASPECTS -> {
                        AspectsScreen(
                            aspects = aspects,
                            activeEditionName = activeEdition?.displayTitle ?: "RSW 2027",
                            onAddAspect = { viewModel.addAspect(it) },
                            onRemoveAspect = { viewModel.removeAspect(it) },
                            onImportCsv = { viewModel.importAspectsFromCsv(it) },
                            onResetToDefaults = { viewModel.resetAspectsToDefault() }
                        )
                    }

                    CampDestination.USERS -> {
                        val activeTenantConfig by viewModel.activeTenantConfig.collectAsState()
                        val masterAdminUids by viewModel.masterAdminUids.collectAsState()
                        UsersAdminScreen(
                            currentUserId = currentJury!!.id,
                            masterAdminUids = masterAdminUids,
                            activeTenantConfig = activeTenantConfig,
                            users = users,
                            subcamps = subcamps,
                            patrols = patrols,
                            aspects = aspects,
                            scores = scores,
                            programs = programs,
                            rolePermissions = rolePermissions,
                            campEditions = campEditions,
                            activeEditionId = activeEditionId,
                            onSelectCampEdition = { viewModel.selectCampEdition(it) },
                            onAddCampEdition = { y, n, s, e, b -> viewModel.addCampEdition(y, n, s, e, b) },
                            onUpdateCampEdition = { viewModel.updateCampEdition(it) },
                            onDeleteCampEdition = { viewModel.deleteCampEdition(it) },
                            onAddUser = { name, email, role, isAdm, isJury, onResult ->
                                viewModel.createUserAccountAsAdmin(context, name, email, role, isAdm, isJury, onResult)
                            },
                            onUpdateUser = { viewModel.updateUser(it) },
                            onApproveUser = { user, approved -> viewModel.approveUser(user, approved) },
                            onRefreshUsers = { viewModel.refreshUsers() },
                            onSendPasswordReset = { email, onResult ->
                                viewModel.sendPasswordReset(email, onResult)
                            },
                            onVerifyPassword = { password, onResult ->
                                viewModel.verifyCurrentPassword(password, onResult)
                            },
                            onDeleteUser = { viewModel.deleteUser(it) },
                            onAddSubcamp = { name, color -> viewModel.addSubcamp(name, color) },
                            onUpdateSubcamp = { viewModel.updateSubcamp(it) },
                            onDeleteSubcamp = { viewModel.deleteSubcamp(it) },
                            onImportProgramCsv = { viewModel.importProgramFromCsv(it) },
                            onImportPatrolsCsv = { viewModel.importPatrolsFromCsv(it) },
                            onImportAspectsCsv = { viewModel.importAspectsFromCsv(it) },
                            onImportCategoryWeightsCsv = { viewModel.importCategoryWeightsFromCsv(it) },
                            categoryWeights = categoryWeights,
                            onAddProgram = { viewModel.addProgram(it) },
                            onUpdateProgram = { viewModel.updateProgram(it) },
                            onDeleteProgram = { viewModel.deleteProgram(it) },
                            onClearAllPrograms = { viewModel.clearAllPrograms() },
                            onUpdateRolePermission = { viewModel.updateRolePermission(it) },
                            auditLogs = auditLogs,
                            auditNotificationsEnabled = auditNotificationsEnabled,
                            auditLoggingEnabled = auditLoggingEnabled,
                            firestoreReadsCount = firestoreReadsCount,
                            firestoreWritesCount = firestoreWritesCount,
                            allDeviceStats = allDeviceStats,
                            isLeaderboardVisible = isLeaderboardVisible,
                            onToggleLeaderboardVisibility = { viewModel.toggleLeaderboardVisibility(it) },
                            onRefreshFirestoreCounters = { viewModel.refreshFirestoreCounters() },
                            onToggleAuditNotifications = { viewModel.toggleAuditNotifications(it) },
                            onToggleAuditLogging = { viewModel.toggleAuditLogging(it) },
                            onClearAuditLogs = { viewModel.clearAuditLogs() },
                            onRefreshAuditLogs = { viewModel.refreshAuditLogs() }
                        )
                    }
                }
            }
        }
    }
}
}

@Preview(showBackground = true)
@Composable
fun GertieAppPreview() {
    GertieTheme {
        GertieApp()
    }
}

fun calculateProgramDiffMinutes(dateStr: String, timeStr: String, now: Calendar): Long? {
    if (timeStr.isBlank()) return null
    val cleanTime = timeStr.trim()
    val cleanDate = dateStr.trim()

    val timeMatch = Regex("(\\d{1,2}):(\\d{2})").find(cleanTime) ?: return null
    val hour = timeMatch.groupValues[1].toIntOrNull() ?: return null
    val minute = timeMatch.groupValues[2].toIntOrNull() ?: return null

    if (cleanDate.isBlank()) {
        return null // Geen datum = geen notificatie (voorkomt valse meldingen op andere dagen)
    }

    // 1. YYYY-MM-DD of YYYY/MM/DD
    val yyyyMmDd = Regex("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})").find(cleanDate)
    if (yyyyMmDd != null) {
        val (y, m, d) = yyyyMmDd.destructured
        val progCal = Calendar.getInstance().apply {
            set(y.toInt(), m.toInt() - 1, d.toInt(), hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMs = progCal.timeInMillis - now.timeInMillis
        return diffMs / (1000 * 60)
    }

    // 2. DD-MM-YYYY of DD/MM/YYYY
    val ddMmYyyy = Regex("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{4})").find(cleanDate)
    if (ddMmYyyy != null) {
        val (d, m, y) = ddMmYyyy.destructured
        val progCal = Calendar.getInstance().apply {
            set(y.toInt(), m.toInt() - 1, d.toInt(), hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMs = progCal.timeInMillis - now.timeInMillis
        return diffMs / (1000 * 60)
    }

    // 3. Nederlandse tekst datums (bijv. "Vrijdag 10 april 2026", "10 april", "Zaterdag 11 april")
    val monthNames = mapOf(
        "januari" to 0, "jan" to 0,
        "februari" to 1, "feb" to 1,
        "maart" to 2, "mrt" to 2,
        "april" to 3, "apr" to 3,
        "mei" to 4,
        "juni" to 5, "jun" to 5,
        "juli" to 6, "jul" to 6,
        "augustus" to 7, "aug" to 7,
        "september" to 8, "sep" to 8, "sept" to 8,
        "oktober" to 9, "okt" to 9,
        "november" to 10, "nov" to 10,
        "december" to 11, "dec" to 11
    )

    val cleanLower = cleanDate.lowercase()
    val dayMatch = Regex("(\\d{1,2})\\s+([a-z]+)(\\s+(\\d{4}))?").find(cleanLower)
    if (dayMatch != null) {
        val dayNum = dayMatch.groupValues[1].toIntOrNull()
        val monthStr = dayMatch.groupValues[2]
        val yearStr = dayMatch.groupValues[4]
        val monthNum = monthNames[monthStr]

        if (dayNum != null && monthNum != null) {
            val yearNum = yearStr.toIntOrNull() ?: now.get(Calendar.YEAR)
            val progCal = Calendar.getInstance().apply {
                set(yearNum, monthNum, dayNum, hour, minute, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffMs = progCal.timeInMillis - now.timeInMillis
            return diffMs / (1000 * 60)
        }
    }

    // 4. Dagkaart (bijv. "Zondag", "Vrijdag", "Zaterdag")
    val dayOfWeekMap = mapOf(
        "zondag" to Calendar.SUNDAY, "zo" to Calendar.SUNDAY,
        "maandag" to Calendar.MONDAY, "ma" to Calendar.MONDAY,
        "dinsdag" to Calendar.TUESDAY, "di" to Calendar.TUESDAY,
        "woensdag" to Calendar.WEDNESDAY, "wo" to Calendar.WEDNESDAY,
        "donderdag" to Calendar.THURSDAY, "do" to Calendar.THURSDAY,
        "vrijdag" to Calendar.FRIDAY, "vr" to Calendar.FRIDAY,
        "zaterdag" to Calendar.SATURDAY, "za" to Calendar.SATURDAY
    )

    for ((dayName, dayEnum) in dayOfWeekMap) {
        if (cleanLower.contains(dayName)) {
            val progCal = now.clone() as Calendar
            progCal.set(Calendar.HOUR_OF_DAY, hour)
            progCal.set(Calendar.MINUTE, minute)
            progCal.set(Calendar.SECOND, 0)
            progCal.set(Calendar.MILLISECOND, 0)

            while (progCal.get(Calendar.DAY_OF_WEEK) != dayEnum) {
                progCal.add(Calendar.DAY_OF_YEAR, 1)
            }
            val diffMs = progCal.timeInMillis - now.timeInMillis
            return diffMs / (1000 * 60)
        }
    }

    return null
}

fun getAppVersionAndBuildDate(context: android.content.Context): Pair<String, String> {
    val versionName = try {
        com.scoutingnvf.gertiept.BuildConfig.VERSION_NAME
    } catch (_: Exception) {
        "1.0"
    }

    val buildTime = try {
        com.scoutingnvf.gertiept.BuildConfig.BUILD_TIME
    } catch (_: Exception) {
        try {
            val appInfo = context.packageManager.getApplicationInfo(context.packageName, 0)
            val lastModified = java.io.File(appInfo.sourceDir).lastModified()
            SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(java.util.Date(lastModified))
        } catch (_: Exception) {
            "11-04-2026 12:00"
        }
    }

    return versionName to buildTime
}
