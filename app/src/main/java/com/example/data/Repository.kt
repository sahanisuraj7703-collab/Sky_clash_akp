package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class DepositRequest(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val userName: String,
    val amount: Double,
    val utr: String,
    val status: String = "Pending" // "Pending", "Approved", "Rejected"
)

object Repository {
    private var sharedPreferences: SharedPreferences? = null
    private var db: com.google.firebase.firestore.FirebaseFirestore? = null

    private val _tournaments = MutableStateFlow<List<Tournament>>(emptyList())
    val tournaments: StateFlow<List<Tournament>> = _tournaments.asStateFlow()

    private val _users = MutableStateFlow<List<UserProfile>>(emptyList())
    val users: StateFlow<List<UserProfile>> = _users.asStateFlow()

    private val _matchResults = MutableStateFlow<List<MatchResult>>(emptyList())
    val matchResults: StateFlow<List<MatchResult>> = _matchResults.asStateFlow()

    private val _disputes = MutableStateFlow<List<Dispute>>(emptyList())
    val disputes: StateFlow<List<Dispute>> = _disputes.asStateFlow()

    private val _withdrawals = MutableStateFlow<List<WithdrawalRequest>>(emptyList())
    val withdrawals: StateFlow<List<WithdrawalRequest>> = _withdrawals.asStateFlow()

    private val _depositRequests = MutableStateFlow<List<DepositRequest>>(emptyList())
    val depositRequests: StateFlow<List<DepositRequest>> = _depositRequests.asStateFlow()

    private val _loginActivities = MutableStateFlow<List<LoginActivityRecord>>(emptyList())
    val loginActivities: StateFlow<List<LoginActivityRecord>> = _loginActivities.asStateFlow()

    private val _bets = MutableStateFlow<List<TournamentBet>>(emptyList())
    val bets: StateFlow<List<TournamentBet>> = _bets.asStateFlow()

    // Permanent Admin Static Payment Address & QR Code path persistence across sessions
    private val _adminStaticUpiId = MutableStateFlow("pay@upi.org")
    val adminStaticUpiId: StateFlow<String> = _adminStaticUpiId.asStateFlow()

    private val _adminStaticQrPath = MutableStateFlow<String?>(null)
    val adminStaticQrPath: StateFlow<String?> = _adminStaticQrPath.asStateFlow()

    // Admin WhatsApp Support Redirection Link persistence
    private val _adminWhatsAppLink = MutableStateFlow("https://wa.me/919000000000")
    val adminWhatsAppLink: StateFlow<String> = _adminWhatsAppLink.asStateFlow()

