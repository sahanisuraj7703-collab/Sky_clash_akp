package com.example.utils

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

object InAppUpdateManager {

    data class ReleaseInfo(
        val versionCode: Int,
        val versionName: String,
        val releaseNotes: String,
        val downloadUrl: String,
        val isMandatory: Boolean
    )

    // Fetch latest version configuration using Firebase Remote Config 'min_version' parameter and Firestore details
    suspend fun fetchFirestoreReleaseInfo(context: Context): ReleaseInfo = withContext(Dispatchers.IO) {
        try {
            val remoteConfig = FirebaseRemoteConfig.getInstance()
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0) // Fetch immediately for startup check
                .build()
            remoteConfig.setConfigSettingsAsync(configSettings).await()
            remoteConfig.fetchAndActivate().await()

            val minVersionFromRemoteConfig = remoteConfig.getLong("min_version").toInt()
            val effectiveMinVersion = if (minVersionFromRemoteConfig > 0) minVersionFromRemoteConfig else 12

            val dbId = context.getString(com.example.R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)
            val snapshot = db.collection("config").document("app_update").get().await()
            
            if (snapshot.exists()) {
                val serverVersionCode = (snapshot.get("versionCode") as? Number)?.toInt() ?: effectiveMinVersion
                ReleaseInfo(
                    versionCode = maxOf(serverVersionCode, effectiveMinVersion),
                    versionName = snapshot.getString("versionName") ?: "v1.2.0",
                    releaseNotes = snapshot.getString("releaseNotes") ?: "• Performance optimizations & bug fixes",
                    downloadUrl = snapshot.getString("downloadUrl") ?: "https://play.google.com/store/apps/details?id=${context.packageName}",
                    isMandatory = snapshot.getBoolean("isMandatory") ?: (effectiveMinVersion > 10)
                )
            } else {
                ReleaseInfo(
                    versionCode = effectiveMinVersion,
                    versionName = "v1.2.0",
                    releaseNotes = "• Required security and performance update",
                    downloadUrl = "https://play.google.com/store/apps/details?id=${context.packageName}",
                    isMandatory = true
                )
            }
        } catch (e: Exception) {
            getDefaultReleaseInfo(context)
        }
    }

    fun getLatestReleaseInfo(): ReleaseInfo {
        return getDefaultReleaseInfo(null)
    }

    private fun getDefaultReleaseInfo(context: Context?): ReleaseInfo {
        val pkg = context?.packageName ?: "com.example.app"
        return ReleaseInfo(
            versionCode = 12,
            versionName = "v1.2.0",
            releaseNotes = "• Enhanced UPI deep link transaction stability\n• Added automated transaction limits\n• Performance optimizations & bug fixes",
            downloadUrl = "https://play.google.com/store/apps/details?id=$pkg",
            isMandatory = false
        )
    }

    fun getCurrentVersionInfo(context: Context): Pair<Int, String> {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val vCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
            val vName = pInfo.versionName ?: "1.0.0"
            Pair(vCode, vName)
        } catch (e: Exception) {
            Pair(10, "1.0.0")
        }
    }

    fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onProgress: (Float) -> Unit,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val destinationFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "skyclash_update.apk")
            if (destinationFile.exists()) {
                destinationFile.delete()
            }

            val request = DownloadManager.Request(Uri.parse(apkUrl))
                .setTitle("Sky Clash Update")
                .setDescription("Downloading latest application package...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationUri(Uri.fromFile(destinationFile))
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = downloadManager.enqueue(request)

            val onComplete = object : BroadcastReceiver() {
                override fun onReceive(ctxt: Context, intent: Intent) {
                    val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                    if (downloadId == id) {
                        try {
                            ctxt.unregisterReceiver(this)
                            if (destinationFile.exists()) {
                                installApk(ctxt, destinationFile)
                                onSuccess()
                            } else {
                                onError("Downloaded APK file not found.")
                            }
                        } catch (e: Exception) {
                            onError("Installation failed: ${e.message}")
                        }
                    }
                }
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(onComplete, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(onComplete, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
            }
        } catch (e: Exception) {
            onError("Download failed: ${e.message}")
        }
    }

    private fun installApk(context: Context, file: File) {
        val uri: Uri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } else {
            Uri.fromFile(file)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

@Composable
fun InAppUpdateDialog(
    currentVersionName: String,
    latestRelease: InAppUpdateManager.ReleaseInfo,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isDownloading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!latestRelease.isMandatory && !isDownloading) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "New Update Available (${latestRelease.versionName})",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "A new version of Sky Clash is required. Download and install directly within the application.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "Current Version: $currentVersionName", color = TextSecondary, fontSize = 12.sp)
                        Text(text = "Latest Version: ${latestRelease.versionName}", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Release Notes:",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = latestRelease.releaseNotes,
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                if (isDownloading) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = NeonCyan,
                            trackColor = DarkSurfaceVariant
                        )
                        Text(text = "Downloading & preparing update package...", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(text = errorMessage, color = NeonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isDownloading = true
                    errorMessage = ""
                    InAppUpdateManager.downloadAndInstallApk(
                        context = context,
                        apkUrl = latestRelease.downloadUrl,
                        onProgress = { /* progress */ },
                        onSuccess = {
                            isDownloading = false
                        },
                        onError = { err ->
                            isDownloading = false
                            errorMessage = err
                        }
                    )
                },
                enabled = !isDownloading,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text(if (isDownloading) "Downloading..." else "Download & Install Now", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            if (!latestRelease.isMandatory && !isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text("Later", color = TextSecondary)
                }
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(16.dp)
    )
}
