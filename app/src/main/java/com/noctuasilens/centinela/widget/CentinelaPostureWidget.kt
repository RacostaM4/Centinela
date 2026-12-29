package com.noctuasilens.centinela.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.noctuasilens.centinela.MainActivity
import com.noctuasilens.centinela.R
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.domain.model.UserRank
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Local AppWidget displaying the latest on-device security posture score and rank.
 */
class CentinelaPostureWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "centinela_prefs"
        private const val KEY_LATEST_SCORE = "latest_security_score"
        private const val KEY_BEST_SCORE = "best_security_score"
        private const val KEY_LATEST_RANK_LEVEL = "latest_rank_level"
        private const val KEY_LAST_AUDIT = "last_audit_timestamp"
        private const val KEY_LANGUAGE = "app_language"

        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, CentinelaPostureWidget::class.java))
            for (id in ids) {
                updateWidget(appContext, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val score = if (prefs.contains(KEY_LATEST_SCORE)) {
                prefs.getInt(KEY_LATEST_SCORE, 0)
            } else {
                prefs.getInt(KEY_BEST_SCORE, -1)
            }
            val rankLevel = prefs.getInt(KEY_LATEST_RANK_LEVEL, -1)
            val lastAudit = prefs.getLong(KEY_LAST_AUDIT, 0L)
            val lang = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))
                ?: AppLanguage.systemDefault()

            val views = RemoteViews(context.packageName, R.layout.widget_centinela_posture)

            if (score >= 0 && lastAudit > 0L) {
                val rank = if (rankLevel >= 0) UserRank.fromLevel(rankLevel) else UserRank.POLLUELO
                val formatter = DateTimeFormatter.ofPattern("dd MMM · HH:mm", Locale.getDefault())
                val formattedDate = Instant.ofEpochMilli(lastAudit)
                    .atZone(ZoneId.systemDefault())
                    .format(formatter)
                views.setTextViewText(R.id.widget_score, "$score%")
                views.setTextViewText(R.id.widget_rank, rank.localizedTitle(lang))
                views.setTextViewText(R.id.widget_updated, formattedDate)
            } else {
                views.setTextViewText(R.id.widget_score, "--%")
                views.setTextViewText(R.id.widget_rank, context.getString(R.string.widget_posture_no_audit))
                views.setTextViewText(R.id.widget_updated, context.getString(R.string.app_name))
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("extra_shortcut_action", "audit")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
