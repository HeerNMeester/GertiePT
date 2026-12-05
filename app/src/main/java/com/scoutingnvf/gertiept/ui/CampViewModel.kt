package com.scoutingnvf.gertiept.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.ProgramsBundle
import com.scoutingnvf.gertiept.model.RolePermission
import com.scoutingnvf.gertiept.model.ScoreAuditLog
import com.scoutingnvf.gertiept.model.ScoreEntry
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.Subcamp
import com.scoutingnvf.gertiept.model.SubcampsBundle
import com.scoutingnvf.gertiept.model.WeightsBundle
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

sealed interface LoginResult {
    data class Success(val user: JuryMember) : LoginResult
    data class MustChangePin(val user: JuryMember) : LoginResult
    data class Error(val message: String) : LoginResult
}

class CampViewModel : ViewModel() {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private var prefs: SharedPreferences? = null
    private var userSelectedEditionId: String? = null

    // Geregistreerde gebruikers (juryleden & beheerder)
    private val _users = MutableStateFlow<List<JuryMember>>(SampleData.defaultJuryMembers)
    val users: StateFlow<List<JuryMember>> = _users.asStateFlow()

    // Huidig ingelogde jurylid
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
            db.collection("systemConfig").document("activeEdition").set(mapOf("activeEditionId" to currentId, "isLeaderboardVisible" to visible), com.google.firebase.firestore.SetOptions.merge())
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

    fun getDeviceId(): String {
        var id = prefs?.getString("device_id", null)
        if (id.isNullOrBlank()) {
            id = java.util.UUID.randomUUID().toString()
            prefs?.edit()?.putString("device_id", id)?.apply()
        }
        return id
    }

