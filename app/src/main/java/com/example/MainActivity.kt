package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.*
import com.example.ads.AdMobHelper
import com.example.data.Repository
import com.example.data.UserProfile
import com.example.ui.components.AdminScaffold
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.android.gms.ads.MobileAds
import androidx.compose.ui.platform.LocalContext
import com.example.utils.InAppUpdateManager
import com.example.utils.InAppUpdateDialog

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permission granted/denied if required
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Repository.init(this)
        MobileAds.initialize(this) {}
        AdMobHelper.loadInterstitial(this)

        // Request storage permissions if below Android 10 (API 29)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            val permissionsToRequest = mutableListOf<String>()
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            if (permissionsToRequest.isNotEmpty()) {
                requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
            }
        }

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                var showStartupUpdateDialog by remember { mutableStateOf(false) }
                var remoteRelease by remember { mutableStateOf(InAppUpdateManager.getLatestReleaseInfo()) }
                val (currentCode, currentName) = remember { InAppUpdateManager.getCurrentVersionInfo(context) }

                LaunchedEffect(Unit) {
                    val fetched = InAppUpdateManager.fetchFirestoreReleaseInfo(context)
                    remoteRelease = fetched
                    if (fetched.versionCode > currentCode) {
                        showStartupUpdateDialog = true
                    }
                }

                if (showStartupUpdateDialog) {
                    InAppUpdateDialog(
                        currentVersionName = currentName,
                        latestRelease = remoteRelease,
                        onDismiss = { showStartupUpdateDialog = false }
                    )
                }

                val (savedUserId, savedRole) = remember { Repository.getLoggedInSession() }
                var currentRole by remember { mutableStateOf(savedRole ?: "login") } // "login", "player", "admin"
                val users by Repository.users.collectAsState()
                var loggedInUser by remember { 
                    mutableStateOf(
                        if (savedRole == "player" && savedUserId != null) {
                            users.find { it.id == savedUserId } ?: UserProfile(
                                id = savedUserId, username = "Player", email = "player@clash.io", phone = "",
                                kycStatus = "Verified", kycDocumentType = "Free Fire ID", kycDocumentId = savedUserId,
                                walletBalance = 0.0, totalEarnings = 0.0, joinedDate = "Today"
                            )
                        } else null
                    )
                }

                when (currentRole) {
                    "login" -> LoginScreen(
                        onLoginAsPlayer = { user ->
                            loggedInUser = user
                            currentRole = "player"
                            Repository.saveLoggedInSession(user.id, "player")
                            AdMobHelper.showInterstitial(this)
                        },
                        onLoginAsAdmin = {
                            currentRole = "admin"
                            Repository.saveLoggedInSession("admin", "admin")
                            AdMobHelper.showInterstitial(this)
                        }
                    )
                    "player" -> PlayerScreen(
                        currentUser = loggedInUser ?: users.firstOrNull() ?: UserProfile(
                            username = "Player", email = "player@clash.io", phone = "",
                            kycStatus = "Verified", kycDocumentType = "Free Fire ID", kycDocumentId = "FF12345",
                            walletBalance = 0.0, totalEarnings = 0.0, joinedDate = "Today"
                        ),
                        onLogout = { 
                            Repository.clearLoggedInSession()
                            currentRole = "login"
                            loggedInUser = null 
                        }
                    )
                    "admin" -> AdminScaffold(
                        onLogout = {
                            Repository.clearLoggedInSession()
                            currentRole = "login"
                        }
                    )
                }
            }
        }
    }
}
