package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri

object ObsHelper {
    /**
     * Safely attempts to launch OBS Studio using custom protocol URLs (obs:// or obsstudio://).
     * Returns true if intent was sent successfully, false if the protocol handler is not registered.
     */
    fun openObs(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("obs://"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            try {
                val intent2 = Intent(Intent.ACTION_VIEW, Uri.parse("obsstudio://"))
                intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent2)
                true
            } catch (e2: Exception) {
                false
            }
        }
    }
}
