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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Repository
import com.example.data.Tournament
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentsScreen(
    onNavigateToCreate: () -> Unit
) {
    val tournaments by Repository.tournaments.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tournament Management & Brackets", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = NeonCyan,
                contentColor = Color.Black,
                modifier = Modifier.testTag("create_tournament_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create Tournament")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active & Past Tournaments (${tournaments.size})",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = onNavigateToCreate,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = NeonCyan)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Add Event", color = NeonCyan, fontSize = 12.sp)
                    }
                }
            }

            if (tournaments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.SportsEsports, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                            Text(text = "No Tournaments Yet", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Tap the + button to create a manual tournament event.", color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            }

            items(tournaments.size) { index ->
                val t = tournaments[index]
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = when (t.gameTitle) {
                                        "BGMI" -> Color(0xFFE65100)
                                        "Free Fire" -> Color(0xFFD32F2F)
                                        else -> Color(0xFF7B1FA2)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = t.gameTitle,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = t.title,
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = if (t.status == "Live") NeonGreen.copy(alpha = 0.2f) else TextSecondary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = t.status,
                                    color = if (t.status == "Live") NeonGreen else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Team Format", color = TextSecondary, fontSize = 11.sp)
                                Text(text = t.teamFormat, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            Column {
                                Text(text = "Prize Pool", color = TextSecondary, fontSize = 11.sp)
                                Text(text = "₹${t.prizePool}", color = NeonGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text(text = "Entry Fee", color = TextSecondary, fontSize = 11.sp)
                                Text(text = "₹${t.entryFee}", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Map: ${t.mapName} • Starts: ${t.startTime}", color = TextSecondary, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { /* View Brackets */ },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text(text = "Brackets", fontSize = 11.sp)
                                }
                                IconButton(
                                    onClick = { Repository.deleteTournament(t.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Tournament", tint = NeonRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                        var adminRoomId by remember(t.id) { mutableStateOf(t.roomId) }
                        var adminRoomPassword by remember(t.id) { mutableStateOf(t.roomPassword) }
                        var roomSavedMsg by remember(t.id) { mutableStateOf(false) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "Match Room Credentials", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = adminRoomId,
                                    onValueChange = { adminRoomId = it; roomSavedMsg = false },
                                    label = { Text("Room ID") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = adminRoomPassword,
                                    onValueChange = { adminRoomPassword = it; roomSavedMsg = false },
                                    label = { Text("Password") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (roomSavedMsg) {
                                    Text(text = "Room updated!", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                                Button(
                                    onClick = {
                                        Repository.updateTournamentRoom(t.id, adminRoomId, adminRoomPassword)
                                        roomSavedMsg = true
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                ) {
                                    Text("Save Room", color = DarkBackground, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
