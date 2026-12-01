package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Repository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentBetsScreen() {
    val bets by Repository.bets.collectAsState()
    val maxSlots = 48
    val filledSlots = bets.size
    val remainingSlots = maxOf(0, maxSlots - filledSlots)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Participant Tracking & Live Bets", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Filled Slots / Max", color = TextSecondary, fontSize = 12.sp)
                        Text(text = "$filledSlots / $maxSlots", color = NeonCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Remaining Slots", color = TextSecondary, fontSize = 12.sp)
                        Text(text = "$remainingSlots", color = NeonGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (bets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No participants or bets recorded yet.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(bets) { bet ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = bet.tournamentTitle, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                                    Text(text = "₹${bet.betAmount}", fontWeight = FontWeight.Bold, color = NeonGreen, fontSize = 16.sp)
                                }
                                Divider(color = DarkBackground, thickness = 1.dp)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "Game Name: ${bet.userName}", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Google ID: ${bet.googleId}", color = NeonCyan, fontSize = 12.sp)
                                    Text(text = "Free Fire ID: ${bet.gameId}", color = NeonGold, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Badge(containerColor = NeonGreen) {
                                        Text(text = "Confirmed Bet", color = DarkBackground, fontWeight = FontWeight.Bold)
                                    }
                                    Text(text = bet.timestamp, color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
