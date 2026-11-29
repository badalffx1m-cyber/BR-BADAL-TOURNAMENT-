package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConfig
import com.example.data.LeaderboardEntry
import com.example.data.MapConfig
import com.example.data.MatchJoin
import com.example.data.PaymentRecord
import com.example.data.PlayerPayoutInput
import com.example.data.isPrimaryAdminEmail
import com.example.data.RoomSecret
import com.example.data.SmsAnnouncement
import com.example.data.TournamentMapType
import com.example.data.TournamentMatch
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TournamentViewModel(
    private val repository: TournamentRepository,
    val currentUserId: String,
    val currentUserEmail: String?
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(
        isPrimaryAdminEmail(currentUserEmail)
    )
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUserId, currentUserEmail)
            _isAdmin.value = admin
            if (admin) {
                repository.ensureDefaultConfigsIfAdmin()
            }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("TournamentVM", "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("profile")

    val appConfigState: StateFlow<UiState<AppConfig>> =
        repository.observeAppConfig().toUiState("appConfig")

    val mapConfigsState: StateFlow<UiState<List<MapConfig>>> =
        repository.observeMapConfigs().toUiState("mapConfigs")

    val matchesState: StateFlow<UiState<List<TournamentMatch>>> =
        repository.observeMatches().toUiState("matches")

    val userJoinsState: StateFlow<UiState<List<MatchJoin>>> =
        repository.observeUserJoins(currentUserId).toUiState("userJoins")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard().toUiState("leaderboard")

    val userPaymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observeUserPayments(currentUserId).toUiState("userPayments")

    val announcementsState: StateFlow<UiState<List<SmsAnnouncement>>> =
        repository.observeAnnouncements().toUiState("announcements")

    // Admin-only streams (observed when Admin UI opens or admin role confirmed)
    val allUsersState: StateFlow<UiState<List<UserProfile>>> by lazy {
        repository.observeAllUsers().toUiState("allUsers")
    }

    val allJoinsState: StateFlow<UiState<List<MatchJoin>>> by lazy {
        repository.observeAllJoins().toUiState("allJoins")
    }

    val allPaymentsState: StateFlow<UiState<List<PaymentRecord>>> by lazy {
        repository.observeAllPayments().toUiState("allPayments")
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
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
            block = {
                repository.registerOrUpdateProfile(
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
            block = {
                repository.updateMapConfig(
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
            block = {
                repository.createOrUpdateMatch(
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
            block = { repository.markMatchCompleted(matchId) },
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
            block = { repository.releaseRoomIdOneClick(matchId, roomId, roomPassword) },
            onSuccess = onSuccess
        )
    }

    fun fetchRoomSecret(matchId: String, onResult: (RoomSecret?) -> Unit) {
        viewModelScope.launch {
            val res = repository.getRoomSecret(matchId)
            res.onSuccess { onResult(it) }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Room credentials unavailable" }
        }
    }

    fun observeRoomSecret(matchId: String): Flow<RoomSecret?> =
        repository.observeRoomSecret(matchId)
            .catch { emit(null) }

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
            block = { repository.joinMatch(match, ffName, ffUid) },
            onSuccess = onSuccess
        )
    }

    fun addMoney(amount: Long, upiRefNote: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "₹$amount credited to wallet!",
            block = { repository.addMoney(_isAdmin.value, amount, upiRefNote) },
            onSuccess = onSuccess
        )
    }

    fun withdrawMoney(amount: Long, method: String, details: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "₹$amount withdrawn via $method!",
            block = { repository.withdrawMoney(_isAdmin.value, amount, method, details) },
            onSuccess = onSuccess
        )
    }

    fun payToAdmin(amount: Long, note: String, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "Paid ₹$amount to Admin Wallet!",
            block = { repository.payToAdmin(amount, note) },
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
            block = { repository.payAllPlayersOneClick(match, payouts) },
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
            block = { repository.sendMoneyToPlayerByGmail(targetEmail, amount, note) },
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
            block = {
                repository.updateAppConfig(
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
            block = { repository.createAdminInvite(email, fullName) },
            onSuccess = onSuccess
        )
    }

    fun sendMembersSms(title: String, message: String, recipientCount: Int, onSuccess: () -> Unit = {}) {
        runAction(
            successMessage = "Broadcast sent to all members!",
            block = { repository.sendMembersSms(title, message, recipientCount) },
            onSuccess = onSuccess
        )
    }
}