    fun init(context: Context) {
        if (sharedPreferences == null) {
            sharedPreferences = context.applicationContext.getSharedPreferences("sky_clash_admin_prefs", Context.MODE_PRIVATE)
            try {
                val dbId = context.getString(com.example.R.string.firestore_database_id)
                db = com.google.firebase.firestore.FirebaseFirestore.getInstance(dbId)
                db?.collection("users")?.addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        val remoteUsers = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(UserProfile::class.java)?.copy(id = doc.id)
                        }
                        if (remoteUsers.isNotEmpty()) {
                            _users.value = remoteUsers
                            persistUsers()
                        }
                    }
                }
            } catch (e: Exception) {}

            val savedUpi = sharedPreferences?.getString("admin_upi_id", "pay@upi.org") ?: "pay@upi.org"
            val savedQrPath = sharedPreferences?.getString("admin_qr_path", null)
            val savedWhatsApp = sharedPreferences?.getString("admin_whatsapp_link", "https://wa.me/919000000000") ?: "https://wa.me/919000000000"
            _adminStaticUpiId.value = savedUpi
            _adminStaticQrPath.value = savedQrPath
            _adminWhatsAppLink.value = savedWhatsApp

            val savedUsersSet = sharedPreferences?.getStringSet("users_persistent_set", emptySet()) ?: emptySet()
            if (savedUsersSet.isNotEmpty()) {
                val parsedUsers = savedUsersSet.mapNotNull { entry ->
                    val parts = entry.split("|")
                    if (parts.size >= 13) {
                        UserProfile(
                            id = parts[0],
                            firstName = parts[1],
                            lastName = parts[2],
                            username = parts[3],
                            email = parts[4],
                            phone = parts[5],
                            kycStatus = parts[6],
                            kycDocumentType = parts[7],
                            kycDocumentId = parts[8],
                            walletBalance = parts[9].toDoubleOrNull() ?: 0.0,
                            totalEarnings = parts[10].toDoubleOrNull() ?: 0.0,
                            isBanned = parts[11].toBoolean(),
                            joinedDate = parts[12],
                            profilePictureUri = parts.getOrNull(13) ?: ""
                        )
                    } else null
                }
                if (parsedUsers.isNotEmpty()) {
                    _users.value = parsedUsers
                }
            }

            val savedLoginsSet = sharedPreferences?.getStringSet("login_records_set", emptySet()) ?: emptySet()
            val parsedLogins = savedLoginsSet.mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size >= 4) {
                    LoginActivityRecord(id = parts[0], userName = parts[1], preferredId = parts[2], timestamp = parts[3])
                } else null
            }.sortedByDescending { it.timestamp }
            _loginActivities.value = parsedLogins

            val savedBetsSet = sharedPreferences?.getStringSet("tournament_bets_set", emptySet()) ?: emptySet()
            val parsedBets = savedBetsSet.mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size >= 10) {
                    TournamentBet(
                        id = parts[0],
                        tournamentId = parts[1],
                        tournamentTitle = parts[2],
                        userId = parts[3],
                        userName = parts[4],
                        gameId = parts[5],
                        googleId = parts[6],
                        betAmount = parts[7].toDoubleOrNull() ?: 0.0,
                        timestamp = parts[8],
                        status = parts[9]
                    )
                } else null
            }.sortedByDescending { it.timestamp }
            _bets.value = parsedBets
        }
    }

    private fun persistUsers() {
        val prefs = sharedPreferences ?: return
        val set = _users.value.map { u ->
            "${u.id}|${u.firstName}|${u.lastName}|${u.username}|${u.email}|${u.phone}|${u.kycStatus}|${u.kycDocumentType}|${u.kycDocumentId}|${u.walletBalance}|${u.totalEarnings}|${u.isBanned}|${u.joinedDate}|${u.profilePictureUri}"
        }.toHashSet()
        prefs.edit().remove("users_persistent_set").putStringSet("users_persistent_set", set).apply()
    }

    fun recordLogin(userName: String, preferredId: String) {
        val prefs = sharedPreferences
        val lastLoggedUser = prefs?.getString("last_session_logged_user", null)
        if (lastLoggedUser == preferredId) {
            return
        }
        prefs?.edit()?.putString("last_session_logged_user", preferredId)?.apply()

        val timestamp = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        val record = LoginActivityRecord(userName = userName, preferredId = preferredId, timestamp = timestamp)
        _loginActivities.update { listOf(record) + it }

        val currentSet = prefs?.getStringSet("login_records_set", mutableSetOf()) ?: mutableSetOf()
        val newEntry = "${record.id}|${record.userName}|${record.preferredId}|${record.timestamp}"
        val updatedSet = mutableSetOf(newEntry) + currentSet
        prefs?.edit()?.putStringSet("login_records_set", updatedSet)?.apply()
    }

    fun saveLoggedInSession(userId: String, role: String) {
        sharedPreferences?.edit()?.putString("logged_in_user_id", userId)?.putString("logged_in_role", role)?.apply()
    }

    fun getLoggedInSession(): Pair<String?, String?> {
        val userId = sharedPreferences?.getString("logged_in_user_id", null)
        val role = sharedPreferences?.getString("logged_in_role", null)
        return Pair(userId, role)
    }

    fun clearLoggedInSession() {
        sharedPreferences?.edit()
            ?.remove("logged_in_user_id")
            ?.remove("logged_in_role")
            ?.remove("last_session_logged_user")
            ?.apply()
    }

    fun placeTournamentBet(tournamentId: String, userId: String, betAmount: Double): Boolean {
        val user = _users.value.find { it.id == userId } ?: return false
        val tournament = _tournaments.value.find { it.id == tournamentId } ?: return false

        // Check slot limit of 48 max
        if (tournament.registeredTeams >= 48) {
            return false
        }
        if (user.walletBalance < betAmount) {
            return false
        }

        // Deduct from wallet
        _users.update { list ->
            list.map { if (it.id == userId) it.copy(walletBalance = it.walletBalance - betAmount) else it }
        }
        persistUsers()

        // Update tournament registered teams (prize pool remains strictly fixed at initial amount)
        _tournaments.update { list ->
            list.map { if (it.id == tournamentId) it.copy(registeredTeams = it.registeredTeams + 1) else it }
        }

        val timestamp = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        val record = TournamentBet(
            tournamentId = tournament.id,
            tournamentTitle = tournament.title,
            userId = user.id,
            userName = user.username,
            gameId = user.kycDocumentId,
            googleId = user.email,
            betAmount = betAmount,
            timestamp = timestamp,
            status = "Confirmed"
        )
        _bets.update { listOf(record) + it }

        val prefs = sharedPreferences
        if (prefs != null) {
            val currentSet = prefs.getStringSet("tournament_bets_set", mutableSetOf()) ?: mutableSetOf()
            val newEntry = "${record.id}|${record.tournamentId}|${record.tournamentTitle}|${record.userId}|${record.userName}|${record.gameId}|${record.googleId}|${record.betAmount}|${record.timestamp}|${record.status}"
            val updatedSet = mutableSetOf(newEntry) + currentSet
            prefs.edit().putStringSet("tournament_bets_set", updatedSet).apply()
        }
        return true
    }

    fun updateAdminStaticPayment(upiId: String, qrFilePath: String?) {
        val editor = sharedPreferences?.edit()
        if (upiId.isNotBlank()) {
            _adminStaticUpiId.value = upiId
            editor?.putString("admin_upi_id", upiId)
        }
        if (qrFilePath != null) {
            _adminStaticQrPath.value = qrFilePath
            editor?.putString("admin_qr_path", qrFilePath)
        }
        editor?.apply()
    }

    fun updateAdminWhatsAppLink(link: String) {
        if (link.isNotBlank()) {
            _adminWhatsAppLink.value = link
            sharedPreferences?.edit()?.putString("admin_whatsapp_link", link)?.apply()
        }
    }

    fun updateUserProfile(userId: String, newName: String, newGameId: String, newAvatarUri: String?) {
        _users.update { list ->
            list.map { user ->
                if (user.id == userId) {
                    val updated = user.copy(
                        username = if (newName.isNotBlank()) newName else user.username,
                        kycDocumentId = if (newGameId.isNotBlank()) newGameId else user.kycDocumentId,
                        profilePictureUri = if (!newAvatarUri.isNullOrBlank()) newAvatarUri else user.profilePictureUri
                    )
                    db?.collection("users")?.document(userId)?.set(updated, com.google.firebase.firestore.SetOptions.merge())
                    updated
                } else user
            }
        }
        persistUsers()
    }

    // Actions
    fun addTournament(tournament: Tournament) {
        _tournaments.update { listOf(tournament) + it }
    }

    fun updateTournamentRoom(tournamentId: String, roomId: String, roomPassword: String) {
        _tournaments.update { list ->
            list.map { if (it.id == tournamentId) it.copy(roomId = roomId, roomPassword = roomPassword) else it }
        }
    }

    fun deleteTournament(tournamentId: String) {
        _tournaments.update { list ->
            list.filter { it.id != tournamentId }
        }
    }

    fun addUser(user: UserProfile) {
        if (_users.value.none { it.id == user.id || it.email == user.email }) {
            _users.update { listOf(user) + it }
        } else {
            // Update existing user profile if already present
            _users.update { list ->
                list.map { existing ->
                    if (existing.id == user.id || existing.email == user.email) {
                        existing.copy(
                            username = user.username.ifBlank { existing.username },
                            profilePictureUri = user.profilePictureUri.ifBlank { existing.profilePictureUri }
                        )
                    } else existing
                }
            }
        }
        db?.collection("users")?.document(user.id)?.set(user, com.google.firebase.firestore.SetOptions.merge())
        persistUsers()
    }

    fun addMatchResult(result: MatchResult) {
        _matchResults.update { listOf(result) + it }
    }

    fun addDispute(dispute: Dispute) {
        _disputes.update { listOf(dispute) + it }
    }

    fun submitWithdrawalRequest(withdrawal: WithdrawalRequest): Boolean {
        if (withdrawal.amount < 50.0) {
            return false
        }
        val user = _users.value.find { it.id == withdrawal.userId } ?: return false
        if (user.walletBalance < withdrawal.amount) {
            return false
        }

        // Enforce maximum daily withdrawal limit of 5,000 per user
        val maxDailyLimit = 5000.0
        val userExistingWithdrawalsToday = _withdrawals.value
            .filter { it.userId == withdrawal.userId }
            .sumOf { it.amount }

        if (userExistingWithdrawalsToday + withdrawal.amount > maxDailyLimit) {
            return false
        }

        // Deduct from wallet immediately upon submission
        _users.update { list ->
            list.map { if (it.id == withdrawal.userId) it.copy(walletBalance = it.walletBalance - withdrawal.amount) else it }
        }
        persistUsers()

        _withdrawals.update { listOf(withdrawal) + it }
        return true
    }

    fun addDepositRequest(request: DepositRequest): Boolean {
        if (request.amount < 10.0 || request.utr.isBlank()) {
            return false
        }
        _depositRequests.update { listOf(request) + it }
        return true
    }

    fun deleteDepositRequest(requestId: String) {
        _depositRequests.update { list ->
            list.filter { it.id != requestId }
        }
    }

    fun deleteWithdrawalRequest(withdrawalId: String) {
        _withdrawals.update { list ->
            list.filter { it.id != withdrawalId }
        }
    }

    fun approveDepositAndCreditWallet(requestId: String, verifiedAmount: Double) {
        val request = _depositRequests.value.find { it.id == requestId }
        if (request != null) {
            _depositRequests.update { list ->
                list.map { if (it.id == requestId) it.copy(status = "Approved") else it }
            }
            _users.update { list ->
                val existingUser = list.find { it.id == request.userId || it.username.equals(request.userName, ignoreCase = true) }
                if (existingUser != null) {
                    list.map { if (it.id == existingUser.id) it.copy(walletBalance = it.walletBalance + verifiedAmount) else it }
                } else {
                    list + UserProfile(
                        id = request.userId,
                        username = request.userName,
                        email = "${request.userName.lowercase()}@clash.io",
                        phone = "+91 9000000000",
                        kycStatus = "Verified",
                        kycDocumentType = "Aadhaar",
                        kycDocumentId = "XXXX-XXXX-1234",
                        walletBalance = verifiedAmount,
                        totalEarnings = 0.0,
                        joinedDate = "Today"
                    )
                }
            }
            persistUsers()
        }
    }

    fun markWithdrawalAsPaid(withdrawalId: String) {
        val withdrawal = _withdrawals.value.find { it.id == withdrawalId }
        if (withdrawal != null) {
            _withdrawals.update { list ->
                list.map { if (it.id == withdrawalId) it.copy(status = "Completed") else it }
            }
        }
    }

    fun updateKycStatus(userId: String, newStatus: String) {
        _users.update { list ->
            list.map { if (it.id == userId) it.copy(kycStatus = newStatus) else it }
        }
        persistUsers()
    }

    fun toggleUserBan(userId: String) {
        _users.update { list ->
            list.map { if (it.id == userId) it.copy(isBanned = !it.isBanned) else it }
        }
        persistUsers()
    }

    fun deleteUser(userId: String) {
        _users.update { list ->
            list.filter { it.id != userId }
        }
        persistUsers()
    }

    fun verifyMatchResult(resultId: String, winner: String) {
        _matchResults.update { list ->
            list.map { if (it.id == resultId) it.copy(status = "Verified", submittedWinner = winner) else it }
        }
    }

    fun resolveDispute(disputeId: String, resolution: String) {
        _disputes.update { list ->
            list.map { if (it.id == disputeId) it.copy(status = resolution) else it }
        }
    }

    fun processWithdrawal(withdrawalId: String, newStatus: String) {
        _withdrawals.update { list ->
            list.map { if (it.id == withdrawalId) it.copy(status = newStatus) else it }
        }
    }

    fun distributePrizes(tournamentId: String, winnerName: String, prizeAmount: Double) {
        _users.update { list ->
            list.map { user ->
                if (user.username.equals(winnerName, ignoreCase = true)) {
                    user.copy(
                        walletBalance = user.walletBalance + prizeAmount,
                        totalEarnings = user.totalEarnings + prizeAmount
                    )
                } else user
            }
        }
        persistUsers()
    }

    fun getStats(): DashboardStats {
        val tList = _tournaments.value
        val uList = _users.value
        val dList = _disputes.value
        val wList = _withdrawals.value
        return DashboardStats(
            totalTournaments = tList.size,
            activeMatches = tList.count { it.status == "Live" },
            totalRevenue = tList.sumOf { it.entryFee * it.registeredTeams },
            pendingKycCount = uList.count { it.kycStatus == "Pending" },
            pendingPayoutsCount = wList.count { it.status == "Pending" },
            openDisputesCount = dList.count { it.status == "Open" },
            flaggedWithdrawalsCount = wList.count { it.isFlagged }
        )
    }
}
