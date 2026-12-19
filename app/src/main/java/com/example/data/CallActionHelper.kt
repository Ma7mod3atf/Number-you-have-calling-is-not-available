package com.example.data

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.R

/**
 * Executes GSM MMI codes cleanly via ACTION_CALL (when user enabled direct call
 * and granted CALL_PHONE) or zero-permission ACTION_DIAL fallback.
 */
object CallActionHelper {

    fun hasCallPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun executeMmiCode(
        context: Context,
        code: String,
        preferDirectCall: Boolean,
        fromBackground: Boolean = false,
    ): Boolean {
        val telUri = Uri.parse("tel:${Uri.encode(code)}")
        val canCallDirectly = preferDirectCall && hasCallPermission(context)

        val intent = Intent(
            if (canCallDirectly) Intent.ACTION_CALL else Intent.ACTION_DIAL,
            telUri,
        ).apply {
            if (fromBackground) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        return try {
            context.startActivity(intent)
            val message = if (canCallDirectly) {
                context.getString(R.string.toast_dialing, code)
            } else {
                context.getString(R.string.toast_opening_dialer, code)
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            true
        } catch (_: SecurityException) {
            // Gracefully fall back to dialer if permission was revoked in system settings
            try {
                val dialIntent = Intent(Intent.ACTION_DIAL, telUri).apply {
                    if (fromBackground) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(dialIntent)
                Toast.makeText(
                    context,
                    context.getString(R.string.toast_opening_dialer, code),
                    Toast.LENGTH_SHORT,
                ).show()
                true
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    context.getString(R.string.toast_no_dialer),
                    Toast.LENGTH_SHORT,
                ).show()
                false
            }
        } catch (_: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.toast_no_dialer),
                Toast.LENGTH_SHORT,
            ).show()
            false
        }
    }

    fun copyCodeToClipboard(context: Context, code: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("MMI Code", code))
        Toast.makeText(
            context,
            context.getString(R.string.toast_copied, code),
            Toast.LENGTH_SHORT,
        ).show()
    }
}
