package com.samrat.sika.ui

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import com.samrat.sika.domain.AssistantAction

object DeviceActionLauncher {
    fun launch(context: Context, action: AssistantAction): Boolean {
        val intent = when (action) {
            AssistantAction.OpenSettings -> Intent(Settings.ACTION_SETTINGS)
            AssistantAction.OpenWifiSettings -> Intent(Settings.ACTION_WIFI_SETTINGS)
            AssistantAction.OpenBluetoothSettings -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            AssistantAction.OpenCamera -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            AssistantAction.OpenDialer -> Intent(Intent.ACTION_DIAL)
            is AssistantAction.SearchWeb -> Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra(SearchManager.QUERY, action.query)
            }
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            if (action is AssistantAction.SearchWeb) {
                try {
                    val fallback = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/search?q=" + Uri.encode(action.query)),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                } catch (_: SecurityException) {
                    false
                }
            } else {
                false
            }
        } catch (_: SecurityException) {
            false
        }
    }
}
