package com.example.data

import java.util.UUID

data class Tournament(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val gameTitle: String, // e.g., "BGMI", "Free Fire", "Valorant", "COD Mobile"
    val teamFormat: String = "Squad", // "Solo", "Duo", "Squad"
    val prizePool: Double,
    val entryFee: Double,
    val perKillPrize: Double = 0.0,
    val maxTeams: Int,
    val registeredTeams: Int = 0,
    val status: String, // "Upcoming", "Live", "Completed", "Cancelled"
    val mapName: String,
    val startTime: String,
    val roomId: String = "",
    val roomPassword: String = ""
)

@androidx.annotation.Keep
@com.google.firebase.firestore.IgnoreExtraProperties
data class UserProfile(
    val id: String = UUID.randomUUID().toString(),
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val kycStatus: String = "Verified",
    val kycDocumentType: String = "Google Account",
    val kycDocumentId: String = "",
    val walletBalance: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val isBanned: Boolean = false,
    val joinedDate: String = "Today",
    val profilePictureUri: String = ""
)

data class MatchResult(
    val id: String = UUID.randomUUID().toString(),
    val tournamentId: String,
    val tournamentName: String,
    val matchName: String, // e.g., "Quarterfinal 1", "Semifinal"
    val teamA: String,
    val teamB: String,
    val scoreTeamA: Int,
    val scoreTeamB: Int,
    val submittedWinner: String,
    val status: String, // "Pending Verification", "Verified", "Disputed"
    val proofImageUrl: String = ""
)

data class Dispute(
    val id: String = UUID.randomUUID().toString(),
    val tournamentId: String,
    val tournamentName: String,
    val matchId: String,
    val raisedBy: String,
    val reason: String,
    val status: String, // "Open", "Resolved - Team A Winner", "Resolved - Team B Winner", "Rematch Ordered"
    val timestamp: String
)

data class WithdrawalRequest(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val username: String,
    val upiId: String,
    val amount: Double,
    val status: String, // "Pending", "Processing", "Success", "Failed", "Flagged Fraud"
    val webhookStatus: String, // "VERIFIED", "TIMEOUT", "DECLINED"
    val isFlagged: Boolean,
    val fraudReason: String = "",
    val timestamp: String
)

data class DashboardStats(
    val totalTournaments: Int,
    val activeMatches: Int,
    val totalRevenue: Double,
    val pendingKycCount: Int,
    val pendingPayoutsCount: Int,
    val openDisputesCount: Int,
    val flaggedWithdrawalsCount: Int
)

data class LoginActivityRecord(
    val id: String = UUID.randomUUID().toString(),
    val userName: String,
    val preferredId: String,
    val timestamp: String
)

data class TournamentBet(
    val id: String = UUID.randomUUID().toString(),
    val tournamentId: String,
    val tournamentTitle: String,
    val userId: String,
    val userName: String,
    val gameId: String,
    val googleId: String,
    val betAmount: Double,
    val timestamp: String,
    val status: String = "Confirmed"
)


