package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobBannerView
import com.example.ui.screens.*
import com.example.ui.theme.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.utils.ObsHelper

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Tournaments : Screen("tournaments", "Tournaments", Icons.Default.SportsEsports)
    object UsersKyc : Screen("users", "Users & KYC", Icons.Default.VerifiedUser)
    object Disputes : Screen("disputes", "Results & Prizes", Icons.Default.Gavel)
    object Payouts : Screen("payouts", "UPI & Wallet", Icons.Default.AccountBalanceWallet)
    object LoginActivity : Screen("login_activity", "Logins", Icons.Default.History)
    object TournamentBets : Screen("tournament_bets", "Bets", Icons.Default.MonetizationOn)
    object CreateTournament : Screen("create_tournament", "Create", Icons.Default.Add)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    var showObsDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }
    var obsStatusMessage by remember { mutableStateOf("") }

    val items = listOf(
        Screen.Dashboard,
        Screen.Tournaments,
        Screen.UsersKyc,
        Screen.Disputes,
        Screen.Payouts,
        Screen.LoginActivity,
        Screen.TournamentBets
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Sky Clash Admin Panel", 
                        color = TextPrimary, 
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ) 
                },
                actions = {
                    // Open OBS Studio button
                    IconButton(onClick = {
                        val launched = ObsHelper.openObs(context)
                        if (launched) {
                            obsStatusMessage = "Attempting to launch OBS Studio via custom protocol URI (obs://)..."
                        } else {
                            obsStatusMessage = "OBS Studio custom protocol handler not detected on this device. Please open OBS Studio manually on your streaming workstation."
                        }
                        showObsDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = "Open OBS Studio",
                            tint = NeonCyan
                        )
                    }
                    IconButton(onClick = { showLogoutConfirmation = true }) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            tint = NeonRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface
                )
            )
        },
        bottomBar = {
            if (currentScreen != Screen.CreateTournament) {
                Column {
                    AdMobBannerView()
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        items.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(imageVector = screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title, fontSize = 9.sp) },
                                selected = currentScreen == screen,
                                onClick = { currentScreen = screen },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan.copy(alpha = 0.15f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                is Screen.Dashboard -> DashboardScreen(
                    onNavigateToTournaments = { currentScreen = Screen.Tournaments },
                    onNavigateToUsers = { currentScreen = Screen.UsersKyc },
                    onNavigateToDisputes = { currentScreen = Screen.Disputes },
                    onNavigateToPayouts = { currentScreen = Screen.Payouts }
                )
                is Screen.Tournaments -> TournamentsScreen(
                    onNavigateToCreate = { currentScreen = Screen.CreateTournament }
                )
                is Screen.UsersKyc -> UsersKycScreen()
                is Screen.Disputes -> DisputesScreen()
                is Screen.Payouts -> WalletPayoutsScreen()
                is Screen.LoginActivity -> LoginActivityScreen()
                is Screen.TournamentBets -> TournamentBetsScreen()
                is Screen.CreateTournament -> CreateTournamentScreen(
                    onNavigateBack = { currentScreen = Screen.Tournaments }
                )
            }
        }
    }

    // OBS Studio Launch Status / Helper Dialog
    if (showObsDialog) {
        AlertDialog(
            onDismissRequest = { showObsDialog = false },
            containerColor = DarkSurface,
            title = {
                Text(text = "OBS Studio Integration", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = obsStatusMessage, color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tip: Standard web browsers and mobile environments cannot always bypass protocol security blocks. If OBS does not open automatically, please open OBS Studio manually on your PC/desktop streaming setup.",
                        color = NeonGold,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showObsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("OK", color = DarkBackground, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = { Text("Confirm Logout", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to exit your account?", color = TextSecondary, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmation = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonRed)
                ) {
                    Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
