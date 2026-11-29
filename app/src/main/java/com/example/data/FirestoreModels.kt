package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class TournamentMapType(
    val id: String,
    val displayTitle: String,
    val defaultSubtitle: String,
    val defaultMode: String
) {
    BR_SURVIVAL("br_survival", "BR SURVIVAL", "Classic Full Map Survival", "SOLO"),
    PER_KILL_MATCHES("per_kill_matches", "PER KILL MATCHES", "Earn On Every Elimination", "SOLO"),
    CLASH_SQUAD_1V1("clash_squad_1v1", "CLASH SQUAD 1V1", "Custom Room 1v1 Duel", "SOLO"),
    LONE_WOLF_1V1("lone_wolf_1v1", "LONE WOLF 1V1", "Iron Cage 1v1 Showdown", "SOLO"),
    CLASH_SQUAD_4V4("clash_squad_4v4", "CLASH SQUAD 4V4", "4v4 Squad Tactical Clash", "SQUAD"),
    LONE_WOLF_2V2("lone_wolf_2v2", "LONE WOLF 2V2", "2v2 Duo Arena Combat", "DUO"),
    CS_HEADSHOT("cs_headshot", "CS HEADSHOT", "Headshot Only Custom CS", "SOLO"),
    ONLY_UMP_1V1("only_ump_1v1", "ONLY UMP 1V1", "UMP Weapon Challenge 1v1", "SOLO"),
    CS_CHALLENGES("cs_challenges", "CS CHALLENGES", "High Stakes CS Challenge", "SQUAD"),
    FREE_MATCHES("free_matches", "FREE MATCHES", "Free Entry Practice Rooms", "SOLO");

    companion object {
        fun fromMapType(raw: String): TournamentMapType {
            return entries.firstOrNull {
                it.displayTitle.equals(raw, ignoreCase = true) || it.id.equals(raw, ignoreCase = true)
            } ?: BR_SURVIVAL
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val country: String = "India",
    val ffName: String = "",
    val ffUid: String = "",
    val passcodeHash: String = "",
    val role: String = "player",
    val walletBalance: Long = 0L,
    val totalKills: Long = 0L,
    val matchesPlayed: Long = 0L,
    val totalWon: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ffName: String = "",
    val ffUid: String = "",
    val country: String = "India",
    val totalKills: Long = 0L,
    val matchesPlayed: Long = 0L,
    val totalWon: Long = 0L,
    val seasonId: String = "active",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentMatch(
    @DocumentId val id: String = "",
    val mapType: String = TournamentMapType.BR_SURVIVAL.displayTitle,
    val title: String = "",
    val mapName: String = "",
    val priceList: String = "",
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val winnerPrize: Long = 0L,
    val runnerUpPrize: Long = 0L,
    val perKill: Long = 0L,
    val matchTime: String = "",
    val matchDate: String = "",
    val startAtMillis: Long = 0L,
    val mode: String = "SOLO",
    val maxPlayers: Long = 48L,
    val joinedCount: Long = 0L,
    val joinedPlayerNames: List<String> = emptyList(),
    val rankPrizes: List<Long> = emptyList(),
    val roomReleased: Boolean = false,
    val status: String = "UPCOMING",
    val thumbnailKey: String = "br_badal_default",
    val thumbnailBase64: String = "",
    val visibility: String = "public",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomSecret(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val released: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchJoin(
    @DocumentId val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    val mapType: String = "",
    val matchTitle: String = "",
    val ffName: String = "",
    val ffUid: String = "",
    val entryFee: Long = 0L,
    val status: String = "JOINED",
    val kills: Long = 0L,
    val position: Long = 0L,
    val prizeAmount: Long = 0L,
    val payoutPaid: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val participantUids: List<String> = emptyList(),
    val type: String = "ADD_MONEY",
    val amount: Long = 0L,
    val method: String = "UPI",
    val upiOrBankDetails: String = "",
    val matchId: String = "",
    val note: String = "",
    val status: String = "COMPLETED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

const val DEFAULT_TOURNAMENT_RULES =
    "1. No Hacks, Scripts, Config, or Teaming allowed.\n" +
        "2. Enter correct Free Fire Name & FF UID before joining.\n" +
        "3. Room ID & Password appear in Ongoing 5 min before match start.\n" +
        "4. Do not share Room ID/Password with non-joined players.\n" +
        "5. Winning prizes credit directly to your wallet after result verification."

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val ownerName: String = "BR BADAL 1M",
    val ownerTitle: String = "Tournament Owner",
    val ownerDpBase64: String = "",
    val upiId: String = "badaltournament@upi",
    val qrBase64: String = "",
    val qrCaption: String = "Scan QR to Pay via Any UPI App",
    val tournamentLink: String = "https://badaltournament.app/join",
    val contactNumber: String = "8208713691",
    val importantNotice: String = "Room ID and Password appear in Ongoing 5 minutes before match start. Fair play strictly enforced.",
    val tournamentRules: String = DEFAULT_TOURNAMENT_RULES,
    val adminWalletBalance: Long = 0L,
    val adminWalletEmail: String = "badalffx1m@gmail.com",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MapConfig(
    @DocumentId val id: String = "",
    val mapType: String = "",
    val title: String = "",
    val subtitleText: String = "",
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val perKill: Long = 0L,
    val matchTime: String = "",
    val thumbnailBase64: String = "",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsAnnouncement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val audience: String = "all",
    val recipientCount: Long = 0L,
    val sentBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
