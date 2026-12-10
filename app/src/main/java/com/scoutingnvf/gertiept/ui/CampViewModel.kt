package com.scoutingnvf.gertiept.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.QuerySnapshot
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.AspectsBundle
import com.scoutingnvf.gertiept.model.CalculatedSummary
import com.scoutingnvf.gertiept.model.CampEdition
import com.scoutingnvf.gertiept.model.CategoryWeight
import com.scoutingnvf.gertiept.model.DeviceStats
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.PatrolMomentScore
import com.scoutingnvf.gertiept.model.PatrolsBundle
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.ProgramsBundle
import com.scoutingnvf.gertiept.model.RolePermission
import com.scoutingnvf.gertiept.model.ScoreAuditLog
import com.scoutingnvf.gertiept.model.ScoreEntry
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.Subcamp
import com.scoutingnvf.gertiept.model.SubcampsBundle
import com.scoutingnvf.gertiept.model.WeightsBundle
import com.scoutingnvf.gertiept.model.getTeamColorHex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.math.roundToInt

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object SignedOut : AuthUiState
    data class NeedsEmailVerification(val email: String) : AuthUiState
    data class PendingApproval(val user: JuryMember) : AuthUiState
    data class Authenticated(val user: JuryMember) : AuthUiState
}

class CampViewModel : ViewModel() {

    private lateinit var activeApp: FirebaseApp
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var prefs: SharedPreferences? = null
    private var userSelectedEditionId: String? = null

    private val _activeTenantConfig = MutableStateFlow(com.scoutingnvf.gertiept.data.FirebaseTenantConfig.default())
    val activeTenantConfig: StateFlow<com.scoutingnvf.gertiept.data.FirebaseTenantConfig> = _activeTenantConfig.asStateFlow()

    private val _masterAdminUids = MutableStateFlow<Set<String>>(emptySet())
    val masterAdminUids: StateFlow<Set<String>> = _masterAdminUids.asStateFlow()

