package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConfig
import com.example.data.FirebaseLazy
import com.example.data.LeaderboardEntry
import com.example.data.MapConfig
import com.example.data.MatchJoin
import com.example.data.PaymentRecord
import com.example.data.PlayerPayoutInput
import com.example.data.RoomSecret
import com.example.data.SmsAnnouncement
import com.example.data.TournamentMapType
import com.example.data.TournamentMatch
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.authStateFlow
import com.example.data.isNetworkCurrentlyAvailable
import com.example.data.isPrimaryAdminEmail
import com.example.data.observeNetworkConnectivity
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TournamentViewModel(
    context: Context
) : ViewModel() {

    private val appContext = context.applicationContext

    private val _isFirebaseAvailable = MutableStateFlow(FirebaseLazy.isAvailable(appContext))
    val isFirebaseAvailable: StateFlow<Boolean> = _isFirebaseAvailable.asStateFlow()

    val isNetworkOnline: StateFlow<Boolean> = observeNetworkConnectivity(appContext)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = isNetworkCurrentlyAvailable(appContext)
        )

    private val _currentUser = MutableStateFlow<FirebaseUser?>(
        FirebaseLazy.authOrNull(appContext)?.currentUser
    )
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    val isSignedIn: StateFlow<Boolean> = _currentUser
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _currentUser.value != null)

    val currentUserId: StateFlow<String?> = _currentUser
        .map { it?.uid }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _currentUser.value?.uid)

    val currentUserEmail: StateFlow<String?> = _currentUser
        .map { it?.email }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _currentUser.value?.email)

    val currentUserDisplayName: StateFlow<String> = _currentUser
        .map { it?.displayName.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _currentUser.value?.displayName.orEmpty())

    private val _isAdmin = MutableStateFlow(
        isPrimaryAdminEmail(_currentUser.value?.email)
    )
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isSyncError = MutableStateFlow(false)
    val isSyncError: StateFlow<Boolean> = _isSyncError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private data class RepoSession(
        val repository: TournamentRepository,
        val userId: String,
        val email: String?
    )

    private val lazyRepository: TournamentRepository? by lazy {
        val db = FirebaseLazy.firestoreOrNull(appContext)
        val auth = FirebaseLazy.authOrNull(appContext)
        if (db != null && auth != null) TournamentRepository(db, auth) else null
    }

    private val repoSessionFlow: StateFlow<RepoSession?> = _currentUser
        .map { user ->
            if (user == null) {
                null
            } else {
                val repo = lazyRepository
                if (repo != null) RepoSession(repo, user.uid, user.email) else null
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = _currentUser.value?.let { user ->
                lazyRepository?.let { repo -> RepoSession(repo, user.uid, user.email) }
            }
        )

    init {
        val auth = FirebaseLazy.authOrNull(appContext)
        if (auth != null) {
            _isFirebaseAvailable.value = true
            viewModelScope.launch {
                auth.authStateFlow()
                    .onStart { emit(auth.currentUser) }
                    .collect { user ->
                        _currentUser.value = user
                        if (user == null) {
                            _isAdmin.value = false
                            _isSyncError.value = false
                        } else {
                            _isAdmin.value = isPrimaryAdminEmail(user.email)
                            val repo = lazyRepository
                            if (repo != null) {
                                val admin = runCatching {
                                    repo.checkIsAdmin(user.uid, user.email)
                                }.getOrDefault(isPrimaryAdminEmail(user.email))
                                _isAdmin.value = admin
                                if (admin) {
                                    runCatching { repo.ensureDefaultConfigsIfAdmin() }
                                }
                            }
                        }
                    }
            }
        }
    }

    fun refreshAuthState() {
        val available = FirebaseLazy.isAvailable(appContext)
        _isFirebaseAvailable.value = available
        val auth = if (available) FirebaseLazy.authOrNull(appContext) else null
        _currentUser.value = auth?.currentUser
    }

    private fun <T> observeOrDefault(
        label: String,
        fallback: T,
        streamFactory: (RepoSession) -> Flow<T>
    ): StateFlow<UiState<T>> {
        return repoSessionFlow
            .flatMapLatest { session ->
                if (session == null) {
                    flowOf(UiState.Success(fallback))
                } else {
                    streamFactory(session)
                        .map<T, UiState<T>> {
                            _isSyncError.value = false
                            UiState.Success(it)
                        }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w("TournamentVM", "Error observing $label", rootError)
                            _isSyncError.value = true
                            emit(UiState.Success(fallback))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(fallback)
            )
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        observeOrDefault("profile", null) { it.repository.observeUserProfile(it.userId) }

    val appConfigState: StateFlow<UiState<AppConfig>> =
        observeOrDefault("appConfig", AppConfig()) { it.repository.observeAppConfig() }

    val mapConfigsState: StateFlow<UiState<List<MapConfig>>> =
        observeOrDefault("mapConfigs", emptyList()) { it.repository.observeMapConfigs() }

    // Real matches ONLY from Firestore when Firebase is connected; never show fake matches.
    val matchesState: StateFlow<UiState<List<TournamentMatch>>> =
        observeOrDefault("matches", emptyList()) { it.repository.observeMatches() }

    val userJoinsState: StateFlow<UiState<List<MatchJoin>>> =
        observeOrDefault("userJoins", emptyList()) { it.repository.observeUserJoins(it.userId) }

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        observeOrDefault("leaderboard", emptyList()) { it.repository.observeLeaderboard() }

    val userPaymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        observeOrDefault("userPayments", emptyList()) { it.repository.observeUserPayments(it.userId) }

    val announcementsState: StateFlow<UiState<List<SmsAnnouncement>>> =
        observeOrDefault("announcements", emptyList()) { it.repository.observeAnnouncements() }

    val allUsersState: StateFlow<UiState<List<UserProfile>>> by lazy {
        observeOrDefault("allUsers", emptyList()) { it.repository.observeAllUsers() }
    }

    val allJoinsState: StateFlow<UiState<List<MatchJoin>>> by lazy {
        observeOrDefault("allJoins", emptyList()) { it.repository.observeAllJoins() }
    }

    val allPaymentsState: StateFlow<UiState<List<PaymentRecord>>> by lazy {
        observeOrDefault("allPayments", emptyList()) { it.repository.observeAllPayments() }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    private fun activeRepoOrNotify(): TournamentRepository? {
        if (!_isFirebaseAvailable.value) {
            _statusMessage.value = "Offline Mode: Firebase abhi connected nahi hai. Real data Firebase judne ke baad chalega."
            return null
        }
        if (_currentUser.value == null) {
            _statusMessage.value = "Pehle Gmail se Sign In karein."
            return null
        }
        val repo = lazyRepository
        if (repo == null) {
            _statusMessage.value = "Firebase abhi unavailable hai."
        }
        return repo
    }

    private fun runAction(
        successMessage: String,
        block: suspend (TournamentRepository) -> Result<Unit>,
        onSuccess: () -> Unit = {}
    ) {
        val repo = activeRepoOrNotify() ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = runCatching { block(repo) }
                .getOrElse { Result.failure(it) }
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = successMessage
                onSuccess()
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Action failed"
            }
        }
    }

    fun registerOrUpdateProfile(
        fullName: String,
        mobileNumber: String,
        email: String,
        country: String,
        ffName: String,
        ffUid: String,
        passcode: String,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = "Profile saved!",
            block = { repo ->
                repo.registerOrUpdateProfile(
                    fullName = fullName,
                    mobileNumber = mobileNumber,
                    email = email,
                    country = country,
                    ffName = ffName,
                    ffUid = ffUid,
                    passcode = passcode,
                    isAdminAccount = _isAdmin.value
                )
            },
            onSuccess = onSuccess
        )
    }

    fun updateMapConfig(
        mapType: TournamentMapType,
        title: String,
        subtitleText: String,
        entryFee: Long,
        prizePool: Long,
        perKill: Long,
        matchTime: String,
        thumbnailBase64: String,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = "${mapType.displayTitle} updated!",
            block = { repo ->
                repo.updateMapConfig(
                    mapId = mapType.id,
                    mapType = mapType.displayTitle,
                    title = title,
                    subtitleText = subtitleText,
                    entryFee = entryFee,
                    prizePool = prizePool,
                    perKill = perKill,
                    matchTime = matchTime,
                    thumbnailBase64 = thumbnailBase64,
                    sortOrder = mapType.ordinal.toLong()
                )
            },
            onSuccess = onSuccess
        )
    }

    fun createOrUpdateMatch(
        existingMatch: TournamentMatch?,
        mapType: String,
        title: String,
        mapName: String,
        priceList: String,
        entryFee: Long,
        prizePool: Long,
        winnerPrize: Long,
        runnerUpPrize: Long,
        perKill: Long,
        rankPrizes: List<Long>,
        matchTime: String,
        matchDate: String,
        startAtMillis: Long,
        mode: String,
        maxPlayers: Long,
        roomId: String,
        roomPassword: String,
        thumbnailBase64: String,
        statusOverride: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = if (existingMatch == null) "Match room created!" else "Match room updated!",
            block = { repo ->
                repo.createOrUpdateMatch(
                    existingMatchId = existingMatch?.id,
                    existingCreatedAt = existingMatch?.createdAt,
                    existingJoinedCount = existingMatch?.joinedCount ?: 0L,
                    existingJoinedPlayerNames = existingMatch?.joinedPlayerNames.orEmpty(),
                    existingStatus = existingMatch?.status,
                    existingRoomReleased = existingMatch?.roomReleased ?: false,
                    mapType = mapType,
                    title = title,
                    mapName = mapName,
                    priceList = priceList,
                    entryFee = entryFee,
                    prizePool = prizePool,
                    winnerPrize = winnerPrize,
                    runnerUpPrize = runnerUpPrize,
                    perKill = perKill,
                    rankPrizes = rankPrizes,
                    matchTime = matchTime,
                    matchDate = matchDate,
                    startAtMillis = startAtMillis,
                    mode = mode,
                    maxPlayers = maxPlayers,
                    roomId = roomId,
                    roomPassword = roomPassword,
                    thumbnailBase64 = thumbnailBase64,
                    statusOverride = statusOverride
                )
            },
            onSuccess = onSuccess
        )
    }

    fun markMatchCompleted(matchId: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "Match moved to Completed! Open Completed -> Player Payment to pay players.",
            block = { repo -> repo.markMatchCompleted(matchId) },
            onSuccess = onSuccess
        )
    }

    fun releaseRoomIdOneClick(
        matchId: String,
        roomId: String,
        roomPassword: String,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = "Room ID released to all joined players!",
            block = { repo -> repo.releaseRoomIdOneClick(matchId, roomId, roomPassword) },
            onSuccess = onSuccess
        )
    }

    fun fetchRoomSecret(matchId: String, onResult: (RoomSecret?) -> Unit) {
        val repo = activeRepoOrNotify() ?: return
        viewModelScope.launch {
            val res = runCatching { repo.getRoomSecret(matchId) }
                .getOrElse { Result.failure(it) }
            res.onSuccess { onResult(it) }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Room credentials unavailable" }
        }
    }

    fun observeRoomSecret(matchId: String): Flow<RoomSecret?> {
        val repo = lazyRepository ?: return flowOf(null)
        if (_currentUser.value == null) return flowOf(null)
        return repo.observeRoomSecret(matchId).catch { emit(null) }
    }

    fun joinMatch(
        match: TournamentMatch,
        ffName: String,
        ffUid: String,
        onSuccess: () -> Unit = {}
    ) {
        val msg = if (match.entryFee > 0L) {
            "Successfully Joined ${match.title}! ₹${match.entryFee} Admin Wallet me bhej diya gaya."
        } else {
            "Successfully Joined ${match.title}!"
        }
        runAction(
            successMessage = msg,
            block = { repo -> repo.joinMatch(match, ffName, ffUid) },
            onSuccess = onSuccess
        )
    }

    fun addMoney(amount: Long, upiRefNote: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "₹$amount credited to wallet!",
            block = { repo -> repo.addMoney(_isAdmin.value, amount, upiRefNote) },
            onSuccess = onSuccess
        )
    }

    fun withdrawMoney(amount: Long, method: String, details: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "₹$amount withdrawn via $method!",
            block = { repo -> repo.withdrawMoney(_isAdmin.value, amount, method, details) },
            onSuccess = onSuccess
        )
    }

    fun payToAdmin(amount: Long, note: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "Paid ₹$amount to Admin Wallet!",
            block = { repo -> repo.payToAdmin(amount, note) },
            onSuccess = onSuccess
        )
    }

    fun payAllPlayersOneClick(
        match: TournamentMatch,
        payouts: List<PlayerPayoutInput>,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = "All player payouts completed!",
            block = { repo -> repo.payAllPlayersOneClick(match, payouts) },
            onSuccess = onSuccess
        )
    }

    fun sendMoneyToPlayerByGmail(
        targetEmail: String,
        amount: Long,
        note: String,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = "₹$amount sent to $targetEmail wallet!",
            block = { repo -> repo.sendMoneyToPlayerByGmail(targetEmail, amount, note) },
            onSuccess = onSuccess
        )
    }

    fun updateAppConfig(
        ownerName: String,
        ownerTitle: String,
        ownerDpBase64: String,
        upiId: String,
        qrBase64: String,
        qrCaption: String,
        importantNotice: String,
        adminWalletEmail: String = "badalffx1m@gmail.com",
        tournamentRules: String = com.example.data.DEFAULT_TOURNAMENT_RULES,
        onSuccess: () -> Unit = {}
    ) {
        runAction(
            successMessage = "Tournament settings updated!",
            block = { repo ->
                repo.updateAppConfig(
                    ownerName = ownerName,
                    ownerTitle = ownerTitle,
                    ownerDpBase64 = ownerDpBase64,
                    upiId = upiId,
                    qrBase64 = qrBase64,
                    qrCaption = qrCaption,
                    importantNotice = importantNotice,
                    adminWalletEmail = adminWalletEmail,
                    tournamentRules = tournamentRules
                )
            },
            onSuccess = onSuccess
        )
    }

    fun createAdminInvite(email: String, fullName: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "Admin account invite saved for $email!",
            block = { repo -> repo.createAdminInvite(email, fullName) },
            onSuccess = onSuccess
        )
    }

    fun sendMembersSms(title: String, message: String, recipientCount: Int, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "Broadcast sent to all members!",
            block = { repo -> repo.sendMembersSms(title, message, recipientCount) },
            onSuccess = onSuccess
        )
    }
}
