package com.example.widget

import android.app.Activity
import android.os.Bundle
import com.example.data.AppPrefsRepository
import com.example.data.CallActionHelper

/**
 * Translucent trampoline Activity launched by home screen widget PendingIntents.
 * Avoids Android 12–16 background activity launch restrictions completely while
 * executing ACTION_CALL / ACTION_DIAL and updating widget state immediately.
 */
class WidgetActionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repo = AppPrefsRepository(this)
        val state = repo.load()
        val action = intent?.action

        when (action) {
            ACTION_ACTIVATE -> {
                val ok = CallActionHelper.executeMmiCode(
                    context = this,
                    code = state.activePreset.code,
                    preferDirectCall = state.directCallEnabled,
                )
                if (ok) {
                    repo.setServiceActive(true)
                    WidgetUpdater.updateAll(this)
                }
            }

            ACTION_CANCEL -> {
                val ok = CallActionHelper.executeMmiCode(
                    context = this,
                    code = state.effectiveCancelCode,
                    preferDirectCall = state.directCallEnabled,
                )
                if (ok) {
                    repo.setServiceActive(false)
                    WidgetUpdater.updateAll(this)
                }
            }

            ACTION_TOGGLE -> {
                val targetActive = !state.isServiceActive
                val code = if (targetActive) state.activePreset.code else state.effectiveCancelCode
                val ok = CallActionHelper.executeMmiCode(
                    context = this,
                    code = code,
                    preferDirectCall = state.directCallEnabled,
                )
                if (ok) {
                    repo.setServiceActive(targetActive)
                    WidgetUpdater.updateAll(this)
                }
            }
        }

        finish()
        overridePendingTransition(0, 0)
    }

    companion object {
        const val ACTION_ACTIVATE = "com.example.widget.ACTION_ACTIVATE"
        const val ACTION_CANCEL = "com.example.widget.ACTION_CANCEL"
        const val ACTION_TOGGLE = "com.example.widget.ACTION_TOGGLE"
    }
}