    private val _canClaimAsMasterAdmin = MutableStateFlow(false)
    val canClaimAsMasterAdmin: StateFlow<Boolean> = _canClaimAsMasterAdmin.asStateFlow()

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Loading)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    // Geregistreerde gebruikers (alleen voor admins gevuld)
    private val _users = MutableStateFlow<List<JuryMember>>(emptyList())
    val users: StateFlow<List<JuryMember>> = _users.asStateFlow()

    // Huidig ingelogde medewerker
    private val _currentJuryMember = MutableStateFlow<JuryMember?>(null)
    val currentJuryMember: StateFlow<JuryMember?> = _currentJuryMember.asStateFlow()

    // Rechten per medewerkersrol
    private val _rolePermissions = MutableStateFlow<List<RolePermission>>(SampleData.defaultRolePermissions)
    val rolePermissions: StateFlow<List<RolePermission>> = _rolePermissions.asStateFlow()

    // Kamp-Edities
    private val _campEditions = MutableStateFlow<List<CampEdition>>(emptyList())
    val campEditions: StateFlow<List<CampEdition>> = _campEditions.asStateFlow()

    private val _activeEditionId = MutableStateFlow<String>("")
    val activeEditionId: StateFlow<String> = _activeEditionId.asStateFlow()

    // Actieve kamp-data stateflows
    private val _subcamps = MutableStateFlow<List<Subcamp>>(emptyList())
    val subcamps: StateFlow<List<Subcamp>> = _subcamps.asStateFlow()

    private val _aspects = MutableStateFlow<List<ScoringAspect>>(emptyList())
    val aspects: StateFlow<List<ScoringAspect>> = _aspects.asStateFlow()

    private val _programs = MutableStateFlow<List<Program>>(emptyList())
    val programs: StateFlow<List<Program>> = _programs.asStateFlow()

    private val _patrols = MutableStateFlow<List<Patrol>>(emptyList())
    val patrols: StateFlow<List<Patrol>> = _patrols.asStateFlow()

    private val _scores = MutableStateFlow<List<ScoreEntry>>(emptyList())
    val scores: StateFlow<List<ScoreEntry>> = _scores.asStateFlow()

    private val _categoryWeights = MutableStateFlow<List<CategoryWeight>>(emptyList())
    val categoryWeights: StateFlow<List<CategoryWeight>> = _categoryWeights.asStateFlow()

    // Audit Logboek & Notificaties voor score-wijzigingen na >= 15 minuten
    private val _scoreAuditLogs = MutableStateFlow<List<ScoreAuditLog>>(emptyList())
    val scoreAuditLogs: StateFlow<List<ScoreAuditLog>> = _scoreAuditLogs.asStateFlow()

    private val _auditNotificationsEnabled = MutableStateFlow<Boolean>(true)
    val auditNotificationsEnabled: StateFlow<Boolean> = _auditNotificationsEnabled.asStateFlow()

    private val _auditLoggingEnabled = MutableStateFlow<Boolean>(true)
    val auditLoggingEnabled: StateFlow<Boolean> = _auditLoggingEnabled.asStateFlow()

    private val _latestAuditNotification = MutableStateFlow<ScoreAuditLog?>(null)
    val latestAuditNotification: StateFlow<ScoreAuditLog?> = _latestAuditNotification.asStateFlow()

    // Berekende totaalscores & Tijdstempel van laatste herberekening
    private val _calculatedSummary = MutableStateFlow<CalculatedSummary>(CalculatedSummary())
    val calculatedSummary: StateFlow<CalculatedSummary> = _calculatedSummary.asStateFlow()

    private val _isCalculatingScores = MutableStateFlow<Boolean>(false)
    val isCalculatingScores: StateFlow<Boolean> = _isCalculatingScores.asStateFlow()

    val isLeaderboardVisible: StateFlow<Boolean> = _campEditions.map { list ->
        val active = list.find { it.id == _activeEditionId.value } ?: list.firstOrNull()
        active?.isLeaderboardVisible ?: false
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun toggleLeaderboardVisibility(visible: Boolean) {
        val currentId = _activeEditionId.value
        if (currentId.isBlank()) return

        _campEditions.update { list ->
            list.map { edition ->
                if (edition.id == currentId) {
                    edition.copy(isLeaderboardVisible = visible)
                } else {
                    edition
                }
            }
        }

        try {
            db.collection("editions").document(currentId).update("isLeaderboardVisible", visible)
            incrementWrites(1)
        } catch (_: Exception) {}
    }

    // Firebase Request Tellers (Reads & Writes)
    private val _firestoreReadsCount = MutableStateFlow<Long>(0L)
    val firestoreReadsCount: StateFlow<Long> = _firestoreReadsCount.asStateFlow()

    private val _firestoreWritesCount = MutableStateFlow<Long>(0L)
    val firestoreWritesCount: StateFlow<Long> = _firestoreWritesCount.asStateFlow()

    // Centraal Totaal over alle toestellen op het kamp
    private val _allDeviceStats = MutableStateFlow<List<DeviceStats>>(emptyList())
    val allDeviceStats: StateFlow<List<DeviceStats>> = _allDeviceStats.asStateFlow()

    private var lastSyncDeviceStatsTime = 0L
    private var lastSyncedReads = -1L
    private var lastSyncedWrites = -1L

    fun getDeviceId(): String {
        var id = prefs?.getString("device_id", null)
        if (id.isNullOrBlank()) {
            id = java.util.UUID.randomUUID().toString()
            prefs?.edit()?.putString("device_id", id)?.apply()
        }
        return id
    }

    private fun syncDeviceStatsToFirestore(force: Boolean = false) {
        val now = System.currentTimeMillis()
        val currentReads = _firestoreReadsCount.value
        val currentWrites = _firestoreWritesCount.value
        if (!force && currentReads == lastSyncedReads && currentWrites == lastSyncedWrites) return
        if (!force && now - lastSyncDeviceStatsTime < 180000L) return

        val edId = _activeEditionId.value
        val user = _currentJuryMember.value
        if (edId.isBlank() || user == null || !user.approved) return

        lastSyncDeviceStatsTime = now
        lastSyncedReads = currentReads
        lastSyncedWrites = currentWrites

        val name = user.name.ifBlank { "Toestel" }
        val role = user.role
        val deviceName = if (role.isNotBlank()) "$name ($role)" else name

        val stats = DeviceStats(
            id = getDeviceId(),
            deviceName = deviceName,
            readsCount = currentReads,
            writesCount = currentWrites,
            lastUpdatedTimestamp = now
        )

        try {
            db.collection("editions").document(edId)
                .collection("deviceStats").document(getDeviceId())
                .set(stats)
        } catch (_: Exception) {}
    }

    fun refreshFirestoreCounters() {
        val edId = _activeEditionId.value
        val user = _currentJuryMember.value
        if (edId.isBlank() || !getPermissionForUser(user).canViewAdmin) return
        try {
            db.collection("editions").document(edId)
                .collection("deviceStats")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null) {
                        if (!snapshot.metadata.isFromCache) {
                            incrementReads(maxOf(1, snapshot.size()))
                        }
                        val list = snapshot.toObjects(DeviceStats::class.java)
                        _allDeviceStats.value = list
                    }
                }
        } catch (_: Exception) {}
    }

    fun refreshAuditLogs() {
        val edId = _activeEditionId.value
        val user = _currentJuryMember.value
        if (edId.isBlank() || !getPermissionForUser(user).canViewAdmin) return
        try {
            db.collection("editions").document(edId)
                .collection("auditLogs")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null) {
                        if (!snapshot.metadata.isFromCache) {
                            incrementReads(maxOf(1, snapshot.size()))
                        }
                        val list = snapshot.toObjects(ScoreAuditLog::class.java)
                        _scoreAuditLogs.value = list.sortedByDescending { it.newSavedTimestamp }
                    }
                }
        } catch (_: Exception) {}
    }

    fun checkAndResetDailyCounters() {
        val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val projectId = _activeTenantConfig.value.projectId
        val lastSavedDate = prefs?.getString("${projectId}_firestore_counters_date", "")

        if (lastSavedDate != todayDateStr) {
            _firestoreReadsCount.value = 0L
            _firestoreWritesCount.value = 0L
            lastSyncedReads = 0L
            lastSyncedWrites = 0L
            prefs?.edit()?.apply {
                putString("${projectId}_firestore_counters_date", todayDateStr)
                putLong("${projectId}_firestore_reads_count", 0L)
                putLong("${projectId}_firestore_writes_count", 0L)
                apply()
            }
        }
    }

    fun resetFirestoreCounters() {
        val projectId = _activeTenantConfig.value.projectId
        _firestoreReadsCount.value = 0L
        _firestoreWritesCount.value = 0L
        lastSyncedReads = 0L
        lastSyncedWrites = 0L
        prefs?.edit()?.putLong("${projectId}_firestore_reads_count", 0L)?.putLong("${projectId}_firestore_writes_count", 0L)?.apply()

        val edId = _activeEditionId.value
        val user = _currentJuryMember.value
        if (edId.isNotBlank() && user?.isAdmin == true) {
            try {
                val statsRef = db.collection("editions").document(edId).collection("deviceStats")
                statsRef.get().addOnSuccessListener { snapshot ->
                    if (snapshot != null) {
                        val batch = db.batch()
                        val now = System.currentTimeMillis()
                        snapshot.documents.forEach { doc ->
                            batch.update(doc.reference, mapOf(
                                "readsCount" to 0L,
                                "writesCount" to 0L,
                                "lastUpdatedTimestamp" to now
                            ))
                        }
                        batch.commit().addOnSuccessListener {
                            _allDeviceStats.value = _allDeviceStats.value.map {
                                it.copy(readsCount = 0L, writesCount = 0L, lastUpdatedTimestamp = now)
                            }
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun incrementReads(count: Int) {
        if (count <= 0) return
        val projectId = _activeTenantConfig.value.projectId
        _firestoreReadsCount.update { current ->
            val updated = current + count
            prefs?.edit()?.putLong("${projectId}_firestore_reads_count", updated)?.apply()
            updated
        }
        syncDeviceStatsToFirestore()
    }

    private fun incrementWrites(count: Int = 1) {
        if (count <= 0) return
        val projectId = _activeTenantConfig.value.projectId
        _firestoreWritesCount.update { current ->
            val updated = current + count
            prefs?.edit()?.putLong("${projectId}_firestore_writes_count", updated)?.apply()
            updated
        }
        syncDeviceStatsToFirestore()
    }

    private fun processSnapshotReads(snapshot: QuerySnapshot?) {
        if (snapshot == null) return
        // Als data uit de LOKALE CACHE op de telefoon komt, kost dit 0 SERVER READS!
        if (snapshot.metadata.isFromCache) return

        // Telt uitsluitend echte downloads van de Firebase-server
        val serverChangesCount = snapshot.documentChanges.count {
            it.type != com.google.firebase.firestore.DocumentChange.Type.REMOVED
        }
        if (serverChangesCount > 0) {
            incrementReads(serverChangesCount)
        }
    }

    private var activeEditionListeners = mutableListOf<ListenerRegistration>()
    private var globalListeners = mutableListOf<ListenerRegistration>()
    private var currentUserDocListener: ListenerRegistration? = null
    private var realtimeSyncStartedForAdmin: Boolean? = null
    private var hasReceivedEditionsSnapshot = false
    private var hasReceivedActiveEditionConfig = false
    private var globalConfiguredEditionId: String? = null
    private var lastSubcollectionPermissionKey: String? = null

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        handleFirebaseUser(firebaseAuth.currentUser)
    }

    init {
        // Init happens in bindToActiveTenant
    }

    fun bindToActiveTenant(context: Context) {
        try { auth.removeAuthStateListener(authStateListener) } catch (_: Exception) {}
        
        val config = com.scoutingnvf.gertiept.data.FirebaseTenantManager.getActiveConfig(context)
        _activeTenantConfig.value = config
        
        activeApp = com.scoutingnvf.gertiept.data.FirebaseTenantManager.getActiveApp(context)
        auth = com.scoutingnvf.gertiept.data.FirebaseTenantManager.getAuth(context)
        db = com.scoutingnvf.gertiept.data.FirebaseTenantManager.getFirestore(context)
        
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
            db.firestoreSettings = settings
        } catch (_: Exception) {
            // Instellingen reeds geconfigureerd
        }

        try {
            auth.addAuthStateListener(authStateListener)
        } catch (_: Exception) {
            _authUiState.value = AuthUiState.SignedOut
        }
    }

    fun initSessionPersistence(context: Context) {
        bindToActiveTenant(context)
        
        prefs = context.getSharedPreferences("gertie_session", Context.MODE_PRIVATE)
        // Verwijder verouderde sessiesleutels uit SharedPreferences (voorkomt lokale privilege-escalatie)
        prefs?.edit()?.apply {
            remove("logged_in_user_id")
            remove("logged_in_user_name")
            remove("logged_in_user_role")
            remove("logged_in_user_is_admin")
            apply()
        }

        val projectId = _activeTenantConfig.value.projectId
        val savedEditionId = prefs?.getString("${projectId}_active_edition_id", null)
        if (!savedEditionId.isNullOrBlank()) {
            userSelectedEditionId = savedEditionId
            _activeEditionId.value = savedEditionId
        }

        _auditNotificationsEnabled.value = prefs?.getBoolean("${projectId}_audit_notifications_enabled", true) ?: true
        _auditLoggingEnabled.value = prefs?.getBoolean("${projectId}_audit_logging_enabled", true) ?: true

        checkAndResetDailyCounters()
        _firestoreReadsCount.value = prefs?.getLong("${projectId}_firestore_reads_count", 0L) ?: 0L
        _firestoreWritesCount.value = prefs?.getLong("${projectId}_firestore_writes_count", 0L) ?: 0L
    }

    private fun clearAllDataAndListeners() {
        currentUserDocListener?.remove()
        currentUserDocListener = null

        globalListeners.forEach { it.remove() }
        globalListeners.clear()
        realtimeSyncStartedForAdmin = null
        hasReceivedEditionsSnapshot = false
        hasReceivedActiveEditionConfig = false
        globalConfiguredEditionId = null

        activeEditionListeners.forEach { it.remove() }
        activeEditionListeners.clear()
        lastSubcollectionEditionId = null
        lastSubcollectionUserId = null
        lastSubcollectionPermissionKey = null

        _currentJuryMember.value = null
        _activeEditionId.value = ""
        userSelectedEditionId = null
        _masterAdminUids.value = emptySet()
        _canClaimAsMasterAdmin.value = false
        _users.value = emptyList()
        _campEditions.value = emptyList()
        _subcamps.value = emptyList()
        _aspects.value = emptyList()
        _programs.value = emptyList()
        _patrols.value = emptyList()
        _scores.value = emptyList()
        _categoryWeights.value = emptyList()
        _scoreAuditLogs.value = emptyList()
        _allDeviceStats.value = emptyList()
        _calculatedSummary.value = CalculatedSummary()
    }

    private fun handleFirebaseUser(firebaseUser: FirebaseUser?) {
        if (firebaseUser == null) {
            clearAllDataAndListeners()
            _authUiState.value = AuthUiState.SignedOut
            _canClaimAsMasterAdmin.value = false
            _masterAdminUids.value = emptySet()
            return
        }

        val email = firebaseUser.email?.trim().orEmpty()

        if (!firebaseUser.isEmailVerified) {
            clearEditionAndGlobalListenersOnly()
            _authUiState.value = AuthUiState.NeedsEmailVerification(email)
            return
        }

        // Lees eigenaar (master-admin) document in systemConfig/owner
        db.collection("systemConfig").document("owner").get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    // Er is nog geen eigenaar, geef de eerste geverifieerde gebruiker de kans
                    _masterAdminUids.value = emptySet()
                    _canClaimAsMasterAdmin.value = true
                } else {
                    _canClaimAsMasterAdmin.value = false
                    val uids = doc.get("masterAdminUids") as? List<String> ?: emptyList()
                    _masterAdminUids.value = uids.toSet()
                }
                
                attachUserProfileListener(firebaseUser)
            }
            .addOnFailureListener {
                // Kon systemConfig/owner niet lezen, val terug naar profiel (offline cache/rules restrictie)
                attachUserProfileListener(firebaseUser)
            }
    }

    private fun clearEditionAndGlobalListenersOnly() {
        globalListeners.forEach { it.remove() }
        globalListeners.clear()
        realtimeSyncStartedForAdmin = null
        hasReceivedEditionsSnapshot = false
        hasReceivedActiveEditionConfig = false
        globalConfiguredEditionId = null

        activeEditionListeners.forEach { it.remove() }
        activeEditionListeners.clear()
        lastSubcollectionEditionId = null
        lastSubcollectionUserId = null
        lastSubcollectionPermissionKey = null
    }

    private fun attachUserProfileListener(firebaseUser: FirebaseUser) {
        currentUserDocListener?.remove()
        val uid = firebaseUser.uid
        val email = firebaseUser.email?.trim().orEmpty()

        currentUserDocListener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                val isMasterAdmin = uid in _masterAdminUids.value
                
                if (error != null) {
                    if (!firebaseUser.isEmailVerified) {
                        _authUiState.value = AuthUiState.NeedsEmailVerification(email)
                    } else {
                        val fallbackProfile = JuryMember(
                            id = uid,
                            name = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@"),
                            email = email,
                            role = if (isMasterAdmin) "OrganisatieTeam" else "Handjes",
                            isAdmin = isMasterAdmin,
                            isJury = isMasterAdmin,
                            approved = isMasterAdmin,
                            avatarColorHex = getTeamColorHex(if (isMasterAdmin) "OrganisatieTeam" else "Handjes")
                        )
                        if (isMasterAdmin) {
                            _currentJuryMember.value = fallbackProfile
                            _authUiState.value = AuthUiState.Authenticated(fallbackProfile)
                            startRealtimeSync(isAdmin = true)
                            if (hasReceivedEditionsSnapshot && hasReceivedActiveEditionConfig && _activeEditionId.value.isNotBlank()) {
                                listenToActiveEditionSubcollections(_activeEditionId.value)
                            }
                        } else {
                            _authUiState.value = AuthUiState.PendingApproval(fallbackProfile)
                        }
                    }
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.metadata.isFromCache) {
                    incrementReads(1)
                }

                if (snapshot == null || !snapshot.exists()) {
                    if (!firebaseUser.isEmailVerified) {
                        _authUiState.value = AuthUiState.NeedsEmailVerification(email)
                    } else if (isMasterAdmin) {
                        // FIX BUG 6: als isMasterAdmin && !doc.exists(), maak direct zijn goedgekeurde OrganisatieTeam profiel aan!
                        val savedName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                            ?: _currentJuryMember.value?.name?.takeIf { it.isNotBlank() }
                            ?: email.substringBefore("@")
                        val masterProfile = JuryMember(
                            id = uid,
                            name = savedName,
                            email = email,
                            role = "OrganisatieTeam",
                            isAdmin = true,
                            isJury = true,
                            approved = true,
                            avatarColorHex = getTeamColorHex("OrganisatieTeam")
                        )
                        db.collection("users").document(uid).set(masterProfile)
                        incrementWrites(1)
                        _currentJuryMember.value = masterProfile
                        _authUiState.value = AuthUiState.Authenticated(masterProfile)
                        startRealtimeSync(isAdmin = true)
                        if (hasReceivedEditionsSnapshot && hasReceivedActiveEditionConfig && _activeEditionId.value.isNotBlank()) {
                            listenToActiveEditionSubcollections(_activeEditionId.value)
                        }
                    } else {
                        val pendingProfile = JuryMember(
                            id = uid,
                            name = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@"),
                            email = email,
                            role = "Handjes",
                            isAdmin = false,
                            isJury = false,
                            approved = false,
                            avatarColorHex = getTeamColorHex("Handjes")
                        )
                        db.collection("users").document(uid).set(pendingProfile)
                        incrementWrites(1)
                        _authUiState.value = AuthUiState.PendingApproval(pendingProfile)
                    }
                    return@addSnapshotListener
                }

                val profile = snapshot.toObject(JuryMember::class.java)?.copy(id = uid) ?: return@addSnapshotListener

                // Zorg dat master-admins altijd admin & approved blijven
                if (isMasterAdmin && (!profile.isAdmin || !profile.approved)) {
                    val upgraded = profile.copy(
                        email = email,
                        role = "OrganisatieTeam",
                        isAdmin = true,
                        isJury = true,
                        approved = true,
                        avatarColorHex = getTeamColorHex("OrganisatieTeam")
                    )
                    db.collection("users").document(uid).set(upgraded)
                    incrementWrites(1)
                    _currentJuryMember.value = upgraded
                    _authUiState.value = AuthUiState.Authenticated(upgraded)
                    startRealtimeSync(isAdmin = true)
                    if (hasReceivedEditionsSnapshot && hasReceivedActiveEditionConfig && _activeEditionId.value.isNotBlank()) {
                        listenToActiveEditionSubcollections(_activeEditionId.value)
                    }
                    return@addSnapshotListener
                }

                if (!firebaseUser.isEmailVerified && !profile.approved) {
                    clearEditionAndGlobalListenersOnly()
                    _currentJuryMember.value = null
                    _authUiState.value = AuthUiState.NeedsEmailVerification(email)
                    return@addSnapshotListener
                }

                if (!profile.approved) {
                    clearEditionAndGlobalListenersOnly()
                    _currentJuryMember.value = null
                    _authUiState.value = AuthUiState.PendingApproval(profile)
                    return@addSnapshotListener
                }

                _currentJuryMember.value = profile
                _authUiState.value = AuthUiState.Authenticated(profile)
                startRealtimeSync(isAdmin = profile.isAdmin)
                if (hasReceivedEditionsSnapshot && hasReceivedActiveEditionConfig && _activeEditionId.value.isNotBlank()) {
                    listenToActiveEditionSubcollections(_activeEditionId.value)
                }
            }
    }

    // --- Firestore Realtime Sync Startup (alleen na succesvolle authenticatie + goedkeuring) ---
    private fun startRealtimeSync(isAdmin: Boolean) {
        if (realtimeSyncStartedForAdmin == isAdmin && globalListeners.isNotEmpty()) {
            return
        }
        globalListeners.forEach { it.remove() }
        globalListeners.clear()
        realtimeSyncStartedForAdmin = isAdmin

        // 1. Luister naar alle gebruikers ALLEEN voor beheerders (privacy + firestore.rules)
        if (isAdmin) {
            globalListeners.add(
                db.collection("users").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        processSnapshotReads(snapshot)
                        val list: List<JuryMember> = snapshot.toObjects(JuryMember::class.java)
                        _users.value = list
                    } catch (_: Exception) {}
                }
            )
        } else {
            val me = _currentJuryMember.value
            _users.value = if (me != null) listOf(me) else emptyList()
        }

        // 2. Luister naar Rollen & Rechten
        globalListeners.add(
            db.collection("rolePermissions").addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                try {
                    if (snapshot != null && !snapshot.isEmpty) {
                        processSnapshotReads(snapshot)
                        val list = snapshot.toObjects(RolePermission::class.java)
                        if (list.isNotEmpty()) {
                            _rolePermissions.value = list
                            if (hasReceivedEditionsSnapshot && hasReceivedActiveEditionConfig && _activeEditionId.value.isNotBlank()) {
                                listenToActiveEditionSubcollections(_activeEditionId.value)
                            }
                        }
                    } else if (snapshot != null && snapshot.isEmpty && isAdmin) {
                        SampleData.defaultRolePermissions.forEach { perm ->
                            db.collection("rolePermissions").document(perm.roleName).set(perm)
                            incrementWrites(1)
                        }
                    }
                } catch (_: Exception) {}
            }
        )

        // 3. Luister naar Kamp-Edities
        globalListeners.add(
            db.collection("editions").addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                try {
                    if (snapshot != null && !snapshot.isEmpty) {
                        processSnapshotReads(snapshot)
                        val list = snapshot.toObjects(CampEdition::class.java)
                        if (list.isNotEmpty()) {
                            _campEditions.value = list
                            hasReceivedEditionsSnapshot = true
                            if (hasReceivedActiveEditionConfig) {
                                resolveAndListenActiveEdition()
                            }
                        }
                    } else if (snapshot != null && snapshot.isEmpty) {
                        hasReceivedEditionsSnapshot = true
                        _campEditions.value = emptyList()
                        _activeEditionId.value = ""
                        _subcamps.value = emptyList()
                        _aspects.value = emptyList()
                        _programs.value = emptyList()
                        _patrols.value = emptyList()
                        _scores.value = emptyList()
                        _categoryWeights.value = emptyList()
                    }
                } catch (_: Exception) {}
            }
        )

        // 4. Luister naar Wereldwijd Actief Kamp (systemConfig/activeEdition)
        globalListeners.add(
            db.collection("systemConfig").document("activeEdition").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                try {
                    if (!snapshot.metadata.isFromCache) incrementReads(1)
                    hasReceivedActiveEditionConfig = true
                    globalConfiguredEditionId = snapshot.getString("activeEditionId")?.takeIf { it.isNotBlank() }
                    if (hasReceivedEditionsSnapshot) {
                        resolveAndListenActiveEdition()
                    }
                } catch (_: Exception) {}
            }
        )
    }

    private fun resolveAndListenActiveEdition() {
        val list = _campEditions.value
        if (list.isEmpty()) return

        val projectId = _activeTenantConfig.value.projectId
        val preferredId = globalConfiguredEditionId
            ?: userSelectedEditionId
            ?: prefs?.getString("${projectId}_active_edition_id", null)
            ?: _activeEditionId.value

        val targetId = if (list.any { it.id == preferredId }) preferredId else list.first().id

        if (globalConfiguredEditionId != null && globalConfiguredEditionId == targetId) {
            prefs?.edit()?.putString("${projectId}_active_edition_id", targetId)?.apply()
        }

        if (_activeEditionId.value != targetId || activeEditionListeners.isEmpty()) {
            _activeEditionId.value = targetId
            val ed = list.find { it.id == targetId } ?: list.first()
            syncActiveEditionState(ed)
            listenToActiveEditionSubcollections(targetId)
        }
    }

    private var lastSubcollectionEditionId: String? = null
    private var lastSubcollectionUserId: String? = null

    private fun listenToActiveEditionSubcollections(editionId: String) {
        if (editionId.isBlank()) return
        val user = _currentJuryMember.value
        val userId = user?.id ?: ""
        val permission = getPermissionForUser(user)
        val canSeePatrols = permission.canViewPatrols || permission.canViewScoutDetailsAndAllergies || permission.canViewJury || user?.role?.contains("Kook", ignoreCase = true) == true
        val permissionKey = "${permission.canViewProgram}_${canSeePatrols}_${permission.canViewJury}_${permission.canViewAdmin}"

        // Guard: Voorkom dat luisteraars bij opstarten dubbel of onnodig gesloopt en opnieuw ingesteld worden
        if (lastSubcollectionEditionId == editionId && lastSubcollectionUserId == userId && lastSubcollectionPermissionKey == permissionKey && activeEditionListeners.isNotEmpty()) {
            return
        }

        lastSubcollectionEditionId = editionId
        lastSubcollectionUserId = userId
        lastSubcollectionPermissionKey = permissionKey

        activeEditionListeners.forEach { it.remove() }
        activeEditionListeners.clear()

        val edRef = db.collection("editions").document(editionId)

        // 1. Subkampen (Gebundeld 1 read met eenmalige fallback)
        var subcampsFallbackDone = false
        activeEditionListeners.add(
            edRef.collection("data").document("subcamps").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                try {
                    if (!snapshot.metadata.isFromCache) incrementReads(1)
                    val bundle = snapshot.toObject(SubcampsBundle::class.java)
                    if (bundle != null && bundle.list.isNotEmpty()) {
                        _subcamps.value = bundle.list
                    } else if (!subcampsFallbackDone && _subcamps.value.isEmpty()) {
                        subcampsFallbackDone = true
                        edRef.collection("subcamps").get().addOnSuccessListener { subSnap ->
                            if (subSnap != null) {
                                if (!subSnap.metadata.isFromCache) incrementReads(maxOf(1, subSnap.size()))
                                if (!subSnap.isEmpty) {
                                    val list = subSnap.toObjects(Subcamp::class.java)
                                    if (list.isNotEmpty()) {
                                        _subcamps.value = list
                                        if (permission.canViewAdmin) {
                                            edRef.collection("data").document("subcamps").set(SubcampsBundle(list))
                                            incrementWrites(1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (_: Exception) {}
            }
        )

        // 2. PaRoBa's (Gebundeld in data/patrols: 1 read met eenmalige fallback)
        if (canSeePatrols) {
            var patrolsFallbackDone = false
            activeEditionListeners.add(
                edRef.collection("data").document("patrols").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(PatrolsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _patrols.value = bundle.list
                        } else if (!patrolsFallbackDone && _patrols.value.isEmpty()) {
                            patrolsFallbackDone = true
                            edRef.collection("patrols").get().addOnSuccessListener { patSnap ->
                                if (patSnap != null) {
                                    if (!patSnap.metadata.isFromCache) incrementReads(maxOf(1, patSnap.size()))
                                    if (!patSnap.isEmpty) {
                                        val list = patSnap.toObjects(Patrol::class.java)
                                        if (list.isNotEmpty()) {
                                            _patrols.value = list
                                            if (permission.canViewAdmin) {
                                                edRef.collection("data").document("patrols").set(PatrolsBundle(list))
                                                incrementWrites(1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
            )
        } else {
            _patrols.value = emptyList()
        }

        // 3. Programma (Gebundeld 1 read met eenmalige fallback)
        if (permission.canViewProgram) {
            var programsFallbackDone = false
            activeEditionListeners.add(
                edRef.collection("data").document("schedule").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(ProgramsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _programs.value = bundle.list
                        } else if (!programsFallbackDone && _programs.value.isEmpty()) {
                            programsFallbackDone = true
                            edRef.collection("programs").get().addOnSuccessListener { progSnap ->
                                if (progSnap != null) {
                                    if (!progSnap.metadata.isFromCache) incrementReads(maxOf(1, progSnap.size()))
                                    if (!progSnap.isEmpty) {
                                        val list = progSnap.toObjects(Program::class.java)
                                        _programs.value = list
                                        if (permission.canViewAdmin && list.isNotEmpty()) {
                                            edRef.collection("data").document("schedule").set(ProgramsBundle(list))
                                            incrementWrites(1)
                                        }
                                    } else if (_programs.value.isEmpty()) {
                                        _programs.value = SampleData.defaultPrograms
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
            )
        } else {
            _programs.value = emptyList()
        }

        // 4. Jury Gegevens (Aspecten, MomentScores, Sleutel gebundeld) - ALLEEN ALS GEBRUIKER JURY/ADMIN IS!
        if (permission.canViewJury) {
            var aspectsFallbackDone = false
            activeEditionListeners.add(
                edRef.collection("data").document("aspects").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(AspectsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _aspects.value = bundle.list
                        } else if (!aspectsFallbackDone && _aspects.value.isEmpty()) {
                            aspectsFallbackDone = true
                            edRef.collection("aspects").get().addOnSuccessListener { aspSnap ->
                                if (aspSnap != null) {
                                    if (!aspSnap.metadata.isFromCache) incrementReads(maxOf(1, aspSnap.size()))
                                    if (!aspSnap.isEmpty) {
                                        val list = aspSnap.toObjects(ScoringAspect::class.java)
                                        _aspects.value = list
                                        if (permission.canViewAdmin && list.isNotEmpty()) {
                                            edRef.collection("data").document("aspects").set(AspectsBundle(list))
                                            incrementWrites(1)
                                        }
                                    } else if (_aspects.value.isEmpty()) {
                                        _aspects.value = SampleData.defaultAspects
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
            )

            var weightsFallbackDone = false
            activeEditionListeners.add(
                edRef.collection("data").document("weights").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(WeightsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _categoryWeights.value = bundle.list
                        } else if (!weightsFallbackDone && _categoryWeights.value.isEmpty()) {
                            weightsFallbackDone = true
                            edRef.collection("categoryWeights").get().addOnSuccessListener { wSnap ->
                                if (wSnap != null) {
                                    if (!wSnap.metadata.isFromCache) incrementReads(maxOf(1, wSnap.size()))
                                    if (!wSnap.isEmpty) {
                                        val list = wSnap.toObjects(CategoryWeight::class.java)
                                        _categoryWeights.value = list
                                        if (permission.canViewAdmin && list.isNotEmpty()) {
                                            edRef.collection("data").document("weights").set(WeightsBundle(list))
                                            incrementWrites(1)
                                        }
                                    } else if (_categoryWeights.value.isEmpty()) {
                                        _categoryWeights.value = SampleData.defaultCategoryWeights
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
            )

            activeEditionListeners.add(
                edRef.collection("momentScores").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        processSnapshotReads(snapshot)
                        val momentScores = snapshot.toObjects(PatrolMomentScore::class.java)
                        val expandedScores = mutableListOf<ScoreEntry>()

                        momentScores.forEach { ms ->
                            ms.pointsMap.forEach { (aspectId, pts) ->
                                expandedScores.add(
                                    ScoreEntry(
                                        id = "${ms.id}_${aspectId}",
                                        patrolId = ms.patrolId,
                                        aspectId = aspectId,
                                        judgeName = ms.judgeName,
                                        points = pts,
                                        notes = ms.notesMap[aspectId] ?: "",
                                        timestamp = ms.timestamp,
                                        firstSavedTimestamp = ms.firstSavedTimestamp
                                    )
                                )
                            }
                        }

                        _scores.value = expandedScores
                    } catch (_: Exception) {}
                }
            )

            activeEditionListeners.add(
                edRef.collection("calculatedState").document("summary").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val summary = snapshot.toObject(CalculatedSummary::class.java)
                        if (summary != null) {
                            _calculatedSummary.value = summary
                        }
                    } catch (_: Exception) {}
                }
            )
        } else {
            _aspects.value = emptyList()
            _scores.value = emptyList()
            _categoryWeights.value = emptyList()
            _calculatedSummary.value = CalculatedSummary()
        }

        // Audit Logs en Device Stats worden NIET meer permanent realtime beluisterd op de achtergrond;
        // deze worden pas via een eenmalige .get() opgehaald zodra een admin de betreffende tab opent.
        if (!permission.canViewAdmin) {
            _scoreAuditLogs.value = emptyList()
            _allDeviceStats.value = emptyList()
        }
    }

    private fun saveEditionToFirestore(edition: CampEdition) {
        try {
            val edRef = db.collection("editions").document(edition.id)
            val cleanEdition = edition.copy(
                subcamps = emptyList(),
                aspects = emptyList(),
                programs = emptyList(),
                patrols = emptyList(),
                scores = emptyList(),
                categoryWeights = emptyList()
            )
            edRef.set(cleanEdition)

            if (edition.subcamps.isNotEmpty()) edRef.collection("data").document("subcamps").set(SubcampsBundle(edition.subcamps))
            if (edition.aspects.isNotEmpty()) edRef.collection("data").document("aspects").set(AspectsBundle(edition.aspects))
            if (edition.programs.isNotEmpty()) edRef.collection("data").document("schedule").set(ProgramsBundle(edition.programs))
            if (edition.patrols.isNotEmpty()) edRef.collection("data").document("patrols").set(PatrolsBundle(edition.patrols))
            if (edition.categoryWeights.isNotEmpty()) edRef.collection("data").document("weights").set(WeightsBundle(edition.categoryWeights))

            edition.subcamps.forEach { edRef.collection("subcamps").document(it.id).set(it) }
            edition.aspects.forEach { edRef.collection("aspects").document(it.id).set(it) }
            edition.programs.forEach { edRef.collection("programs").document(it.id).set(it) }
            edition.patrols.forEach { edRef.collection("patrols").document(it.id).set(it) }
            edition.scores.forEach { edRef.collection("scores").document(it.id).set(it) }
            edition.categoryWeights.forEach { edRef.collection("categoryWeights").document(it.categoryName.replace("/", "_")).set(it) }
        } catch (_: Exception) {}
    }

    // --- Kamp-Edities Beheer ---
    fun selectCampEdition(editionId: String) {
        val edition = _campEditions.value.find { it.id == editionId } ?: return
        userSelectedEditionId = editionId
        _activeEditionId.value = editionId
        val projectId = _activeTenantConfig.value.projectId
        prefs?.edit()?.putString("${projectId}_active_edition_id", editionId)?.apply()

        // Sla actief kamp op in Firestore systemConfig voor wereldwijde sync tussen alle telefoons
        try {
            db.collection("systemConfig").document("activeEdition").set(mapOf("activeEditionId" to editionId))
        } catch (_: Exception) {}

        syncActiveEditionState(edition)
        listenToActiveEditionSubcollections(editionId)
    }

    fun addCampEdition(
        year: Int,
        name: String,
        startDate: String,
        endDate: String,
        badgeImageUrl: String = "",
        copyFromCurrent: Boolean = true
    ): Result<Unit> {
        val trimmedName = name.trim().ifBlank { "RSW $year" }
        val cleanNameForId = trimmedName
            .replace(Regex("[^a-zA-Z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        val id = "${year}_${cleanNameForId}"

        val exists = _campEditions.value.any {
            it.id.equals(id, ignoreCase = true) ||
            (it.year == year && it.name.trim().equals(trimmedName, ignoreCase = true))
        }
        if (exists) {
            return Result.failure(IllegalArgumentException("Er bestaat al een kamp '$trimmedName' in het jaar $year."))
        }

        val current = _campEditions.value.find { it.id == _activeEditionId.value }
        val newEdition = CampEdition(
            id = id,
            year = year,
            name = trimmedName,
            startDate = startDate.trim().ifBlank { "$year-04-09" },
            endDate = endDate.trim().ifBlank { "$year-04-11" },
            badgeImageUrl = badgeImageUrl.trim(),
            subcamps = if (copyFromCurrent && current != null) current.subcamps else emptyList(),
            aspects = if (copyFromCurrent && current != null) current.aspects else emptyList(),
            programs = if (copyFromCurrent && current != null) current.programs else emptyList(),
            patrols = if (copyFromCurrent && current != null) current.patrols else emptyList(),
            scores = emptyList(),
            categoryWeights = if (copyFromCurrent && current != null) current.categoryWeights else emptyList()
        )

        _campEditions.update { it + newEdition }
        saveEditionToFirestore(newEdition)
        selectCampEdition(newEdition.id)
        return Result.success(Unit)
    }

    fun updateCampEdition(updated: CampEdition) {
        _campEditions.update { list ->
            list.map { if (it.id == updated.id) updated else it }
        }
        try {
            val cleanEdition = updated.copy(
                subcamps = emptyList(),
                aspects = emptyList(),
                programs = emptyList(),
                patrols = emptyList(),
                scores = emptyList(),
                categoryWeights = emptyList()
            )
            db.collection("editions").document(updated.id).set(cleanEdition)
        } catch (_: Exception) {}
        if (_activeEditionId.value == updated.id) {
            syncActiveEditionState(updated)
        }
    }

    fun deleteCampEdition(editionId: String): Boolean {
        _campEditions.update { list -> list.filterNot { it.id == editionId } }

        try {
            val edRef = db.collection("editions").document(editionId)

            // Verwijder alle sub-collecties van deze editie via WriteBatch voor stabiliteit
            val subcollectionNames = listOf("subcamps", "aspects", "programs", "patrols", "scores", "categoryWeights")
            subcollectionNames.forEach { subName ->
                edRef.collection(subName).get().addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val batch = db.batch()
                        snapshot.documents.forEach { doc ->
                            batch.delete(doc.reference)
                        }
                        batch.commit()
                    }
                }
            }

            // Verwijder het hoofd-document van de editie
            edRef.delete()
        } catch (_: Exception) {}

        if (_activeEditionId.value == editionId) {
            val remaining = _campEditions.value.firstOrNull()
            if (remaining != null) {
                selectCampEdition(remaining.id)
            } else {
                _activeEditionId.value = ""
                _subcamps.value = emptyList()
                _aspects.value = emptyList()
                _programs.value = emptyList()
                _patrols.value = emptyList()
                _scores.value = emptyList()
                _categoryWeights.value = emptyList()
            }
        }
        return true
    }

    private fun syncActiveEditionState(edition: CampEdition) {
        if (edition.subcamps.isNotEmpty()) _subcamps.value = edition.subcamps
        if (edition.aspects.isNotEmpty()) _aspects.value = edition.aspects
        if (edition.programs.isNotEmpty()) _programs.value = edition.programs
        if (edition.patrols.isNotEmpty()) _patrols.value = edition.patrols
        if (edition.scores.isNotEmpty()) _scores.value = edition.scores
        if (edition.categoryWeights.isNotEmpty()) _categoryWeights.value = edition.categoryWeights
    }

    private fun updateActiveEditionData(transform: (CampEdition) -> CampEdition) {
        val currentId = _activeEditionId.value
        _campEditions.update { list ->
            list.map { edition ->
                if (edition.id == currentId) {
                    val updated = transform(edition)
                    syncActiveEditionState(updated)
                    updated
                } else {
                    edition
                }
            }
        }
    }

    // --- Authenticatie & Gebruikersbeheer (Firebase Auth) ---
    fun loginWithEmail(
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Vul je e-mailadres en wachtwoord in.")))
            return
        }
        auth.signInWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener { result ->
                result.user?.reload()?.addOnCompleteListener {
                    handleFirebaseUser(auth.currentUser)
                    onResult(Result.success(Unit))
                } ?: run {
                    handleFirebaseUser(auth.currentUser)
                    onResult(Result.success(Unit))
                }
            }
            .addOnFailureListener { ex ->
                onResult(Result.failure(IllegalArgumentException(mapAuthError(ex))))
            }
    }

    fun registerWithEmail(
        name: String,
        email: String,
        password: String,
        requestedRole: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Vul je naam in.")))
            return
        }
        if (cleanEmail.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Vul een geldig e-mailadres in.")))
            return
        }
        if (password.length < 6) {
            onResult(Result.failure(IllegalArgumentException("Wachtwoord moet minimaal 6 tekens bevatten.")))
            return
        }

        auth.createUserWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener { authResult ->
                val fbUser = authResult.user
                if (fbUser == null) {
                    onResult(Result.failure(IllegalStateException("Account aanmaken mislukt.")))
                    return@addOnSuccessListener
                }

                fbUser.sendEmailVerification()

                val safeRole = requestedRole.trim().ifBlank { "Handjes" }
                val isBootstrap = fbUser.uid in _masterAdminUids.value

                // Altijd aanmaken zonder rechten; beheerder kent definitieve rol & goedkeuring toe
                val newUser = JuryMember(
                    id = fbUser.uid,
                    name = cleanName,
                    email = cleanEmail,
                    role = safeRole,
                    isAdmin = false,
                    isJury = false,
                    approved = false,
                    avatarColorHex = getTeamColorHex(safeRole)
                )

                if (!isBootstrap) {
                    db.collection("users").document(fbUser.uid).set(newUser)
                }

                handleFirebaseUser(fbUser)
                onResult(Result.success(Unit))
            }
            .addOnFailureListener { ex ->
                onResult(Result.failure(IllegalArgumentException(mapAuthError(ex))))
            }
    }

    fun resendVerificationEmail(onResult: (Result<Unit>) -> Unit) {
        val fbUser = auth.currentUser
        if (fbUser == null) {
            onResult(Result.failure(IllegalStateException("Niet ingelogd.")))
            return
        }
        fbUser.sendEmailVerification()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { ex -> onResult(Result.failure(IllegalArgumentException(mapAuthError(ex)))) }
    }

    fun refreshAuthStatus(onResult: (Result<Unit>) -> Unit = {}) {
        val fbUser = auth.currentUser
        if (fbUser == null) {
            _authUiState.value = AuthUiState.SignedOut
            onResult(Result.failure(IllegalStateException("Niet ingelogd.")))
            return
        }
        fbUser.reload()
            .addOnSuccessListener {
                handleFirebaseUser(auth.currentUser)
                onResult(Result.success(Unit))
            }
            .addOnFailureListener { ex ->
                onResult(Result.failure(IllegalArgumentException(mapAuthError(ex))))
            }
    }

    fun sendPasswordReset(email: String, onResult: (Result<Unit>) -> Unit) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Vul eerst een e-mailadres in.")))
            return
        }
        auth.sendPasswordResetEmail(cleanEmail)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { ex -> onResult(Result.failure(IllegalArgumentException(mapAuthError(ex)))) }
    }

    fun verifyCurrentPassword(password: String, onResult: (Boolean, String?) -> Unit) {
        val fbUser = auth.currentUser
        val email = fbUser?.email
        if (fbUser == null || email.isNullOrBlank()) {
            onResult(false, "Geen actieve inlogsessie gevonden.")
            return
        }
        if (password.isBlank()) {
            onResult(false, "Vul je wachtwoord in.")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, password)
        fbUser.reauthenticate(credential)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, "Onjuist wachtwoord.") }
    }

    fun logout() {
        try {
            auth.signOut()
        } catch (_: Exception) {}
        clearAllDataAndListeners()
        _authUiState.value = AuthUiState.SignedOut
    }

    private fun mapAuthError(ex: Exception): String {
        val msg = ex.message.orEmpty()
        return when {
            msg.contains("password is invalid", ignoreCase = true) ||
            msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ||
            msg.contains("supplied auth credential is incorrect", ignoreCase = true) ->
                "E-mailadres of wachtwoord is onjuist."
            msg.contains("no user record", ignoreCase = true) ->
                "Geen account gevonden voor dit e-mailadres."
            msg.contains("already in use", ignoreCase = true) ->
                "Er bestaat al een account met dit e-mailadres."
            msg.contains("badly formatted", ignoreCase = true) ->
                "Ongeldig e-mailadres."
            msg.contains("too many", ignoreCase = true) ->
                "Te veel mislukte pogingen. Probeer het later opnieuw."
            else -> ex.localizedMessage ?: "Authenticatie mislukt."
        }
    }

    // --- Rechtenbeheer ---
    fun updateRolePermission(updated: RolePermission) {
        _rolePermissions.update { list ->
            list.map { if (it.roleName.equals(updated.roleName, ignoreCase = true)) updated else it }
        }
        try {
            db.collection("rolePermissions").document(updated.roleName).set(updated)
        } catch (_: Exception) {}
    }

    fun resetRolePermissionsToDefault() {
        _rolePermissions.value = SampleData.defaultRolePermissions
        try {
            SampleData.defaultRolePermissions.forEach { perm ->
                db.collection("rolePermissions").document(perm.roleName).set(perm)
            }
        } catch (_: Exception) {}
    }

    fun getPermissionForUser(user: JuryMember?): RolePermission {
        if (user == null || !user.approved) {
            return RolePermission(
                roleName = "Gast",
                canViewProgram = false,
                canViewPatrols = false,
                canViewScoutDetailsAndAllergies = false,
                canViewMedicalNotes = false,
                canViewJury = false,
                canViewAdmin = false
            )
        }
        if (user.isAdmin) {
            return RolePermission(
                roleName = user.role,
                canViewProgram = true,
                canViewPatrols = true,
                canViewScoutDetailsAndAllergies = true,
                canViewMedicalNotes = true,
                canViewJury = true,
                canViewAdmin = true,
                description = "Beheerder — Volledige toegang"
            )
        }
        val match = _rolePermissions.value.find { it.roleName.equals(user.role, ignoreCase = true) }
        if (match != null) return match

        val roleClean = user.role.trim()
        return when {
            roleClean.contains("Organisatie", ignoreCase = true) -> RolePermission(
                roleName = roleClean, canViewProgram = true, canViewPatrols = true, canViewScoutDetailsAndAllergies = true, canViewMedicalNotes = true, canViewJury = true, canViewAdmin = true
            )
            roleClean.contains("Subkamp", ignoreCase = true) -> RolePermission(
                roleName = roleClean, canViewProgram = true, canViewPatrols = true, canViewScoutDetailsAndAllergies = true, canViewMedicalNotes = true, canViewJury = false, canViewAdmin = false
            )
            roleClean.contains("Kook", ignoreCase = true) -> RolePermission(
                roleName = roleClean, canViewProgram = true, canViewPatrols = true, canViewScoutDetailsAndAllergies = true, canViewMedicalNotes = false, canViewJury = false, canViewAdmin = false
            )
            roleClean.contains("Jury", ignoreCase = true) -> RolePermission(
                roleName = roleClean, canViewProgram = true, canViewPatrols = true, canViewScoutDetailsAndAllergies = false, canViewMedicalNotes = false, canViewJury = true, canViewAdmin = false
            )
            else -> RolePermission(
                roleName = roleClean, canViewProgram = true, canViewPatrols = false, canViewScoutDetailsAndAllergies = false, canViewMedicalNotes = false, canViewJury = false, canViewAdmin = false
            )
        }
    }

    // --- Gebruikers Beheer (alleen Beheerders) ---
    fun createUserAccountAsAdmin(
        context: Context,
        name: String,
        email: String,
        role: String,
        isAdmin: Boolean,
        isJury: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isBlank() || trimmedEmail.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Naam en e-mailadres zijn verplicht.")))
            return
        }

        val userRole = role.trim().ifBlank { if (isAdmin) "OrganisatieTeam" else "JuryTeam" }
        val computedIsAdmin = userRole.contains("Organisatie", ignoreCase = true) && isAdmin
        val computedIsJury = userRole.contains("Jury", ignoreCase = true) || userRole.contains("Organisatie", ignoreCase = true) || computedIsAdmin || isJury

        val secondaryName = "UserCreator_${System.currentTimeMillis()}"
        val secondaryApp = FirebaseApp.initializeApp(context, activeApp.options, secondaryName)
        val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
        val tempPassword = java.util.UUID.randomUUID().toString() + "Aa1!"

        secondaryAuth.createUserWithEmailAndPassword(trimmedEmail, tempPassword)
            .addOnSuccessListener { res ->
                val newUid = res.user?.uid
                secondaryAuth.signOut()
                secondaryApp.delete()

                if (newUid.isNullOrBlank()) {
                    onResult(Result.failure(IllegalStateException("Aanmaken van account mislukt.")))
                    return@addOnSuccessListener
                }

                val newUser = JuryMember(
                    id = newUid,
                    name = trimmedName,
                    email = trimmedEmail,
                    role = userRole,
                    isAdmin = computedIsAdmin,
                    isJury = computedIsJury,
                    approved = true,
                    avatarColorHex = getTeamColorHex(userRole)
                )

                db.collection("users").document(newUid).set(newUser)
                    .addOnSuccessListener {
                        auth.sendPasswordResetEmail(trimmedEmail)
                        onResult(Result.success(Unit))
                    }
                    .addOnFailureListener { ex ->
                        onResult(Result.failure(ex))
                    }
            }
            .addOnFailureListener { ex ->
                secondaryAuth.signOut()
                secondaryApp.delete()
                onResult(Result.failure(IllegalArgumentException(mapAuthError(ex))))
            }
    }

    fun approveUser(user: JuryMember, approved: Boolean = true) {
        val isMaster = user.id in _masterAdminUids.value
        if (isMaster && !approved) return

        val updated = user.copy(approved = approved)
        _users.update { list -> list.map { if (it.id == updated.id) updated else it } }
        try {
            db.collection("users").document(updated.id).set(updated)
        } catch (_: Exception) {}
    }

    fun refreshUsers() {
        val current = _currentJuryMember.value
        if (current?.isAdmin != true) return

        try {
            db.collection("users").get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null) {
                        processSnapshotReads(snapshot)
                        val list: List<JuryMember> = snapshot.toObjects(JuryMember::class.java)
                        _users.value = list
                    }
                }
        } catch (_: Exception) {}

        realtimeSyncStartedForAdmin = null
        startRealtimeSync(isAdmin = true)
    }

    fun updateUser(updatedUser: JuryMember): Result<Unit> {
        val existing = _users.value.find { it.id == updatedUser.id }
        if (existing != null && existing.isAdmin && !updatedUser.isAdmin) {
            if (existing.id in _masterAdminUids.value) {
                return Result.failure(IllegalArgumentException("De beheerderstatus van een hoofd-admin (${existing.email}) kan niet ingetrokken worden."))
            }
            val adminCount = _users.value.count { it.isAdmin }
            if (adminCount <= 1) {
                return Result.failure(IllegalArgumentException("Kan de beheerderstatus van de laatste beheerder niet intrekken! Er moet minimaal 1 beheerder blijven."))
            }
        }

        val canBeAdmin = updatedUser.role.contains("Organisatie", ignoreCase = true)
        val finalIsAdmin = updatedUser.isAdmin && canBeAdmin
        val finalUser = updatedUser.copy(isAdmin = finalIsAdmin)

        _users.update { list ->
            list.map { if (it.id == finalUser.id) finalUser else it }
        }
        try {
            db.collection("users").document(finalUser.id).set(finalUser)
        } catch (_: Exception) {}
        return Result.success(Unit)
    }

    fun deleteUser(userId: String): Boolean {
        val current = _currentJuryMember.value
        if (current?.id == userId) {
            return false
        }
        val targetUser = _users.value.find { it.id == userId } ?: return false
        if (targetUser.id in _masterAdminUids.value) {
            return false
        }
        if (targetUser.isAdmin && _users.value.count { it.isAdmin } <= 1) {
            return false
        }

        _users.update { list -> list.filterNot { it.id == userId } }
        try {
            db.collection("users").document(userId).delete()
        } catch (_: Exception) {}
        return true
    }

    // --- Subkampenbeheer ---
    fun addSubcamp(name: String, colorHex: Long): Result<Unit> {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) {
            return Result.failure(IllegalArgumentException("Subkamp naam mag niet leeg zijn"))
        }
        val newSubcamp = Subcamp(
            name = if (trimmedName.startsWith("Subkamp", ignoreCase = true)) trimmedName else "Subkamp $trimmedName",
            colorHex = colorHex
        )
        updateActiveEditionData { e -> e.copy(subcamps = e.subcamps + newSubcamp) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("subcamps").document(newSubcamp.id).set(newSubcamp)
            edRef.collection("data").document("subcamps").set(SubcampsBundle(_subcamps.value))
        } catch (_: Exception) {}
        return Result.success(Unit)
    }

    fun updateSubcamp(subcamp: Subcamp) {
        val formattedName = if (subcamp.name.startsWith("Subkamp", ignoreCase = true))
            subcamp.name.trim()
        else
            "Subkamp ${subcamp.name.trim()}"

        val updated = subcamp.copy(name = formattedName)
        updateActiveEditionData { e ->
            e.copy(subcamps = e.subcamps.map { if (it.id == subcamp.id) updated else it })
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("subcamps").document(updated.id).set(updated)
            edRef.collection("data").document("subcamps").set(SubcampsBundle(_subcamps.value))
        } catch (_: Exception) {}
    }

    fun deleteSubcamp(subcampId: String) {
        updateActiveEditionData { e ->
            e.copy(subcamps = e.subcamps.filterNot { it.id == subcampId })
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("subcamps").document(subcampId).delete()
            edRef.collection("data").document("subcamps").set(SubcampsBundle(_subcamps.value))
        } catch (_: Exception) {}
    }

    fun resetSubcampsToDefault() {
        updateActiveEditionData { e -> e.copy(subcamps = SampleData.defaultSubcamps) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val subRef = edRef.collection("subcamps")
            SampleData.defaultSubcamps.forEach { subRef.document(it.id).set(it) }
            edRef.collection("data").document("subcamps").set(SubcampsBundle(SampleData.defaultSubcamps))
        } catch (_: Exception) {}
    }

    // --- Programma Beheer ---
    fun importProgramFromCsv(csvText: String, replaceExisting: Boolean = false): Int {
        val parsed = SampleData.parseProgramFromCsv(csvText)
        if (parsed.isNotEmpty()) {
            val current = _programs.value
            updateActiveEditionData { e ->
                e.copy(programs = if (replaceExisting) parsed else e.programs + parsed)
            }
            try {
                val edRef = db.collection("editions").document(_activeEditionId.value)
                val progRef = edRef.collection("programs")
                if (replaceExisting) {
                    current.forEach { old ->
                        if (parsed.none { it.id == old.id }) {
                            progRef.document(old.id).delete()
                        }
                    }
                }
                parsed.forEach { progRef.document(it.id).set(it) }
                edRef.collection("data").document("schedule").set(ProgramsBundle(_programs.value))
            } catch (_: Exception) {}
        }
        return parsed.size
    }

    fun addProgram(program: Program) {
        updateActiveEditionData { e -> e.copy(programs = e.programs + program) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("programs").document(program.id).set(program)
            edRef.collection("data").document("schedule").set(ProgramsBundle(_programs.value))
        } catch (_: Exception) {}
    }

    fun updateProgram(program: Program) {
        updateActiveEditionData { e ->
            e.copy(programs = e.programs.map { if (it.id == program.id) program else it })
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("programs").document(program.id).set(program)
            edRef.collection("data").document("schedule").set(ProgramsBundle(_programs.value))
        } catch (_: Exception) {}
    }

    fun deleteProgram(programId: String) {
        updateActiveEditionData { e ->
            e.copy(programs = e.programs.filterNot { it.id == programId })
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("programs").document(programId).delete()
            edRef.collection("data").document("schedule").set(ProgramsBundle(_programs.value))
        } catch (_: Exception) {}
    }

    fun clearAllPrograms() {
        val current = _programs.value
        updateActiveEditionData { e -> e.copy(programs = emptyList()) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val progRef = edRef.collection("programs")
            current.forEach { progRef.document(it.id).delete() }
            edRef.collection("data").document("schedule").set(ProgramsBundle(emptyList()))
        } catch (_: Exception) {}
    }

    fun resetProgramToDefault() {
        val current = _programs.value
        updateActiveEditionData { e -> e.copy(programs = SampleData.defaultPrograms) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val progRef = edRef.collection("programs")
            current.forEach { old ->
                if (SampleData.defaultPrograms.none { it.id == old.id }) {
                    progRef.document(old.id).delete()
                }
            }
            SampleData.defaultPrograms.forEach { progRef.document(it.id).set(it) }
            edRef.collection("data").document("schedule").set(ProgramsBundle(SampleData.defaultPrograms))
        } catch (_: Exception) {}
    }

    // --- Onderdelenbeheer ---
    fun addAspect(aspect: ScoringAspect) {
        updateActiveEditionData { e -> e.copy(aspects = e.aspects + aspect) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("aspects").document(aspect.id).set(aspect)
            edRef.collection("data").document("aspects").set(AspectsBundle(_aspects.value))
        } catch (_: Exception) {}
    }

    fun removeAspect(aspectId: String) {
        updateActiveEditionData { e ->
            e.copy(
                aspects = e.aspects.filterNot { a -> a.id == aspectId },
                scores = e.scores.filterNot { s -> s.aspectId == aspectId }
            )
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("aspects").document(aspectId).delete()
            edRef.collection("data").document("aspects").set(AspectsBundle(_aspects.value))
        } catch (_: Exception) {}
    }

    fun resetAspectsToDefault() {
        val current = _aspects.value
        updateActiveEditionData { e -> e.copy(aspects = SampleData.defaultAspects) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val aspRef = edRef.collection("aspects")
            current.forEach { old ->
                if (SampleData.defaultAspects.none { it.id == old.id }) {
                    aspRef.document(old.id).delete()
                }
            }
            SampleData.defaultAspects.forEach { aspRef.document(it.id).set(it) }
            edRef.collection("data").document("aspects").set(AspectsBundle(SampleData.defaultAspects))
        } catch (_: Exception) {}
    }

    fun importAspectsFromCsv(csvText: String, replaceExisting: Boolean = false): Int {
        val result = SampleData.parseAspectsAndScoresFromCsv(csvText, _patrols.value)
        val parsedAspects = result.aspects
        val parsedScores = result.scores
        val newPatrols = result.patrols

        if (parsedAspects.isNotEmpty()) {
            val currentAspects = _aspects.value
            val edId = _activeEditionId.value

            updateActiveEditionData { e ->
                val updatedAspects = if (replaceExisting) parsedAspects else e.aspects + parsedAspects
                val updatedPatrols = if (newPatrols.isNotEmpty()) {
                    (e.patrols + newPatrols).distinctBy { it.id }
                } else e.patrols
                val updatedScores = if (replaceExisting) parsedScores else (e.scores + parsedScores).distinctBy { it.id }

                e.copy(
                    aspects = updatedAspects,
                    patrols = updatedPatrols,
                    scores = updatedScores
                )
            }

            try {
                val edRef = db.collection("editions").document(edId)
                val aspRef = edRef.collection("aspects")
                if (replaceExisting) {
                    currentAspects.forEach { old ->
                        if (parsedAspects.none { it.id == old.id }) {
                            aspRef.document(old.id).delete()
                        }
                    }
                }
                parsedAspects.forEach { aspRef.document(it.id).set(it) }
                edRef.collection("data").document("aspects").set(AspectsBundle(_aspects.value))

                if (newPatrols.isNotEmpty()) {
                    val patRef = edRef.collection("patrols")
                    newPatrols.forEach { patRef.document(it.id).set(it) }
                    edRef.collection("data").document("patrols").set(PatrolsBundle(_patrols.value))
                    incrementWrites(newPatrols.size + 1)
                }

                if (parsedScores.isNotEmpty()) {
                    val aspectById = parsedAspects.associateBy { it.id }
                    val momentRef = edRef.collection("momentScores")
                    val now = System.currentTimeMillis()
                    val grouped = parsedScores.groupBy { s ->
                        val moment = aspectById[s.aspectId]?.juryMoment?.trim()?.ifBlank { "Algemeen" } ?: "Algemeen"
                        s.patrolId to moment
                    }
                    grouped.forEach { (key, entries) ->
                        val (patrolId, juryMoment) = key
                        val cleanMoment = juryMoment.replace(Regex("[^a-zA-Z0-9_]"), "_")
                        val docId = "${patrolId}_${cleanMoment}_CSV_Import"
                        val momentEntry = PatrolMomentScore(
                            id = docId,
                            patrolId = patrolId,
                            juryMoment = juryMoment,
                            judgeName = "CSV Import",
                            pointsMap = entries.associate { it.aspectId to it.points },
                            notesMap = entries.associate { it.aspectId to it.notes },
                            timestamp = now,
                            firstSavedTimestamp = now
                        )
                        momentRef.document(docId).set(momentEntry)
                    }
                    incrementWrites(grouped.size)
                }
            } catch (_: Exception) {}
        }
        return parsedAspects.size
    }

    // --- Patrouillebeheer ---
    fun addPatrol(patrol: Patrol) {
        updateActiveEditionData { e -> e.copy(patrols = e.patrols + patrol) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("patrols").document(patrol.id).set(patrol)
            edRef.collection("data").document("patrols").set(PatrolsBundle(_patrols.value))
            incrementWrites(2)
        } catch (_: Exception) {}
    }

    fun updatePatrol(patrol: Patrol) {
        updateActiveEditionData { e ->
            e.copy(patrols = e.patrols.map { if (it.id == patrol.id) patrol else it })
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("patrols").document(patrol.id).set(patrol)
            edRef.collection("data").document("patrols").set(PatrolsBundle(_patrols.value))
            incrementWrites(2)
        } catch (_: Exception) {}
    }

    fun removePatrol(patrolId: String) {
        updateActiveEditionData { e ->
            e.copy(
                patrols = e.patrols.filterNot { p -> p.id == patrolId },
                scores = e.scores.filterNot { s -> s.patrolId == patrolId }
            )
        }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            edRef.collection("patrols").document(patrolId).delete()
            edRef.collection("data").document("patrols").set(PatrolsBundle(_patrols.value))
            incrementWrites(2)
        } catch (_: Exception) {}
    }

    fun resetPatrolsToDefault() {
        val current = _patrols.value
        updateActiveEditionData { e -> e.copy(patrols = SampleData.defaultPatrols) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val patRef = edRef.collection("patrols")
            current.forEach { old ->
                if (SampleData.defaultPatrols.none { it.id == old.id }) {
                    patRef.document(old.id).delete()
                }
            }
            SampleData.defaultPatrols.forEach { patRef.document(it.id).set(it) }
            edRef.collection("data").document("patrols").set(PatrolsBundle(SampleData.defaultPatrols))
            incrementWrites(SampleData.defaultPatrols.size + 1)
        } catch (_: Exception) {}
    }

    fun importPatrolsFromCsv(csvText: String, replaceExisting: Boolean = false): Int {
        val parsed = SampleData.parsePatrolsFromCsv(csvText)
        if (parsed.isNotEmpty()) {
            val currentPatrols = _patrols.value
            val currentSubcamps = _subcamps.value.toMutableList()
            var subcampsChanged = false

            // Automatische aanmaak van subkampen indien deze nog niet bestaan
            parsed.forEach { p ->
                if (p.subcamp.isNotBlank()) {
                    val formattedSubcamp = if (p.subcamp.startsWith("Subkamp", ignoreCase = true)) p.subcamp.trim() else "Subkamp ${p.subcamp.trim()}"
                    val exists = currentSubcamps.any { it.name.equals(formattedSubcamp, ignoreCase = true) }
                    if (!exists) {
                        val newSubcamp = Subcamp(
                            name = formattedSubcamp,
                            colorHex = p.subcampColorHex
                        )
                        currentSubcamps.add(newSubcamp)
                        subcampsChanged = true
                    }
                }
            }

            updateActiveEditionData { e ->
                e.copy(
                    patrols = if (replaceExisting) parsed else e.patrols + parsed,
                    subcamps = if (subcampsChanged) currentSubcamps else e.subcamps
                )
            }

            try {
                val edRef = db.collection("editions").document(_activeEditionId.value)
                val patRef = edRef.collection("patrols")
                if (replaceExisting) {
                    currentPatrols.forEach { old ->
                        if (parsed.none { it.id == old.id }) {
                            patRef.document(old.id).delete()
                        }
                    }
                }
                parsed.forEach { patRef.document(it.id).set(it) }
                edRef.collection("data").document("patrols").set(PatrolsBundle(_patrols.value))
                incrementWrites(parsed.size + 1)

                if (subcampsChanged) {
                    edRef.collection("data").document("subcamps").set(SubcampsBundle(currentSubcamps))
                    currentSubcamps.forEach { edRef.collection("subcamps").document(it.id).set(it) }
                    incrementWrites(currentSubcamps.size + 1)
                }
            } catch (_: Exception) {}
        }
        return parsed.size
    }

    // --- Sleutel & Gewichten Beheer ---
    fun importCategoryWeightsFromCsv(csvText: String, replaceExisting: Boolean = false): Int {
        val parsed = SampleData.parseCategoryWeightsFromCsv(csvText)
        if (parsed.isEmpty()) return 0

        val newList = if (replaceExisting) {
            parsed
        } else {
            val current = _categoryWeights.value.toMutableList()
            parsed.forEach { item ->
                val existingIdx = current.indexOfFirst { it.categoryName.equals(item.categoryName, ignoreCase = true) }
                if (existingIdx >= 0) {
                    current[existingIdx] = item
                } else {
                    current.add(item)
                }
            }
            current
        }

        updateAllCategoryWeights(newList)
        return parsed.size
    }

    fun updateAllCategoryWeights(weights: List<CategoryWeight>) {
        updateActiveEditionData { e -> e.copy(categoryWeights = weights) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val cwRef = edRef.collection("categoryWeights")
            weights.forEach { cwRef.document(it.categoryName.replace("/", "_")).set(it) }
            edRef.collection("data").document("weights").set(WeightsBundle(weights))
        } catch (_: Exception) {}
        recalculateAllTotalScores()
    }

    fun resetCategoryWeightsToDefault() {
        val current = _categoryWeights.value
        updateActiveEditionData { e -> e.copy(categoryWeights = SampleData.defaultCategoryWeights) }
        try {
            val edRef = db.collection("editions").document(_activeEditionId.value)
            val cwRef = edRef.collection("categoryWeights")
            current.forEach { old ->
                if (SampleData.defaultCategoryWeights.none { it.categoryName == old.categoryName }) {
                    cwRef.document(old.categoryName.replace("/", "_")).delete()
                }
            }
            SampleData.defaultCategoryWeights.forEach { cwRef.document(it.categoryName.replace("/", "_")).set(it) }
            edRef.collection("data").document("weights").set(WeightsBundle(SampleData.defaultCategoryWeights))
        } catch (_: Exception) {}
        recalculateAllTotalScores()
    }

    // --- Beoordelingen (Live opslaan per PaRoBa + Jurymoment) ---
    fun submitMomentScores(patrolId: String, juryMoment: String, momentScoresMap: Map<String, Pair<Int, String>>) {
        if (momentScoresMap.isEmpty()) return
        val judgeName = _currentJuryMember.value?.name ?: "Anoniem"
        val cleanMoment = juryMoment.trim().replace(Regex("[^a-zA-Z0-9_]"), "_")
        val docId = "${patrolId}_${cleanMoment}_${judgeName.replace(" ", "_")}"
        val now = System.currentTimeMillis()

        val currentScores = _scores.value
        val edId = _activeEditionId.value
        val patrolObj = _patrols.value.find { it.id == patrolId }
        val patrolTitle = if (patrolObj != null) "#${patrolObj.number} ${patrolObj.name}" else patrolId

        var initialTimestamp = now

        momentScoresMap.forEach { (aspectId, pair) ->
            val existing = currentScores.find { it.patrolId == patrolId && it.aspectId == aspectId && it.judgeName == judgeName }
            if (existing != null) {
                if (existing.firstSavedTimestamp > 0L) {
                    initialTimestamp = minOf(initialTimestamp, existing.firstSavedTimestamp)
                }
                val diffMs = now - existing.firstSavedTimestamp
                if (existing.firstSavedTimestamp > 0L && diffMs >= 15 * 60 * 1000L && existing.points != pair.first) {
                    val aspectObj = _aspects.value.find { it.id == aspectId }
                    val aspectTitle = aspectObj?.name ?: aspectId
                    val auditLog = ScoreAuditLog(
                        id = "audit_${now}_${patrolId}_${aspectId}",
                        patrolId = patrolId,
                        patrolTitle = patrolTitle,
                        aspectId = aspectId,
                        aspectName = aspectTitle,
                        judgeName = judgeName,
                        oldPoints = existing.points,
                        newPoints = pair.first,
                        firstSavedTimestamp = existing.firstSavedTimestamp,
                        newSavedTimestamp = now
                    )
                    if (_auditLoggingEnabled.value && edId.isNotBlank()) {
                        try {
                            db.collection("editions").document(edId).collection("auditLogs").document(auditLog.id).set(auditLog)
                        } catch (_: Exception) {}
                    }
                }
            }
        }

        val pointsMap = momentScoresMap.mapValues { it.value.first }
        val notesMap = momentScoresMap.mapValues { it.value.second }

        val momentEntry = PatrolMomentScore(
            id = docId,
            patrolId = patrolId,
            juryMoment = juryMoment,
            judgeName = judgeName,
            pointsMap = pointsMap,
            notesMap = notesMap,
            timestamp = now,
            firstSavedTimestamp = initialTimestamp
        )

        val newScoreEntries = momentScoresMap.map { (aspectId, pair) ->
            val existingAspectScore = currentScores.find { it.patrolId == patrolId && it.aspectId == aspectId && it.judgeName == judgeName }
            val aspectFirstSave = existingAspectScore?.firstSavedTimestamp?.takeIf { it > 0L } ?: now
            ScoreEntry(
                id = "${docId}_${aspectId}",
                patrolId = patrolId,
                aspectId = aspectId,
                judgeName = judgeName,
                points = pair.first,
                notes = pair.second,
                timestamp = now,
                firstSavedTimestamp = aspectFirstSave
            )
        }

        _scores.update { current ->
            val filtered = current.filterNot { s -> s.patrolId == patrolId && momentScoresMap.containsKey(s.aspectId) && s.judgeName == judgeName }
            filtered + newScoreEntries
        }

        try {
            if (edId.isNotBlank()) {
                db.collection("editions")
                    .document(edId)
                    .collection("momentScores")
                    .document(docId)
                    .set(momentEntry)
                incrementWrites(1)
            }
        } catch (_: Exception) {}

        recalculateAllTotalScores()
    }

    fun submitScore(patrolId: String, aspectId: String, points: Int, notes: String) {
        val aspect = _aspects.value.find { it.id == aspectId }
        val juryMoment = aspect?.juryMoment?.trim()?.ifBlank { "Algemeen" } ?: "Algemeen"
        
        submitMomentScores(patrolId, juryMoment, mapOf(aspectId to Pair(points, notes)))
    }

    fun toggleAuditNotifications(enabled: Boolean) {
        val projectId = _activeTenantConfig.value.projectId
        _auditNotificationsEnabled.value = enabled
        prefs?.edit()?.putBoolean("${projectId}_audit_notifications_enabled", enabled)?.apply()
    }

    fun toggleAuditLogging(enabled: Boolean) {
        val projectId = _activeTenantConfig.value.projectId
        _auditLoggingEnabled.value = enabled
        prefs?.edit()?.putBoolean("${projectId}_audit_logging_enabled", enabled)?.apply()
    }

    fun clearAuditLogs() {
        val edId = _activeEditionId.value
        val currentLogs = _scoreAuditLogs.value
        _scoreAuditLogs.value = emptyList()
        try {
            val ref = db.collection("editions").document(edId).collection("auditLogs")
            currentLogs.forEach { ref.document(it.id).delete() }
        } catch (_: Exception) {}
    }

    fun clearLatestAuditNotification() {
        _latestAuditNotification.value = null
    }

    fun recalculateAllTotalScores() {
        viewModelScope.launch(Dispatchers.Default) {
            _isCalculatingScores.value = true
            val currentPatrols = _patrols.value
            val currentScores = _scores.value
            val currentAspects = _aspects.value
            val weights = _categoryWeights.value
            val categories = currentAspects.map { it.category }.distinct()

            val newScoresMap = mutableMapOf<String, Int>()

            currentPatrols.forEach { patrol ->
                val patrolScores = currentScores.filter { it.patrolId == patrol.id }
                var totalWeighted = 0.0

                categories.forEach { category ->
                    val catAspects = currentAspects.filter { it.category.equals(category, ignoreCase = true) }
                    val catMaxRaw = catAspects.sumOf { it.maxPoints }

                    if (catMaxRaw > 0) {
                        val catEarnedRaw = catAspects.sumOf { aspect ->
                            val aspectScores = patrolScores.filter { it.aspectId == aspect.id }
                            aspectScores.maxByOrNull { it.timestamp }?.points ?: 0
                        }

                        val weightObj = weights.find { it.categoryName.equals(category, ignoreCase = true) }
                        val percentage = weightObj?.percentage ?: 10f

                        val catMaxWeighted = (percentage / 100.0) * 1337.0
                        val catEarnedWeighted = (catEarnedRaw.toDouble() / catMaxRaw.toDouble()) * catMaxWeighted

                        totalWeighted += catEarnedWeighted
                    }
                }
                newScoresMap[patrol.id] = totalWeighted.roundToInt()
            }

            val now = System.currentTimeMillis()
            val summary = CalculatedSummary(
                scoresMap = newScoresMap,
                timestamp = now
            )

            _calculatedSummary.value = summary
            _isCalculatingScores.value = false

            try {
                db.collection("editions")
                    .document(_activeEditionId.value)
                    .collection("calculatedState")
                    .document("summary")
                    .set(summary)
            } catch (_: Exception) {}
        }
    }

    fun getScoreFor(patrolId: String, aspectId: String): ScoreEntry? {
        val judge = _currentJuryMember.value?.name
        val matchingScores = _scores.value.filter { it.patrolId == patrolId && it.aspectId == aspectId }
        if (matchingScores.isEmpty()) return null

        return if (!judge.isNullOrBlank()) {
            matchingScores.find { it.judgeName.equals(judge, ignoreCase = true) }
                ?: matchingScores.maxByOrNull { it.timestamp }
        } else {
            matchingScores.maxByOrNull { it.timestamp }
        }
    }

    fun getWeightedTotalScoreFor(patrolId: String): Int {
        val patrolScores = _scores.value.filter { it.patrolId == patrolId }
        val currentAspects = _aspects.value
        val weights = _categoryWeights.value
        val categories = currentAspects.map { it.category }.distinct()

        var totalWeighted = 0.0

        categories.forEach { category ->
            val catAspects = currentAspects.filter { it.category.equals(category, ignoreCase = true) }
            val catMaxRaw = catAspects.sumOf { it.maxPoints }

            if (catMaxRaw > 0) {
                val catEarnedRaw = catAspects.sumOf { aspect ->
                    val aspectScores = patrolScores.filter { it.aspectId == aspect.id }
                    aspectScores.maxByOrNull { it.timestamp }?.points ?: 0
                }

                val weightObj = weights.find { it.categoryName.equals(category, ignoreCase = true) }
                val percentage = weightObj?.percentage ?: 10f

                val catMaxWeighted = (percentage / 100.0) * 1337.0
                val catEarnedWeighted = (catEarnedRaw.toDouble() / catMaxRaw.toDouble()) * catMaxWeighted

                totalWeighted += catEarnedWeighted
            }
        }

        return totalWeighted.roundToInt()
    }

    fun getTotalScoreFor(patrolId: String): Int {
        return getWeightedTotalScoreFor(patrolId)
    }

    fun getScoresForPatrol(patrolId: String): List<ScoreEntry> {
        return _scores.value.filter { it.patrolId == patrolId }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            auth.removeAuthStateListener(authStateListener)
        } catch (_: Exception) {}
        clearAllDataAndListeners()
    }

    fun switchTenant(context: Context, newConfig: com.scoutingnvf.gertiept.data.FirebaseTenantConfig?) {
        com.scoutingnvf.gertiept.data.FirebaseTenantManager.saveConfig(context, newConfig)
        clearAllDataAndListeners()
        _authUiState.value = AuthUiState.SignedOut
        initSessionPersistence(context)
    }

    fun claimProjectAsMasterAdmin(onResult: (Result<Unit>) -> Unit = {}) {
        val user = auth.currentUser ?: run {
            onResult(Result.failure(IllegalStateException("Niet ingelogd.")))
            return
        }
        if (!user.isEmailVerified) {
            onResult(Result.failure(IllegalStateException("E-mailadres is nog niet geverifieerd.")))
            return
        }

        val uid = user.uid
        val email = user.email?.trim().orEmpty()
        val savedName = user.displayName?.takeIf { it.isNotBlank() }
            ?: _currentJuryMember.value?.name?.takeIf { it.isNotBlank() }
            ?: (_authUiState.value as? AuthUiState.PendingApproval)?.user?.name?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@")
        
        val ownerData = mapOf(
            "masterAdminUids" to listOf(uid),
            "claimedAt" to System.currentTimeMillis(),
            "organizationName" to (_activeTenantConfig.value.name.takeIf { it.isNotBlank() } ?: _activeTenantConfig.value.projectId)
        )

        db.collection("systemConfig").document("owner").set(ownerData)
            .addOnSuccessListener {
                incrementWrites(1)
                
                val profile = JuryMember(
                    id = uid,
                    name = savedName,
                    email = email,
                    role = "OrganisatieTeam",
                    isAdmin = true,
                    isJury = true,
                    approved = true,
                    avatarColorHex = getTeamColorHex("OrganisatieTeam")
                )
                
                db.collection("users").document(uid).set(profile)
                    .addOnSuccessListener {
                        incrementWrites(1)
                        _masterAdminUids.value = setOf(uid)
                        _canClaimAsMasterAdmin.value = false
                        
                        _currentJuryMember.value = profile
                        _authUiState.value = AuthUiState.Authenticated(profile)
                        startRealtimeSync(isAdmin = true)
                        onResult(Result.success(Unit))
                    }
                    .addOnFailureListener { ex ->
                        onResult(Result.failure(ex))
                    }
            }
            .addOnFailureListener { ex ->
                onResult(Result.failure(ex))
            }
    }
}
