package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Dispute
import com.example.data.MatchResult
import com.example.data.Repository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisputesScreen() {
    val matchResults by Repository.matchResults.collectAsState()
    val disputes by Repository.disputes.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Results Verification, 1: Disputes, 2: Prize Distribution

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results, Disputes & Prize Distribution", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = NeonCyan
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Match Results (${matchResults.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Disputes (${disputes.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Prize Payouts") }
                )
            }

            when (selectedTab) {
                0 -> MatchResultsTab(matchResults)
                1 -> DisputesTab(disputes)
                2 -> PrizeDistributionTab()
            }
        }
    }
}

@Composable
fun MatchResultsTab(results: List<MatchResult>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(results.size) { index ->
            val res = results[index]
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = res.tournamentName, color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Surface(
                            color = if (res.status == "Verified") NeonGreen.copy(alpha = 0.2f) else Color(0xFFFF9800).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = res.status,
                                color = if (res.status == "Verified") NeonGreen else Color(0xFFFF9800),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(text = res.matchName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = res.teamA, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(text = "Score: ${res.scoreTeamA}", color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(text = "VS", color = NeonGold, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = res.teamB, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(text = "Score: ${res.scoreTeamB}", color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    Text(text = "Submitted Winner: ${res.submittedWinner}", color = TextSecondary, fontSize = 12.sp)

                    if (res.status != "Verified") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { Repository.verifyMatchResult(res.id, res.submittedWinner) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Verify & Confirm Winner", color = Color.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DisputesTab(disputes: List<Dispute>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(disputes.size) { index ->
            val disp = disputes[index]
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = disp.tournamentName, color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Surface(
                            color = NeonRed.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = disp.status,
                                color = NeonRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(text = "Raised by: ${disp.raisedBy}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(text = "Reason: ${disp.reason}", color = TextSecondary, fontSize = 13.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { Repository.resolveDispute(disp.id, "Resolved - Rematch") },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Order Rematch", fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { Repository.resolveDispute(disp.id, "Resolved - Winner Declared") },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Resolve Dispute", color = Color.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrizeDistributionTab() {
    var winnerName by remember { mutableStateOf("") }
    var prizeAmount by remember { mutableStateOf("") }
    var tournamentTitle by remember { mutableStateOf("Sky Clash Pro League S4") }
    var successMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Automated Prize Distribution", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = "Instantly credit prize pool earnings directly to winners' in-app wallets with audit logging.", color = TextSecondary, fontSize = 13.sp)

        OutlinedTextField(
            value = tournamentTitle,
            onValueChange = { tournamentTitle = it },
            label = { Text("Tournament Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = winnerName,
            onValueChange = { winnerName = it },
            label = { Text("Winner Username (e.g. ShadowSniper)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = prizeAmount,
            onValueChange = { prizeAmount = it },
            label = { Text("Prize Amount (₹)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                val amt = prizeAmount.toDoubleOrNull() ?: 0.0
                if (winnerName.isNotBlank() && amt > 0.0) {
                    Repository.distributePrizes("t1", winnerName, amt)
                    successMsg = "Successfully distributed ₹$amt to $winnerName's wallet!"
                    winnerName = ""
                    prizeAmount = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonGold)
        ) {
            Text("Distribute Prize Instantly", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        if (successMsg.isNotBlank()) {
            Text(text = successMsg, color = NeonGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
