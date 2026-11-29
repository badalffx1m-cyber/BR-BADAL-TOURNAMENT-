package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class PlayerPayoutInput(
    val joinId: String,
    val userId: String,
    val ffName: String,
    val kills: Long,
    val position: Long,
    val prizeAmount: Long
)

class TournamentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    constructor(context: Context) : this(
        db = requireNotNull(FirebaseLazy.firestoreOrNull(context)) {
            "FirebaseFirestore is not initialized."
        },
        auth = requireNotNull(FirebaseLazy.authOrNull(context)) {
            "FirebaseAuth is not initialized."
        }
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(operation: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(exceptionToLog, operation, path)
            }
            throw error
        }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "Users/$userId"
        emitAll(
            db.collection("Users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "Users"
        emitAll(
            db.collection("Users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "Leaderboard"
        emitAll(
            db.collection("Leaderboard")
                .whereEqualTo("seasonId", "active")
                .snapshots()
                .map { it.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeMatches(): Flow<List<TournamentMatch>> = flow {
        val uid = requireUserId()
        val path = "Matches"
        emitAll(
            db.collection("Matches")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { it.toObjects(TournamentMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeUserJoins(userId: String): Flow<List<MatchJoin>> = flow {
        val uid = requireUserId()
        val path = "Joins"
        emitAll(
            db.collection("Joins")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { it.toObjects(MatchJoin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllJoins(): Flow<List<MatchJoin>> = flow {
        val uid = requireUserId()
        val path = "Joins"
        emitAll(
            db.collection("Joins")
                .snapshots()
                .map { it.toObjects(MatchJoin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeUserPayments(userId: String): Flow<List<PaymentRecord>> = flow {
        val uid = requireUserId()
        val path = "Payments"
        emitAll(
            db.collection("Payments")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { it.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllPayments(): Flow<List<PaymentRecord>> = flow {
        val uid = requireUserId()
        val path = "Payments"
        emitAll(
            db.collection("Payments")
                .snapshots()
                .map { it.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val uid = requireUserId()
        val path = "AppConfig/tournament"
        emitAll(
            db.collection("AppConfig").document("tournament")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppConfig()
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    fun observeMapConfigs(): Flow<List<MapConfig>> = flow {
        val uid = requireUserId()
        val path = "MapConfigs"
        emitAll(
            db.collection("MapConfigs")
                .whereEqualTo("active", true)
                .snapshots()
                .map { it.toObjects(MapConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAnnouncements(): Flow<List<SmsAnnouncement>> = flow {
        val uid = requireUserId()
        val path = "SmsAnnouncements"
        emitAll(
            db.collection("SmsAnnouncements")
                .whereEqualTo("audience", "all")
                .snapshots()
                .map { it.toObjects(SmsAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun checkIsAdmin(uid: String, email: String?): Boolean {
        if (isPrimaryAdminEmail(email) && auth.currentUser?.isEmailVerified == true) {
            return true
        }
        return try {
            val adminDoc = db.collection("Admins").document(uid).get().await()
            if (adminDoc.exists()) return true
            if (!email.isNullOrBlank()) {
                val inviteDoc = db.collection("AdminInvites").document(email.lowercase()).get().await()
                if (inviteDoc.exists()) return true
            }
            false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ensureDefaultConfigsIfAdmin(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val userEmail = auth.currentUser?.email ?: PRIMARY_ADMIN_EMAIL
            val displayName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "BR BADAL 1M"

            val adminRef = db.collection("Admins").document(uid)
            if (!adminRef.get().await().exists()) {
                adminRef.set(
                    mapOf(
                        "uid" to uid,
                        "email" to userEmail.lowercase(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            }

            val userRef = db.collection("Users").document(uid)
            val existingUser = userRef.get().await()
            if (!existingUser.exists()) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to displayName.take(60),
                        "mobileNumber" to "8208713691",
                        "email" to userEmail.take(120),
                        "country" to "India",
                        "ffName" to "BR BADAL 1M",
                        "ffUid" to "1000001",
                        "role" to "admin",
                        "walletBalance" to 0L,
                        "totalKills" to 0L,
                        "matchesPlayed" to 0L,
                        "totalWon" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("Leaderboard").document(uid).set(
                    mapOf(
                        "userId" to uid,
                        "ffName" to "BR BADAL 1M",
                        "ffUid" to "1000001",
                        "country" to "India",
                        "totalKills" to 0L,
                        "matchesPlayed" to 0L,
                        "totalWon" to 0L,
                        "seasonId" to "active",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (existingUser.getString("role") != "admin") {
                userRef.update(
                    mapOf(
                        "role" to "admin",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val configRef = db.collection("AppConfig").document("tournament")
            val existingConfig = configRef.get().await()
            if (!existingConfig.exists()) {
                val payload = mapOf(
                    "ownerName" to "BR BADAL 1M",
                    "ownerTitle" to "Tournament Owner",
                    "ownerDpBase64" to "",
                    "upiId" to "badaltournament@upi",
                    "qrBase64" to "",
                    "qrCaption" to "Scan QR to Pay via Any UPI App",
                    "tournamentLink" to "https://badaltournament.app/join",
                    "contactNumber" to "8208713691",
                    "importantNotice" to "Room ID & Password appear in Ongoing 5 minutes before match start. No teaming or hacks allowed.",
                    "tournamentRules" to DEFAULT_TOURNAMENT_RULES,
                    "adminWalletBalance" to 0L,
                    "adminWalletEmail" to "badalffx1m@gmail.com",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                configRef.set(payload).await()
            }

            val existingMaps = db.collection("MapConfigs").whereEqualTo("active", true).get().await()
            if (existingMaps.isEmpty) {
                val batch = db.batch()
                TournamentMapType.entries.forEachIndexed { index, map ->
                    val mapRef = db.collection("MapConfigs").document(map.id)
                    batch.set(
                        mapRef,
                        mapOf(
                            "mapType" to map.displayTitle,
                            "title" to map.displayTitle,
                            "subtitleText" to map.defaultSubtitle,
                            "entryFee" to 0L,
                            "prizePool" to 0L,
                            "perKill" to 0L,
                            "matchTime" to "Check Contests",
                            "thumbnailBase64" to "",
                            "active" to true,
                            "sortOrder" to index.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "AppConfig/tournament")
            Result.failure(e)
        }
    }

    suspend fun registerOrUpdateProfile(
        fullName: String,
        mobileNumber: String,
        email: String,
        country: String,
        ffName: String,
        ffUid: String,
        passcode: String,
        isAdminAccount: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "Users/$uid"
        return try {
            val userRef = db.collection("Users").document(uid)
            val existing = userRef.get().await()
            val role = if (isAdminAccount) "admin" else "player"
            val hash = sha256Hex(passcode)

            if (!existing.exists()) {
                val userPayload = buildMap<String, Any> {
                    put("userId", uid)
                    put("fullName", fullName.trim().take(60))
                    put("mobileNumber", mobileNumber.trim().take(20))
                    put("email", email.trim().take(120))
                    put("country", country.trim().take(60))
                    put("ffName", ffName.trim().take(40))
                    put("ffUid", ffUid.trim().take(30))
                    if (hash.isNotBlank()) put("passcodeHash", hash)
                    put("role", role)
                    put("walletBalance", 0L)
                    put("totalKills", 0L)
                    put("matchesPlayed", 0L)
                    put("totalWon", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(userPayload).await()

                val lbPayload = mapOf(
                    "userId" to uid,
                    "ffName" to ffName.trim().take(40),
                    "ffUid" to ffUid.trim().take(30),
                    "country" to country.trim().take(60),
                    "totalKills" to 0L,
                    "matchesPlayed" to 0L,
                    "totalWon" to 0L,
                    "seasonId" to "active",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("Leaderboard").document(uid).set(lbPayload).await()
            } else {
                val updatePayload = buildMap<String, Any> {
                    put("fullName", fullName.trim().take(60))
                    put("mobileNumber", mobileNumber.trim().take(20))
                    put("email", email.trim().take(120))
                    put("country", country.trim().take(60))
                    put("ffName", ffName.trim().take(40))
                    put("ffUid", ffUid.trim().take(30))
                    if (hash.isNotBlank()) put("passcodeHash", hash)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.update(updatePayload).await()
                db.collection("Leaderboard").document(uid).update(
                    mapOf(
                        "ffName" to ffName.trim().take(40),
                        "ffUid" to ffUid.trim().take(30),
                        "country" to country.trim().take(60),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (isAdminAccount) {
                db.collection("Admins").document(uid).set(
                    mapOf(
                        "uid" to uid,
                        "email" to email.trim().lowercase(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
                ensureDefaultConfigsIfAdmin()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMapConfig(
        mapId: String,
        mapType: String,
        title: String,
        subtitleText: String,
        entryFee: Long,
        prizePool: Long,
        perKill: Long,
        matchTime: String,
        thumbnailBase64: String,
        sortOrder: Long
    ): Result<Unit> {
        val path = "MapConfigs/$mapId"
        return try {
            requireUserId()
            val payload = mapOf(
                "mapType" to mapType,
                "title" to title.trim().take(60),
                "subtitleText" to subtitleText.trim().take(80),
                "entryFee" to entryFee.coerceAtLeast(0L),
                "prizePool" to prizePool.coerceAtLeast(0L),
                "perKill" to perKill.coerceAtLeast(0L),
                "matchTime" to matchTime.trim().take(30),
                "thumbnailBase64" to thumbnailBase64,
                "active" to true,
                "sortOrder" to sortOrder,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("MapConfigs").document(mapId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateMatch(
        existingMatchId: String?,
        existingCreatedAt: com.google.firebase.Timestamp?,
        existingJoinedCount: Long,
        existingJoinedPlayerNames: List<String> = emptyList(),
        existingStatus: String?,
        existingRoomReleased: Boolean,
        mapType: String,
        title: String,
        mapName: String,
        priceList: String,
        entryFee: Long,
        prizePool: Long,
        winnerPrize: Long,
        runnerUpPrize: Long,
        perKill: Long,
        rankPrizes: List<Long> = emptyList(),
        matchTime: String,
        matchDate: String,
        startAtMillis: Long,
        mode: String,
        maxPlayers: Long,
        roomId: String,
        roomPassword: String,
        thumbnailBase64: String,
        statusOverride: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docRef = if (existingMatchId.isNullOrBlank()) {
            db.collection("Matches").document()
        } else {
            db.collection("Matches").document(existingMatchId)
        }
        val path = docRef.path
        val normalizedRanks = rankPrizes.take(10).map { it.coerceAtLeast(0L) }
        return try {
            if (existingMatchId.isNullOrBlank() || existingCreatedAt == null) {
                val payload = mapOf(
                    "mapType" to mapType,
                    "title" to title.trim().take(120),
                    "mapName" to mapName.trim().take(60),
                    "priceList" to priceList.trim().take(500),
                    "entryFee" to entryFee.coerceAtLeast(0L),
                    "prizePool" to prizePool.coerceAtLeast(0L),
                    "winnerPrize" to winnerPrize.coerceAtLeast(0L),
                    "runnerUpPrize" to runnerUpPrize.coerceAtLeast(0L),
                    "perKill" to perKill.coerceAtLeast(0L),
                    "rankPrizes" to normalizedRanks,
                    "matchTime" to matchTime.trim().take(30),
                    "matchDate" to matchDate.trim().take(30),
                    "startAtMillis" to startAtMillis,
                    "mode" to mode.uppercase(),
                    "maxPlayers" to maxPlayers.coerceIn(2L, 100L),
                    "joinedCount" to 0L,
                    "joinedPlayerNames" to emptyList<String>(),
                    "roomReleased" to false,
                    "status" to "UPCOMING",
                    "thumbnailKey" to "br_badal_default",
                    "thumbnailBase64" to thumbnailBase64,
                    "visibility" to "public",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val batch = db.batch()
                batch.set(docRef, payload)
                batch.set(
                    docRef.collection("room_secrets").document("info"),
                    mapOf(
                        "roomId" to roomId.trim().take(40),
                        "roomPassword" to roomPassword.trim().take(40),
                        "released" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val notifRef = db.collection("SmsAnnouncements").document()
                val feeLabel = if (entryFee <= 0L) "FREE" else "₹$entryFee"
                val cappedMaxPlayers = maxPlayers.coerceIn(2L, 100L)
                val notifTitle = "New Match: ${mapType.trim()} — ${title.trim()}".take(80)
                val notifMsg = "Time: ${matchDate.trim()} ${matchTime.trim()} | Entry: $feeLabel | Prize Pool: ₹$prizePool | Slots: $cappedMaxPlayers. Abhi join karein!".take(500)
                batch.set(
                    notifRef,
                    mapOf(
                        "title" to notifTitle,
                        "message" to notifMsg,
                        "audience" to "all",
                        "recipientCount" to cappedMaxPlayers,
                        "sentBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                val updatePayload = mapOf(
                    "mapType" to mapType,
                    "title" to title.trim().take(120),
                    "mapName" to mapName.trim().take(60),
                    "priceList" to priceList.trim().take(500),
                    "entryFee" to entryFee.coerceAtLeast(0L),
                    "prizePool" to prizePool.coerceAtLeast(0L),
                    "winnerPrize" to winnerPrize.coerceAtLeast(0L),
                    "runnerUpPrize" to runnerUpPrize.coerceAtLeast(0L),
                    "perKill" to perKill.coerceAtLeast(0L),
                    "rankPrizes" to normalizedRanks,
                    "matchTime" to matchTime.trim().take(30),
                    "matchDate" to matchDate.trim().take(30),
                    "startAtMillis" to startAtMillis,
                    "mode" to mode.uppercase(),
                    "maxPlayers" to maxPlayers.coerceIn(2L, 100L),
                    "joinedCount" to existingJoinedCount,
                    "joinedPlayerNames" to existingJoinedPlayerNames.take(100),
                    "roomReleased" to existingRoomReleased,
                    "status" to (statusOverride ?: existingStatus ?: "UPCOMING"),
                    "thumbnailBase64" to thumbnailBase64,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val batch = db.batch()
                batch.update(docRef, updatePayload)
                if (roomId.isNotBlank() || roomPassword.isNotBlank()) {
                    batch.set(
                        docRef.collection("room_secrets").document("info"),
                        mapOf(
                            "roomId" to roomId.trim().take(40),
                            "roomPassword" to roomPassword.trim().take(40),
                            "released" to existingRoomReleased,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markMatchCompleted(matchId: String): Result<Unit> {
        val path = "Matches/$matchId"
        return try {
            requireUserId()
            db.collection("Matches").document(matchId).update(
                mapOf(
                    "status" to "COMPLETED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun releaseRoomIdOneClick(
        matchId: String,
        roomId: String,
        roomPassword: String
    ): Result<Unit> {
        val path = "Matches/$matchId/room_secrets/info"
        return try {
            val uid = requireUserId()
            require(roomId.isNotBlank() && roomPassword.isNotBlank()) {
                "Room ID and Password are required."
            }
            val matchRef = db.collection("Matches").document(matchId)
            val secretRef = matchRef.collection("room_secrets").document("info")
            val notifRef = db.collection("SmsAnnouncements").document()
            val batch = db.batch()
            batch.set(
                secretRef,
                mapOf(
                    "roomId" to roomId.trim().take(40),
                    "roomPassword" to roomPassword.trim().take(40),
                    "released" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                matchRef,
                mapOf(
                    "roomReleased" to true,
                    "status" to "ONGOING",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notifRef,
                mapOf(
                    "title" to "Room ID Released! Check Ongoing".take(80),
                    "message" to "Match ke liye Room ID & Password release ho gaya hai. Joined players Ongoing tab me 5 min pehle dekh sakte hain.".take(500),
                    "audience" to "all",
                    "recipientCount" to 0L,
                    "sentBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun getRoomSecret(matchId: String): Result<RoomSecret?> {
        val path = "Matches/$matchId/room_secrets/info"
        return try {
            requireUserId()
            val snap = db.collection("Matches").document(matchId)
                .collection("room_secrets").document("info")
                .get()
                .await()
            val secret = if (snap.exists()) {
                snap.toObject(RoomSecret::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(secret)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    fun observeRoomSecret(matchId: String): Flow<RoomSecret?> = flow {
        val uid = requireUserId()
        val path = "Matches/$matchId/room_secrets/info"
        emitAll(
            db.collection("Matches").document(matchId)
                .collection("room_secrets").document("info")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(RoomSecret::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun joinMatch(
        match: TournamentMatch,
        ffName: String,
        ffUid: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val joinId = "${uid}_${match.id}"
        val path = "Joins/$joinId"
        return try {
            require(ffName.isNotBlank() && ffUid.trim().length >= 4) {
                "Enter valid FF Name and FF UID (min 4 characters)."
            }
            val userRef = db.collection("Users").document(uid)
            val lbRef = db.collection("Leaderboard").document(uid)
            val matchRef = db.collection("Matches").document(match.id)
            val joinRef = db.collection("Joins").document(joinId)
            val configRef = db.collection("AppConfig").document("tournament")
            val paymentRef = db.collection("Payments").document()

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val matchSnap = tx.get(matchRef)
                val joinSnap = tx.get(joinRef)
                val configSnap = tx.get(configRef)

                if (joinSnap.exists()) {
                    throw IllegalStateException("You have already joined this match.")
                }
                val currentBalance = userSnap.getLong("walletBalance") ?: 0L
                val currentMatches = userSnap.getLong("matchesPlayed") ?: 0L
                val fee = matchSnap.getLong("entryFee") ?: match.entryFee
                val joinedCount = matchSnap.getLong("joinedCount") ?: 0L
                val maxPlayers = matchSnap.getLong("maxPlayers") ?: match.maxPlayers

                val matchStatus = matchSnap.getString("status") ?: "UPCOMING"
                if (matchStatus == "COMPLETED") {
                    throw IllegalStateException("This match is already completed.")
                }
                if (joinedCount >= maxPlayers) {
                    throw IllegalStateException("Room is full ($joinedCount/$maxPlayers).")
                }
                if (currentBalance < fee) {
                    throw IllegalStateException("Insufficient wallet balance (₹$currentBalance). Add ₹${fee - currentBalance} first.")
                }
                if (fee > 0L && !configSnap.exists()) {
                    throw IllegalStateException("Tournament wallet is initializing. Please try again in a moment.")
                }

                tx.update(
                    userRef,
                    mapOf(
                        "walletBalance" to (currentBalance - fee),
                        "matchesPlayed" to (currentMatches + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    lbRef,
                    mapOf(
                        "matchesPlayed" to (currentMatches + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val existingNames = (matchSnap.get("joinedPlayerNames") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                val newEntryLabel = "${ffName.trim().take(28)} (ID: ${ffUid.trim().take(20)})"
                val updatedNames = (existingNames + newEntryLabel).take(100)

                tx.update(
                    matchRef,
                    mapOf(
                        "joinedCount" to (joinedCount + 1L),
                        "joinedPlayerNames" to updatedNames,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (fee > 0L) {
                    val adminBal = configSnap.getLong("adminWalletBalance") ?: 0L
                    tx.update(
                        configRef,
                        mapOf(
                            "adminWalletBalance" to (adminBal + fee),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    joinRef,
                    mapOf(
                        "userId" to uid,
                        "matchId" to match.id,
                        "mapType" to match.mapType,
                        "matchTitle" to match.title,
                        "ffName" to ffName.trim().take(40),
                        "ffUid" to ffUid.trim().take(30),
                        "entryFee" to fee,
                        "status" to "JOINED",
                        "kills" to 0L,
                        "position" to 0L,
                        "prizeAmount" to 0L,
                        "payoutPaid" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (fee > 0L) {
                    tx.set(
                        paymentRef,
                        mapOf(
                            "userId" to uid,
                            "fromUserId" to uid,
                            "toUserId" to "ADMIN",
                            "participantUids" to listOf(uid, "ADMIN"),
                            "type" to "JOIN_ENTRY",
                            "amount" to fee,
                            "method" to "WALLET",
                            "upiOrBankDetails" to "Match Entry",
                            "matchId" to match.id,
                            "note" to "Joined ${match.title}".take(160),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addMoney(isAdmin: Boolean, amount: Long, upiRefNote: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = if (isAdmin) "AppConfig/tournament" else "Users/$uid"
        return try {
            require(amount in 1L..500000L) { "Enter amount between ₹1 and ₹5,00,000." }
            val paymentRef = db.collection("Payments").document()
            if (isAdmin) {
                val configRef = db.collection("AppConfig").document("tournament")
                db.runTransaction { tx ->
                    val snap = tx.get(configRef)
                    val cur = snap.getLong("adminWalletBalance") ?: 0L
                    tx.update(
                        configRef,
                        mapOf(
                            "adminWalletBalance" to (cur + amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        paymentRef,
                        mapOf(
                            "userId" to uid,
                            "fromUserId" to "UPI_QR",
                            "toUserId" to "ADMIN",
                            "participantUids" to listOf(uid, "ADMIN"),
                            "type" to "ADD_MONEY",
                            "amount" to amount,
                            "method" to "UPI",
                            "upiOrBankDetails" to upiRefNote.trim().take(120),
                            "matchId" to "",
                            "note" to "Admin QR Add Money",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            } else {
                val userRef = db.collection("Users").document(uid)
                db.runTransaction { tx ->
                    val snap = tx.get(userRef)
                    val cur = snap.getLong("walletBalance") ?: 0L
                    tx.update(
                        userRef,
                        mapOf(
                            "walletBalance" to (cur + amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        paymentRef,
                        mapOf(
                            "userId" to uid,
                            "fromUserId" to "UPI_QR",
                            "toUserId" to uid,
                            "participantUids" to listOf(uid),
                            "type" to "ADD_MONEY",
                            "amount" to amount,
                            "method" to "UPI",
                            "upiOrBankDetails" to upiRefNote.trim().take(120),
                            "matchId" to "",
                            "note" to "QR UPI Instant Credit",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun withdrawMoney(
        isAdmin: Boolean,
        amount: Long,
        method: String,
        upiOrBankDetails: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = if (isAdmin) "AppConfig/tournament" else "Users/$uid"
        return try {
            require(amount in 1L..500000L) { "Enter a valid withdrawal amount." }
            require(upiOrBankDetails.isNotBlank()) { "Enter your UPI ID or Bank details." }
            val paymentRef = db.collection("Payments").document()
            if (isAdmin) {
                val configRef = db.collection("AppConfig").document("tournament")
                db.runTransaction { tx ->
                    val snap = tx.get(configRef)
                    val cur = snap.getLong("adminWalletBalance") ?: 0L
                    if (cur < amount) throw IllegalStateException("Insufficient Admin Wallet balance (₹$cur).")
                    tx.update(
                        configRef,
                        mapOf(
                            "adminWalletBalance" to (cur - amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        paymentRef,
                        mapOf(
                            "userId" to uid,
                            "fromUserId" to "ADMIN",
                            "toUserId" to upiOrBankDetails.trim().take(120),
                            "participantUids" to listOf(uid, "ADMIN"),
                            "type" to "WITHDRAW",
                            "amount" to amount,
                            "method" to method,
                            "upiOrBankDetails" to upiOrBankDetails.trim().take(120),
                            "matchId" to "",
                            "note" to "Admin Instant Withdraw ($method)",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            } else {
                val userRef = db.collection("Users").document(uid)
                db.runTransaction { tx ->
                    val snap = tx.get(userRef)
                    val cur = snap.getLong("walletBalance") ?: 0L
                    if (cur < amount) throw IllegalStateException("Insufficient balance (₹$cur).")
                    tx.update(
                        userRef,
                        mapOf(
                            "walletBalance" to (cur - amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        paymentRef,
                        mapOf(
                            "userId" to uid,
                            "fromUserId" to uid,
                            "toUserId" to upiOrBankDetails.trim().take(120),
                            "participantUids" to listOf(uid),
                            "type" to "WITHDRAW",
                            "amount" to amount,
                            "method" to method,
                            "upiOrBankDetails" to upiOrBankDetails.trim().take(120),
                            "matchId" to "",
                            "note" to "Instant Withdraw to $method",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun payToAdmin(amount: Long, note: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "Users/$uid"
        return try {
            require(amount in 1L..500000L) { "Enter a valid amount." }
            val userRef = db.collection("Users").document(uid)
            val configRef = db.collection("AppConfig").document("tournament")
            val paymentRef = db.collection("Payments").document()

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val configSnap = tx.get(configRef)
                val cur = userSnap.getLong("walletBalance") ?: 0L
                if (cur < amount) throw IllegalStateException("Insufficient wallet balance (₹$cur).")
                tx.update(
                    userRef,
                    mapOf(
                        "walletBalance" to (cur - amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (configSnap.exists()) {
                    val adminBal = configSnap.getLong("adminWalletBalance") ?: 0L
                    tx.update(
                        configRef,
                        mapOf(
                            "adminWalletBalance" to (adminBal + amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    paymentRef,
                    mapOf(
                        "userId" to uid,
                        "fromUserId" to uid,
                        "toUserId" to "ADMIN",
                        "participantUids" to listOf(uid, "ADMIN"),
                        "type" to "PAY_TO_ADMIN",
                        "amount" to amount,
                        "method" to "WALLET",
                        "upiOrBankDetails" to "Admin Wallet",
                        "matchId" to "",
                        "note" to note.ifBlank { "Wallet Transfer to Admin" }.take(160),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun payAllPlayersOneClick(
        match: TournamentMatch,
        payouts: List<PlayerPayoutInput>
    ): Result<Unit> {
        val path = "Matches/${match.id}"
        return try {
            requireUserId()
            val matchRef = db.collection("Matches").document(match.id)
            val configRef = db.collection("AppConfig").document("tournament")

            db.runTransaction { tx ->
                val configSnap = tx.get(configRef)
                val adminBal = configSnap.getLong("adminWalletBalance") ?: 0L

                val userSnapshots = payouts.associate { it.userId to tx.get(db.collection("Users").document(it.userId)) }
                val joinSnapshots = payouts.associate { it.joinId to tx.get(db.collection("Joins").document(it.joinId)) }
                val lbSnapshots = payouts.associate { it.userId to tx.get(db.collection("Leaderboard").document(it.userId)) }

                var totalDebit = 0L
                val deltasByJoin = payouts.associate { p ->
                    val joinSnap = joinSnapshots[p.joinId]
                    val alreadyPaid = joinSnap?.getBoolean("payoutPaid") ?: false
                    val prevPrize = joinSnap?.getLong("prizeAmount") ?: 0L
                    val prevKills = joinSnap?.getLong("kills") ?: 0L
                    val targetPrize = p.prizeAmount.coerceAtLeast(0L)
                    val payDelta = if (!alreadyPaid) targetPrize else (targetPrize - prevPrize).coerceAtLeast(0L)
                    val killsDelta = p.kills.coerceAtLeast(0L) - prevKills
                    totalDebit += payDelta
                    p.joinId to Triple(payDelta, killsDelta, alreadyPaid || payDelta > 0L)
                }

                if (totalDebit > 0L && !configSnap.exists()) {
                    throw IllegalStateException("Admin Wallet config not found. Please refresh and try again.")
                }
                if (totalDebit > adminBal) {
                    throw IllegalStateException("Admin Wallet (₹$adminBal) needs ₹$totalDebit to pay all players. Add money to Admin Wallet first.")
                }

                if (totalDebit > 0L) {
                    tx.update(
                        configRef,
                        mapOf(
                            "adminWalletBalance" to (adminBal - totalDebit),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                payouts.forEach { p ->
                    val joinSnap = joinSnapshots[p.joinId]
                    val prevPrize = joinSnap?.getLong("prizeAmount") ?: 0L
                    val (payDelta, killsDelta, nowPaid) = deltasByJoin[p.joinId] ?: Triple(0L, 0L, false)
                    val finalPrize = if (payDelta > 0L) (prevPrize + payDelta) else prevPrize.coerceAtLeast(p.prizeAmount.coerceAtLeast(0L))
                    val joinRef = db.collection("Joins").document(p.joinId)
                    tx.update(
                        joinRef,
                        mapOf(
                            "kills" to p.kills.coerceAtLeast(0L),
                            "position" to p.position.coerceAtLeast(0L),
                            "prizeAmount" to finalPrize,
                            "payoutPaid" to nowPaid,
                            "status" to "COMPLETED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )

                    if (payDelta > 0L || killsDelta != 0L) {
                        val userSnap = userSnapshots[p.userId]
                        if (userSnap != null && userSnap.exists()) {
                            val curBal = userSnap.getLong("walletBalance") ?: 0L
                            val curKills = userSnap.getLong("totalKills") ?: 0L
                            val curWon = userSnap.getLong("totalWon") ?: 0L
                            tx.update(
                                db.collection("Users").document(p.userId),
                                mapOf(
                                    "walletBalance" to (curBal + payDelta),
                                    "totalKills" to (curKills + killsDelta).coerceAtLeast(0L),
                                    "totalWon" to (curWon + payDelta),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                        val lbSnap = lbSnapshots[p.userId]
                        if (lbSnap != null && lbSnap.exists()) {
                            val curKills = lbSnap.getLong("totalKills") ?: 0L
                            val curWon = lbSnap.getLong("totalWon") ?: 0L
                            tx.update(
                                db.collection("Leaderboard").document(p.userId),
                                mapOf(
                                    "totalKills" to (curKills + killsDelta).coerceAtLeast(0L),
                                    "totalWon" to (curWon + payDelta),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }

                    if (payDelta > 0L) {
                        val payRef = db.collection("Payments").document()
                        tx.set(
                            payRef,
                            mapOf(
                                "userId" to p.userId,
                                "fromUserId" to "ADMIN",
                                "toUserId" to p.userId,
                                "participantUids" to listOf(p.userId, "ADMIN"),
                                "type" to "PLAYER_PRIZE",
                                "amount" to payDelta,
                                "method" to "WALLET",
                                "upiOrBankDetails" to p.ffName,
                                "matchId" to match.id,
                                "note" to "Prize: ${match.title} (#${p.position}, ${p.kills} Kills)".take(160),
                                "status" to "COMPLETED",
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                tx.update(
                    matchRef,
                    mapOf(
                        "status" to "COMPLETED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMoneyToPlayerByGmail(
        targetEmail: String,
        amount: Long,
        note: String
    ): Result<Unit> {
        val cleanEmail = targetEmail.trim().lowercase()
        val path = "Users"
        return try {
            requireUserId()
            require(cleanEmail.contains("@")) { "Enter a valid player Gmail address." }
            require(amount in 1L..500000L) { "Enter amount between ₹1 and ₹5,00,000." }

            val allUserDocs = db.collection("Users").get().await().documents
            val targetDoc = allUserDocs.firstOrNull {
                it.getString("email").orEmpty().trim().equals(cleanEmail, ignoreCase = true)
            } ?: throw IllegalStateException("No registered player found with Gmail: $cleanEmail. Player must register first.")

            val targetUid = targetDoc.id
            val targetName = targetDoc.getString("ffName").orEmpty().ifBlank {
                targetDoc.getString("fullName").orEmpty().ifBlank { cleanEmail }
            }
            val configRef = db.collection("AppConfig").document("tournament")
            val userRef = db.collection("Users").document(targetUid)
            val lbRef = db.collection("Leaderboard").document(targetUid)
            val payRef = db.collection("Payments").document()

            db.runTransaction { tx ->
                val configSnap = tx.get(configRef)
                val userSnap = tx.get(userRef)
                val lbSnap = tx.get(lbRef)
                if (!configSnap.exists()) {
                    throw IllegalStateException("Admin Wallet config not found.")
                }
                val adminBal = configSnap.getLong("adminWalletBalance") ?: 0L
                if (adminBal < amount) {
                    throw IllegalStateException("Insufficient Admin Wallet balance (₹$adminBal). Need ₹$amount.")
                }
                if (!userSnap.exists()) {
                    throw IllegalStateException("Player wallet document not found for $cleanEmail.")
                }

                val curBal = userSnap.getLong("walletBalance") ?: 0L
                val curWon = userSnap.getLong("totalWon") ?: 0L

                tx.update(
                    configRef,
                    mapOf(
                        "adminWalletBalance" to (adminBal - amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "walletBalance" to (curBal + amount),
                        "totalWon" to (curWon + amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (lbSnap.exists()) {
                    val lbWon = lbSnap.getLong("totalWon") ?: 0L
                    tx.update(
                        lbRef,
                        mapOf(
                            "totalWon" to (lbWon + amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    payRef,
                    mapOf(
                        "userId" to targetUid,
                        "fromUserId" to "ADMIN",
                        "toUserId" to targetUid,
                        "participantUids" to listOf(targetUid, "ADMIN"),
                        "type" to "PLAYER_PRIZE",
                        "amount" to amount,
                        "method" to "WALLET",
                        "upiOrBankDetails" to cleanEmail.take(120),
                        "matchId" to "",
                        "note" to note.ifBlank { "Admin Sent to $targetName ($cleanEmail)" }.take(160),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppConfig(
        ownerName: String,
        ownerTitle: String,
        ownerDpBase64: String,
        upiId: String,
        qrBase64: String,
        qrCaption: String,
        importantNotice: String,
        adminWalletEmail: String = "badalffx1m@gmail.com",
        tournamentRules: String = DEFAULT_TOURNAMENT_RULES
    ): Result<Unit> {
        val path = "AppConfig/tournament"
        return try {
            requireUserId()
            db.collection("AppConfig").document("tournament").update(
                mapOf(
                    "ownerName" to ownerName.trim().take(60),
                    "ownerTitle" to ownerTitle.trim().take(60),
                    "ownerDpBase64" to ownerDpBase64,
                    "upiId" to upiId.trim().take(100),
                    "qrBase64" to qrBase64,
                    "qrCaption" to qrCaption.trim().take(160),
                    "importantNotice" to importantNotice.trim().take(1000),
                    "tournamentRules" to tournamentRules.trim().take(4000),
                    "adminWalletEmail" to adminWalletEmail.trim().lowercase().ifBlank { "badalffx1m@gmail.com" }.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createAdminInvite(email: String, fullName: String): Result<Unit> {
        val normalized = email.trim().lowercase()
        val path = "AdminInvites/$normalized"
        return try {
            requireUserId()
            require(normalized.contains("@")) { "Enter a valid Gmail address." }
            db.collection("AdminInvites").document(normalized).set(
                mapOf(
                    "email" to normalized,
                    "fullName" to fullName.trim().take(60),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMembersSms(title: String, message: String, recipientCount: Int): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("SmsAnnouncements").document()
        return try {
            require(title.isNotBlank() && message.isNotBlank()) { "Title and message are required." }
            docRef.set(
                mapOf(
                    "title" to title.trim().take(80),
                    "message" to message.trim().take(500),
                    "audience" to "all",
                    "recipientCount" to recipientCount.toLong().coerceAtLeast(0L),
                    "sentBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