    private fun syncDeviceStatsToFirestore() {
        val now = System.currentTimeMillis()
        if (now - lastSyncDeviceStatsTime < 5000L) return
        lastSyncDeviceStatsTime = now

        val edId = _activeEditionId.value
        if (edId.isBlank()) return

        val user = _currentJuryMember.value
        val name = user?.name ?: "Toestel"
        val role = user?.role ?: ""
        val deviceName = if (role.isNotBlank()) "$name ($role)" else name

        val stats = DeviceStats(
            id = getDeviceId(),
            deviceName = deviceName,
            readsCount = _firestoreReadsCount.value,
            writesCount = _firestoreWritesCount.value,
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
        if (edId.isBlank()) return
        try {
            db.collection("editions").document(edId)
                .collection("deviceStats")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null) {
                        processSnapshotReads(snapshot)
                        val list = snapshot.toObjects(DeviceStats::class.java)
                        _allDeviceStats.value = list
                    }
                }
        } catch (_: Exception) {}
    }

    fun checkAndResetDailyCounters() {
        val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val lastSavedDate = prefs?.getString("firestore_counters_date", "")

        if (lastSavedDate != todayDateStr) {
            _firestoreReadsCount.value = 0L
            _firestoreWritesCount.value = 0L
            prefs?.edit()?.apply {
                putString("firestore_counters_date", todayDateStr)
                putLong("firestore_reads_count", 0L)
                putLong("firestore_writes_count", 0L)
                apply()
            }
            val edId = _activeEditionId.value
            if (edId.isNotBlank()) {
                try {
                    db.collection("editions").document(edId)
                        .collection("deviceStats").document(getDeviceId())
                        .set(DeviceStats(id = getDeviceId(), deviceName = _currentJuryMember.value?.name ?: "Toestel", readsCount = 0L, writesCount = 0L, lastUpdatedTimestamp = System.currentTimeMillis()))
                } catch (_: Exception) {}
            }
        }
    }

    fun resetFirestoreCounters() {
        _firestoreReadsCount.value = 0L
        _firestoreWritesCount.value = 0L
        prefs?.edit()?.putLong("firestore_reads_count", 0L)?.putLong("firestore_writes_count", 0L)?.apply()

        val edId = _activeEditionId.value
        if (edId.isNotBlank()) {
            try {
                db.collection("editions").document(edId)
                    .collection("deviceStats").document(getDeviceId())
                    .set(DeviceStats(id = getDeviceId(), deviceName = _currentJuryMember.value?.name ?: "Toestel", readsCount = 0L, writesCount = 0L))
            } catch (_: Exception) {}
        }
    }

    private fun incrementReads(count: Int) {
        if (count <= 0) return
        _firestoreReadsCount.update { current ->
            val updated = current + count
            prefs?.edit()?.putLong("firestore_reads_count", updated)?.apply()
            updated
        }
        syncDeviceStatsToFirestore()
    }

    private fun incrementWrites(count: Int = 1) {
        if (count <= 0) return
        _firestoreWritesCount.update { current ->
            val updated = current + count
            prefs?.edit()?.putLong("firestore_writes_count", updated)?.apply()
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

    init {
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
            db.firestoreSettings = settings
        } catch (_: Exception) {
            // Instellingen reeds geconfigureerd
        }

        try {
            startRealtimeSync()
        } catch (_: Exception) {
            // Fallback naar SampleData indien Firestore niet bereikbaar is
        }
    }

    fun initSessionPersistence(context: Context) {
        prefs = context.getSharedPreferences("gertie_session", Context.MODE_PRIVATE)
        val savedUserId = prefs?.getString("logged_in_user_id", null)
        val savedEditionId = prefs?.getString("active_edition_id", null)

        if (!savedEditionId.isNullOrBlank()) {
            userSelectedEditionId = savedEditionId
            _activeEditionId.value = savedEditionId
        }

        _auditNotificationsEnabled.value = prefs?.getBoolean("audit_notifications_enabled", true) ?: true
        _auditLoggingEnabled.value = prefs?.getBoolean("audit_logging_enabled", true) ?: true

        checkAndResetDailyCounters()
        _firestoreReadsCount.value = prefs?.getLong("firestore_reads_count", 0L) ?: 0L
        _firestoreWritesCount.value = prefs?.getLong("firestore_writes_count", 0L) ?: 0L

        if (!savedUserId.isNullOrBlank()) {
            val user = _users.value.find { it.id == savedUserId }
            if (user != null) {
                _currentJuryMember.value = user
            } else {
                val temporaryUser = JuryMember(
                    id = savedUserId,
                    name = prefs?.getString("logged_in_user_name", "Beheerder") ?: "Beheerder",
                    role = prefs?.getString("logged_in_user_role", "OrganisatieTeam") ?: "OrganisatieTeam",
                    isAdmin = prefs?.getBoolean("logged_in_user_is_admin", true) ?: true,
                    mustChangePin = false
                )
                _currentJuryMember.value = temporaryUser
            }
            if (_activeEditionId.value.isNotBlank()) {
                listenToActiveEditionSubcollections(_activeEditionId.value)
            }
        }
    }

    // --- Firestore Realtime Sync Startup ---
    private fun startRealtimeSync() {
        // 1. Luister naar Gebruikers
        db.collection("users").addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            try {
                if (snapshot != null && !snapshot.isEmpty) {
                    processSnapshotReads(snapshot)
                    val list: List<JuryMember> = snapshot.toObjects(JuryMember::class.java)
                    if (list.isNotEmpty()) {
                        _users.value = list
                        val savedUserId = prefs?.getString("logged_in_user_id", null)
                        if (!savedUserId.isNullOrBlank() && _currentJuryMember.value == null) {
                            val savedUser = list.find { it.id == savedUserId }
                            if (savedUser != null) {
                                _currentJuryMember.value = savedUser
                            }
                        }
                    }
                } else if (snapshot != null && snapshot.isEmpty) {
                    SampleData.defaultJuryMembers.forEach { user ->
                        db.collection("users").document(user.id).set(user)
                        incrementWrites(1)
                    }
                }
            } catch (_: Exception) {}
        }

        // 2. Luister naar Rollen & Rechten
        db.collection("rolePermissions").addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            try {
                if (snapshot != null && !snapshot.isEmpty) {
                    processSnapshotReads(snapshot)
                    val list = snapshot.toObjects(RolePermission::class.java)
                    if (list.isNotEmpty()) _rolePermissions.value = list
                } else if (snapshot != null && snapshot.isEmpty) {
                    SampleData.defaultRolePermissions.forEach { perm ->
                        db.collection("rolePermissions").document(perm.roleName).set(perm)
                        incrementWrites(1)
                    }
                }
            } catch (_: Exception) {}
        }

        // 3. Luister naar Kamp-Edities
        db.collection("editions").addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            try {
                if (snapshot != null && !snapshot.isEmpty) {
                    processSnapshotReads(snapshot)
                    val list = snapshot.toObjects(CampEdition::class.java)
                    if (list.isNotEmpty()) {
                        _campEditions.value = list

                        val preferredId = userSelectedEditionId ?: prefs?.getString("active_edition_id", null) ?: _activeEditionId.value
                        val targetId = if (list.any { it.id == preferredId }) preferredId else list.first().id

                        if (_activeEditionId.value != targetId || activeEditionListeners.isEmpty()) {
                            _activeEditionId.value = targetId
                            val ed = list.find { it.id == targetId } ?: list.first()
                            syncActiveEditionState(ed)
                            listenToActiveEditionSubcollections(targetId)
                        }
                    }
                } else if (snapshot != null && snapshot.isEmpty) {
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

        // 4. Luister naar Wereldwijd Actief Kamp (systemConfig/activeEdition)
        db.collection("systemConfig").document("activeEdition").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            try {
                if (!snapshot.metadata.isFromCache) incrementReads(1)
                val globalActiveId = snapshot.getString("activeEditionId")
                if (!globalActiveId.isNullOrBlank() && globalActiveId != _activeEditionId.value) {
                    val list = _campEditions.value
                    if (list.any { it.id == globalActiveId }) {
                        _activeEditionId.value = globalActiveId
                        prefs?.edit()?.putString("active_edition_id", globalActiveId)?.apply()
                        val ed = list.find { it.id == globalActiveId }
                        if (ed != null) {
                            syncActiveEditionState(ed)
                        }
                        listenToActiveEditionSubcollections(globalActiveId)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private var lastSubcollectionEditionId: String? = null
    private var lastSubcollectionUserId: String? = null

    private fun listenToActiveEditionSubcollections(editionId: String) {
        if (editionId.isBlank()) return
        val user = _currentJuryMember.value
        val userId = user?.id ?: ""

        // Guard: Voorkom dat luisteraars bij opstarten 3x achter elkaar gesloopt en opnieuw ingesteld worden
        if (lastSubcollectionEditionId == editionId && lastSubcollectionUserId == userId && activeEditionListeners.isNotEmpty()) {
            return
        }

        lastSubcollectionEditionId = editionId
        lastSubcollectionUserId = userId

        activeEditionListeners.forEach { it.remove() }
        activeEditionListeners.clear()

        val edRef = db.collection("editions").document(editionId)
        val permission = getPermissionForUser(user)

        // 1. Subkampen (Gebundeld 1 read met fallback)
        activeEditionListeners.add(
            edRef.collection("data").document("subcamps").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                try {
                    if (!snapshot.metadata.isFromCache) incrementReads(1)
                    val bundle = snapshot.toObject(SubcampsBundle::class.java)
                    if (bundle != null && bundle.list.isNotEmpty()) {
                        _subcamps.value = bundle.list
                    } else if (_subcamps.value.isEmpty()) {
                        edRef.collection("subcamps").get().addOnSuccessListener { subSnap ->
                            if (subSnap != null && !subSnap.isEmpty) {
                                val list = subSnap.toObjects(Subcamp::class.java)
                                if (list.isNotEmpty()) _subcamps.value = list
                            }
                        }
                    }
                } catch (_: Exception) {}
            }
        )

        // 2. PaRoBa's (Inladen indien rechten voor PaRoBa's, Kookstaf, Jury of Admin)
        if (permission.canViewPatrols || permission.canViewScoutDetailsAndAllergies || permission.canViewJury || user?.role?.contains("Kook", ignoreCase = true) == true) {
            activeEditionListeners.add(
                edRef.collection("patrols").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        processSnapshotReads(snapshot)
                        val list = snapshot.toObjects(Patrol::class.java)
                        if (list.isNotEmpty()) _patrols.value = list
                    } catch (_: Exception) {}
                }
            )
        }

        // 3. Programma (Gebundeld 1 read met fallback)
        if (permission.canViewProgram) {
            activeEditionListeners.add(
                edRef.collection("data").document("schedule").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(ProgramsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _programs.value = bundle.list
                        } else if (_programs.value.isEmpty()) {
                            edRef.collection("programs").get().addOnSuccessListener { progSnap ->
                                if (progSnap != null && !progSnap.isEmpty) {
                                    _programs.value = progSnap.toObjects(Program::class.java)
                                } else if (_programs.value.isEmpty()) {
                                    _programs.value = SampleData.defaultPrograms
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
            )
        } else {
            _programs.value = emptyList()
        }

        // 4. Jury Gegevens (Aspecten, Scores, Sleutel gebundeld) - ALLEEN ALS GEBRUIKER JURY/ADMIN IS!
        if (permission.canViewJury) {
            activeEditionListeners.add(
                edRef.collection("data").document("aspects").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(AspectsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _aspects.value = bundle.list
                        } else if (_aspects.value.isEmpty()) {
                            edRef.collection("aspects").get().addOnSuccessListener { aspSnap ->
                                if (aspSnap != null && !aspSnap.isEmpty) {
                                    _aspects.value = aspSnap.toObjects(ScoringAspect::class.java)
                                } else if (_aspects.value.isEmpty()) {
                                    _aspects.value = SampleData.defaultAspects
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
            )

            activeEditionListeners.add(
                edRef.collection("data").document("weights").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        if (!snapshot.metadata.isFromCache) incrementReads(1)
                        val bundle = snapshot.toObject(WeightsBundle::class.java)
                        if (bundle != null && bundle.list.isNotEmpty()) {
                            _categoryWeights.value = bundle.list
                        } else if (_categoryWeights.value.isEmpty()) {
                            edRef.collection("categoryWeights").get().addOnSuccessListener { wSnap ->
                                if (wSnap != null && !wSnap.isEmpty) {
                                    _categoryWeights.value = wSnap.toObjects(CategoryWeight::class.java)
                                } else if (_categoryWeights.value.isEmpty()) {
                                    _categoryWeights.value = SampleData.defaultCategoryWeights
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

                        if (expandedScores.isNotEmpty()) {
                            val current = _scores.value
                            _scores.value = (expandedScores + current).distinctBy { "${it.patrolId}_${it.aspectId}_${it.judgeName}" }
                        }
                    } catch (_: Exception) {}
                }
            )

            activeEditionListeners.add(
                edRef.collection("scores").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        processSnapshotReads(snapshot)
                        val list = snapshot.toObjects(ScoreEntry::class.java)
                        if (list.isNotEmpty()) {
                            val current = _scores.value
                            _scores.value = (list + current).distinctBy { "${it.patrolId}_${it.aspectId}_${it.judgeName}" }
                        }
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

        // 5. Audit Logs (ALLEEN INLADEN ALS GEBRUIKER BEHEERDERSRECHTEN HEEFT)
        if (permission.canViewAdmin) {
            activeEditionListeners.add(
                edRef.collection("auditLogs").addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    try {
                        processSnapshotReads(snapshot)
                        val list = snapshot.toObjects(ScoreAuditLog::class.java)
                        _scoreAuditLogs.value = list.sortedByDescending { it.newSavedTimestamp }
                    } catch (_: Exception) {}
                }
            )
        } else {
            _scoreAuditLogs.value = emptyList()
        }

        // 6. Device Stats (Centraal Totaal over alle telefoons op het kamp)
        activeEditionListeners.add(
            edRef.collection("deviceStats").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                try {
                    processSnapshotReads(snapshot)
                    val list = snapshot.toObjects(DeviceStats::class.java)
                    _allDeviceStats.value = list
                } catch (_: Exception) {}
            }
        )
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
            if (edition.categoryWeights.isNotEmpty()) edRef.collection("data").document("weights").set(WeightsBundle(edition.categoryWeights))

            edition.subcamps.forEach { edRef.collection("subcamps").document(it.id).set(it) }
            edition.aspects.forEach { edRef.collection("aspects").document(it.id).set(it) }
            edition.programs.forEach { edRef.collection("programs").document(it.id).set(it) }
            edition.patrols.forEach { edRef.collection("patrols").document(it.id).set(it) }
            edition.scores.forEach { edRef.collection("scores").document(it.id).set(it) }
            edition.categoryWeights.forEach { edRef.collection("categoryWeights").document(it.categoryName).set(it) }
        } catch (_: Exception) {}
    }

    // --- Kamp-Edities Beheer ---
    fun selectCampEdition(editionId: String) {
        val edition = _campEditions.value.find { it.id == editionId } ?: return
        userSelectedEditionId = editionId
        _activeEditionId.value = editionId
        prefs?.edit()?.putString("active_edition_id", editionId)?.apply()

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

    // --- Authenticatie & Gebruikersbeheer ---
    fun login(name: String, pin: String): LoginResult {
        val trimmedName = name.trim()
        val user = _users.value.find { it.name.equals(trimmedName, ignoreCase = true) }
            ?: return LoginResult.Error("Gebruiker '$trimmedName' niet gevonden.\nVraag een beheerder om je toe te voegen.")

        if (user.pin != pin.trim()) {
            return LoginResult.Error("Onjuiste pincode voor ${user.name}.")
        }

        if (user.mustChangePin) {
            return LoginResult.MustChangePin(user)
        }

        _currentJuryMember.value = user
        prefs?.edit()?.apply {
            putString("logged_in_user_id", user.id)
            putString("logged_in_user_name", user.name)
            putString("logged_in_user_role", user.role)
            putBoolean("logged_in_user_is_admin", user.isAdmin)
            apply()
        }
        if (_activeEditionId.value.isNotBlank()) {
            listenToActiveEditionSubcollections(_activeEditionId.value)
        }
        return LoginResult.Success(user)
    }

    fun completePinChangeAndLogin(user: JuryMember, newPin: String): Boolean {
        if (newPin.isBlank() || newPin.trim() == "0000") {
            return false
        }
        val updatedUser = user.copy(pin = newPin.trim(), mustChangePin = false)
        _users.update { list ->
            list.map { if (it.id == user.id) updatedUser else it }
        }
        try {
            db.collection("users").document(updatedUser.id).set(updatedUser)
        } catch (_: Exception) {}
        _currentJuryMember.value = updatedUser
        prefs?.edit()?.apply {
            putString("logged_in_user_id", updatedUser.id)
            putString("logged_in_user_name", updatedUser.name)
            putString("logged_in_user_role", updatedUser.role)
            putBoolean("logged_in_user_is_admin", updatedUser.isAdmin)
            apply()
        }
        if (_activeEditionId.value.isNotBlank()) {
            listenToActiveEditionSubcollections(_activeEditionId.value)
        }
        return true
    }

    fun logout() {
        prefs?.edit()?.apply {
            remove("logged_in_user_id")
            remove("logged_in_user_name")
            remove("logged_in_user_role")
            remove("logged_in_user_is_admin")
            apply()
        }
        _currentJuryMember.value = null
        if (_activeEditionId.value.isNotBlank()) {
            listenToActiveEditionSubcollections(_activeEditionId.value)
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
        if (user == null) {
            return RolePermission(
                roleName = "Gast",
                canViewProgram = true,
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

    // --- Gebruikers Beheer ---
    fun addUser(
        name: String,
        role: String,
        isAdmin: Boolean = false,
        isJury: Boolean = role.contains("Jury", ignoreCase = true) || role.contains("Organisatie", ignoreCase = true) || isAdmin,
        initialPin: String = "0000"
    ): Result<Unit> {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) {
            return Result.failure(IllegalArgumentException("Naam mag niet leeg zijn"))
        }
        val exists = _users.value.any { it.name.equals(trimmedName, ignoreCase = true) }
        if (exists) {
            return Result.failure(IllegalArgumentException("Er bestaat al een gebruiker met de naam '$trimmedName'"))
        }

        val userRole = role.trim().ifBlank { if (isAdmin) "OrganisatieTeam" else "JuryTeam" }
        val colorHex = com.scoutingnvf.gertiept.model.getTeamColorHex(userRole)
        val computedIsAdmin = if (userRole.contains("Organisatie", ignoreCase = true)) isAdmin else false
        val computedIsJury = userRole.contains("Jury", ignoreCase = true) || userRole.contains("Organisatie", ignoreCase = true) || computedIsAdmin

        val newUser = JuryMember(
            name = trimmedName,
            role = userRole,
            pin = initialPin.trim().ifBlank { "0000" },
            isAdmin = computedIsAdmin,
            isJury = computedIsJury,
            mustChangePin = true,
            avatarColorHex = colorHex
        )
        _users.update { it + newUser }
        try {
            db.collection("users").document(newUser.id).set(newUser)
        } catch (_: Exception) {}
        return Result.success(Unit)
    }

    fun updateUser(updatedUser: JuryMember): Result<Unit> {
        val existing = _users.value.find { it.id == updatedUser.id }
        if (existing != null && existing.isAdmin && !updatedUser.isAdmin) {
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

    fun resetUserPin(userId: String) {
        val user = _users.value.find { it.id == userId } ?: return
        val updated = user.copy(pin = "0000", mustChangePin = true)
        _users.update { list ->
            list.map { if (it.id == userId) updated else it }
        }
        try {
            db.collection("users").document(userId).set(updated)
        } catch (_: Exception) {}
    }

    fun deleteUser(userId: String): Boolean {
        val current = _currentJuryMember.value
        if (current?.id == userId) {
            return false
        }
        val targetUser = _users.value.find { it.id == userId } ?: return false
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
            db.collection("editions").document(_activeEditionId.value).collection("subcamps").document(newSubcamp.id).set(newSubcamp)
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
            db.collection("editions").document(_activeEditionId.value).collection("subcamps").document(updated.id).set(updated)
        } catch (_: Exception) {}
    }

    fun deleteSubcamp(subcampId: String) {
        updateActiveEditionData { e ->
            e.copy(subcamps = e.subcamps.filterNot { it.id == subcampId })
        }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("subcamps").document(subcampId).delete()
        } catch (_: Exception) {}
    }

    fun resetSubcampsToDefault() {
        updateActiveEditionData { e -> e.copy(subcamps = SampleData.defaultSubcamps) }
        try {
            val subRef = db.collection("editions").document(_activeEditionId.value).collection("subcamps")
            SampleData.defaultSubcamps.forEach { subRef.document(it.id).set(it) }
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
                val progRef = db.collection("editions").document(_activeEditionId.value).collection("programs")
                if (replaceExisting) {
                    current.forEach { old ->
                        if (parsed.none { it.id == old.id }) {
                            progRef.document(old.id).delete()
                        }
                    }
                }
                parsed.forEach { progRef.document(it.id).set(it) }
            } catch (_: Exception) {}
        }
        return parsed.size
    }

    fun addProgram(program: Program) {
        updateActiveEditionData { e -> e.copy(programs = e.programs + program) }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("programs").document(program.id).set(program)
        } catch (_: Exception) {}
    }

    fun updateProgram(program: Program) {
        updateActiveEditionData { e ->
            e.copy(programs = e.programs.map { if (it.id == program.id) program else it })
        }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("programs").document(program.id).set(program)
        } catch (_: Exception) {}
    }

    fun deleteProgram(programId: String) {
        updateActiveEditionData { e ->
            e.copy(programs = e.programs.filterNot { it.id == programId })
        }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("programs").document(programId).delete()
        } catch (_: Exception) {}
    }

    fun clearAllPrograms() {
        val current = _programs.value
        updateActiveEditionData { e -> e.copy(programs = emptyList()) }
        try {
            val progRef = db.collection("editions").document(_activeEditionId.value).collection("programs")
            current.forEach { progRef.document(it.id).delete() }
        } catch (_: Exception) {}
    }

    fun resetProgramToDefault() {
        val current = _programs.value
        updateActiveEditionData { e -> e.copy(programs = SampleData.defaultPrograms) }
        try {
            val progRef = db.collection("editions").document(_activeEditionId.value).collection("programs")
            current.forEach { old ->
                if (SampleData.defaultPrograms.none { it.id == old.id }) {
                    progRef.document(old.id).delete()
                }
            }
            SampleData.defaultPrograms.forEach { progRef.document(it.id).set(it) }
        } catch (_: Exception) {}
    }

    // --- Onderdelenbeheer ---
    fun addAspect(aspect: ScoringAspect) {
        updateActiveEditionData { e -> e.copy(aspects = e.aspects + aspect) }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("aspects").document(aspect.id).set(aspect)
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
            db.collection("editions").document(_activeEditionId.value).collection("aspects").document(aspectId).delete()
        } catch (_: Exception) {}
    }

    fun resetAspectsToDefault() {
        val current = _aspects.value
        updateActiveEditionData { e -> e.copy(aspects = SampleData.defaultAspects) }
        try {
            val aspRef = db.collection("editions").document(_activeEditionId.value).collection("aspects")
            current.forEach { old ->
                if (SampleData.defaultAspects.none { it.id == old.id }) {
                    aspRef.document(old.id).delete()
                }
            }
            SampleData.defaultAspects.forEach { aspRef.document(it.id).set(it) }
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
                val aspRef = db.collection("editions").document(edId).collection("aspects")
                if (replaceExisting) {
                    currentAspects.forEach { old ->
                        if (parsedAspects.none { it.id == old.id }) {
                            aspRef.document(old.id).delete()
                        }
                    }
                }
                parsedAspects.forEach { aspRef.document(it.id).set(it) }

                if (newPatrols.isNotEmpty()) {
                    val patRef = db.collection("editions").document(edId).collection("patrols")
                    newPatrols.forEach { patRef.document(it.id).set(it) }
                }

                if (parsedScores.isNotEmpty()) {
                    val scoreRef = db.collection("editions").document(edId).collection("scores")
                    parsedScores.forEach { scoreRef.document(it.id).set(it) }
                }
            } catch (_: Exception) {}
        }
        return parsedAspects.size
    }

    // --- Patrouillebeheer ---
    fun addPatrol(patrol: Patrol) {
        updateActiveEditionData { e -> e.copy(patrols = e.patrols + patrol) }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("patrols").document(patrol.id).set(patrol)
        } catch (_: Exception) {}
    }

    fun updatePatrol(patrol: Patrol) {
        updateActiveEditionData { e ->
            e.copy(patrols = e.patrols.map { if (it.id == patrol.id) patrol else it })
        }
        try {
            db.collection("editions").document(_activeEditionId.value).collection("patrols").document(patrol.id).set(patrol)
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
            db.collection("editions").document(_activeEditionId.value).collection("patrols").document(patrolId).delete()
        } catch (_: Exception) {}
    }

    fun resetPatrolsToDefault() {
        val current = _patrols.value
        updateActiveEditionData { e -> e.copy(patrols = SampleData.defaultPatrols) }
        try {
            val patRef = db.collection("editions").document(_activeEditionId.value).collection("patrols")
            current.forEach { old ->
                if (SampleData.defaultPatrols.none { it.id == old.id }) {
                    patRef.document(old.id).delete()
                }
            }
            SampleData.defaultPatrols.forEach { patRef.document(it.id).set(it) }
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

                if (subcampsChanged) {
                    edRef.collection("data").document("subcamps").set(SubcampsBundle(currentSubcamps))
                    currentSubcamps.forEach { edRef.collection("subcamps").document(it.id).set(it) }
                }
            } catch (_: Exception) {}
        }
        return parsed.size
    }

    // --- Sleutel & Gewichten Beheer ---
    fun updateAllCategoryWeights(weights: List<CategoryWeight>) {
        updateActiveEditionData { e -> e.copy(categoryWeights = weights) }
        try {
            val cwRef = db.collection("editions").document(_activeEditionId.value).collection("categoryWeights")
            weights.forEach { cwRef.document(it.categoryName).set(it) }
        } catch (_: Exception) {}
        recalculateAllTotalScores()
    }

    fun resetCategoryWeightsToDefault() {
        val current = _categoryWeights.value
        updateActiveEditionData { e -> e.copy(categoryWeights = SampleData.defaultCategoryWeights) }
        try {
            val cwRef = db.collection("editions").document(_activeEditionId.value).collection("categoryWeights")
            current.forEach { old ->
                if (SampleData.defaultCategoryWeights.none { it.categoryName == old.categoryName }) {
                    cwRef.document(old.categoryName).delete()
                }
            }
            SampleData.defaultCategoryWeights.forEach { cwRef.document(it.categoryName).set(it) }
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
            firstSavedTimestamp = now
        )

        val newScoreEntries = momentScoresMap.map { (aspectId, pair) ->
            ScoreEntry(
                id = "${docId}_${aspectId}",
                patrolId = patrolId,
                aspectId = aspectId,
                judgeName = judgeName,
                points = pair.first,
                notes = pair.second,
                timestamp = now,
                firstSavedTimestamp = now
            )
        }

        _scores.update { current ->
            val filtered = current.filterNot { s -> s.patrolId == patrolId && momentScoresMap.containsKey(s.aspectId) && s.judgeName == judgeName }
            filtered + newScoreEntries
        }

        try {
            db.collection("editions")
                .document(_activeEditionId.value)
                .collection("momentScores")
                .document(docId)
                .set(momentEntry)
            incrementWrites(1)
        } catch (_: Exception) {}

        recalculateAllTotalScores()
    }

    fun submitScore(patrolId: String, aspectId: String, points: Int, notes: String) {
        val judgeName = _currentJuryMember.value?.name ?: "Anoniem"
        val aspect = _aspects.value.find { it.id == aspectId }
        val juryMoment = aspect?.juryMoment?.trim()?.ifBlank { "Algemeen" } ?: "Algemeen"
        
        submitMomentScores(patrolId, juryMoment, mapOf(aspectId to Pair(points, notes)))
    }

    fun toggleAuditNotifications(enabled: Boolean) {
        _auditNotificationsEnabled.value = enabled
        prefs?.edit()?.putBoolean("audit_notifications_enabled", enabled)?.apply()
    }

    fun toggleAuditLogging(enabled: Boolean) {
        _auditLoggingEnabled.value = enabled
        prefs?.edit()?.putBoolean("audit_logging_enabled", enabled)?.apply()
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
        activeEditionListeners.forEach { it.remove() }
        activeEditionListeners.clear()
    }
}
