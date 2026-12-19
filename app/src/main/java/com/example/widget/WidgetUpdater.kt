package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppPrefsRepository

object WidgetUpdater {

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)

        val controlIds = manager.getAppWidgetIds(
            ComponentName(context, CallGuardWidgetProvider::class.java),
        )
        controlIds.forEach { id ->
            updateControlWidget(context, manager, id)
        }

        val compactIds = manager.getAppWidgetIds(
            ComponentName(context, CallGuardCompactWidgetProvider::class.java),
        )
        compactIds.forEach { id ->
            updateCompactWidget(context, manager, id)
        }
    }

    fun updateControlWidget(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
    ) {
        val state = AppPrefsRepository(context).load()
        val views = RemoteViews(context.packageName, R.layout.widget_call_guard)

        val statusDot = if (state.isServiceActive) {
            R.drawable.bg_status_dot_active
        } else {
            R.drawable.bg_status_dot_available
        }
        val titleText = if (state.isServiceActive) {
            "${state.carrier.shortNameAr} • ${context.getString(R.string.status_active_short)}"
        } else {
            "${state.carrier.shortNameAr} • ${context.getString(R.string.status_inactive_short)}"
        }

        views.setImageViewResource(R.id.widget_status_dot, statusDot)
        views.setTextViewText(R.id.widget_title, titleText)
        views.setTextViewText(R.id.widget_carrier_code, state.activePreset.code)

        views.setOnClickPendingIntent(
            R.id.widget_root,
            openAppPendingIntent(context),
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_activate,
            widgetActionPendingIntent(context, WidgetActionActivity.ACTION_ACTIVATE, 101),
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_cancel,
            widgetActionPendingIntent(context, WidgetActionActivity.ACTION_CANCEL, 102),
        )

        manager.updateAppWidget(appWidgetId, views)
    }

    fun updateCompactWidget(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
    ) {
        val state = AppPrefsRepository(context).load()
        val views = RemoteViews(context.packageName, R.layout.widget_call_guard_compact)

        if (state.isServiceActive) {
            views.setInt(
                R.id.widget_compact_root,
                "setBackgroundResource",
                R.drawable.bg_widget_compact_active,
            )
            views.setImageViewResource(R.id.widget_compact_icon, R.drawable.ic_phone_off)
            views.setTextViewText(
                R.id.widget_compact_label,
                context.getString(R.string.status_active_short),
            )
        } else {
            views.setInt(
                R.id.widget_compact_root,
                "setBackgroundResource",
                R.drawable.bg_widget_compact_available,
            )
            views.setImageViewResource(R.id.widget_compact_icon, R.drawable.ic_phone_active)
            views.setTextViewText(
                R.id.widget_compact_label,
                context.getString(R.string.status_inactive_short),
            )
        }

        views.setOnClickPendingIntent(
            R.id.widget_compact_root,
            widgetActionPendingIntent(context, WidgetActionActivity.ACTION_TOGGLE, 103),
        )

        manager.updateAppWidget(appWidgetId, views)
    }

    private fun widgetActionPendingIntent(
        context: Context,
        action: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, WidgetActionActivity::class.java).apply {
            this.action = action
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
