package com.nutrisport.shared.intent

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import com.nutrisport.shared.util.ActivityProvider

private const val TAG = "AndroidIntent"

class AndroidIntent(
    private val activityProvider: ActivityProvider
) : com.nutrisport.shared.intent.Intent {
    override fun openWebUrl(
        url: String,
        onNoBrowserFound: (() -> Unit)?
    ) {
        val webpage = if (url.startsWith("http://") || url.startsWith("https://")) url
        else "https://$url"

        Log.d(TAG, "Opening URL: $webpage")

        val intent = Intent(Intent.ACTION_VIEW, webpage.toUri())

        try {
            activityProvider.getCurrentActivity()!!.startActivity(intent)
            Log.d(TAG, "Successfully opened URL.")
        } catch (e: ActivityNotFoundException) {
            onNoBrowserFound?.invoke()
            e.printStackTrace()
            Log.e(TAG, "No browser found to open URL: $webpage")
        }
    }
}