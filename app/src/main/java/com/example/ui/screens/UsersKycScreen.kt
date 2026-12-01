package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.Repository
import com.example.data.UserProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun UsersKycScreen() {
    val users by Repository.users.collectAsState()
    var selectedUser by remember { mutableStateOf<UserProfile?>(null) }
    var menuExpandedUser by remember { mutableStateOf<UserProfile?>(null) }
    var filterStatus by remember { mutableStateOf("All") }

    val filteredUsers = when (filterStatus) {
        "Pending" -> users.filter { it.kycStatus == "Pending" }
        "Verified" -> users.filter { it.kycStatus == "Verified" }
        "Rejected" -> users.filter { it.kycStatus == "Rejected" }
        else -> users
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Management & KYC", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
            // Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Pending", "Verified", "Rejected").forEach { status ->
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text(status) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyan
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredUsers.size) { index ->
                    val user = filteredUsers[index]
                    Box {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { selectedUser = user },
                                    onLongClick = { menuExpandedUser = user }
                                ),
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(if (user.isBanned) NeonRed.copy(alpha = 0.2f) else NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = if (user.isBanned) Icons.Default.Block else Icons.Default.Person, contentDescription = null, tint = if (user.isBanned) NeonRed else NeonCyan)
                                        }
                                        Column {
                                             Text(text = "Game Name: ${user.username} ${if (user.isBanned) "[BANNED]" else ""}", color = if (user.isBanned) NeonRed else TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                             Text(text = "Google ID / Email: ${user.email}", color = NeonCyan, fontSize = 12.sp)
                                             Text(text = "Free Fire ID: ${user.kycDocumentId}", color = NeonGold, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                    Surface(
                                        color = when (user.kycStatus) {
                                            "Verified" -> NeonGreen.copy(alpha = 0.2f)
                                            "Pending" -> Color(0xFFFF9800).copy(alpha = 0.2f)
                                            else -> NeonRed.copy(alpha = 0.2f)
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "KYC: ${user.kycStatus}",
                                            color = when (user.kycStatus) {
                                                "Verified" -> NeonGreen
                                                "Pending" -> Color(0xFFFF9800)
                                                else -> NeonRed
                                            },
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
                                        Text(text = "Wallet Balance", color = TextSecondary, fontSize = 11.sp)
                                        Text(text = "₹${user.walletBalance}", color = NeonGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column {
                                        Text(text = "Total Earnings", color = TextSecondary, fontSize = 11.sp)
                                        Text(text = "₹${user.totalEarnings}", color = NeonGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column {
                                        Text(text = "Joined", color = TextSecondary, fontSize = 11.sp)
                                        Text(text = user.joinedDate, color = TextPrimary, fontSize = 12.sp)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Long press item for ban/delete options",
                                        color = TextSecondary.copy(alpha = 0.7f),
                                        fontSize = 10.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { menuExpandedUser = user }) {
                                            Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Options", tint = TextSecondary)
                                        }
                                        TextButton(onClick = { selectedUser = user }) {
                                            Icon(imageVector = Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Review KYC", color = NeonCyan)
                                        }
                                    }
                                }
                            }
                        }

                        // Contextual Dropdown Menu on long press or options click
                        DropdownMenu(
                            expanded = menuExpandedUser == user,
                            onDismissRequest = { menuExpandedUser = null },
                            modifier = Modifier.background(DarkSurface)
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (user.isBanned) "Unban User / Device" else "Ban User / Device ID", color = if (user.isBanned) NeonGreen else NeonRed, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    Repository.toggleUserBan(user.id)
                                    menuExpandedUser = null
                                },
                                leadingIcon = {
                                    Icon(imageVector = if (user.isBanned) Icons.Default.CheckCircle else Icons.Default.Block, contentDescription = null, tint = if (user.isBanned) NeonGreen else NeonRed)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete User Account / App ID", color = NeonRed, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    Repository.deleteUser(user.id)
                                    menuExpandedUser = null
                                },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = NeonRed)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedUser?.let { user ->
        AlertDialog(
            onDismissRequest = { selectedUser = null },
            title = { Text("Complete User Details", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("First Name: ${user.firstName.ifBlank { "N/A" }}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Last Name: ${user.lastName.ifBlank { "N/A" }}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Username: ${user.username}", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Phone: ${user.phone}", color = TextSecondary, fontSize = 13.sp)
                    Text("Email: ${user.email}", color = TextSecondary, fontSize = 13.sp)
                    Text("KYC Status: ${user.kycStatus}", color = NeonGold, fontSize = 13.sp)
                    Text("Free Fire ID / Doc ID: ${user.kycDocumentId}", color = TextSecondary, fontSize = 13.sp)
                    Text("Wallet Balance: ₹${user.walletBalance}", color = NeonGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Total Earnings: ₹${user.totalEarnings}", color = NeonGreen, fontSize = 13.sp)
                    Text("Joined Date: ${user.joinedDate}", color = TextSecondary, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            Repository.updateKycStatus(user.id, "Verified")
                            selectedUser = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                    ) {
                        Text("Approve KYC", color = Color.Black)
                    }
                    Button(
                        onClick = {
                            Repository.updateKycStatus(user.id, "Rejected")
                            selectedUser = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed)
                    ) {
                        Text("Reject", color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUser = null }) {
                    Text("Close", color = TextSecondary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}
