package com.example.wellbeats

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class WellBeatsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val habitsManager = HabitsManager(context)
            val habits = habitsManager.getAllHabits()
            val completedHabits = habits.count { it.isCompletedToday }
            val totalHabits = habits.size
            val progress = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0

            val views = RemoteViews(context.packageName, R.layout.widget_wellbeats)
            views.setTextViewText(R.id.widget_progress_text, "$progress%")
            views.setTextViewText(R.id.widget_habits_text, "$completedHabits of $totalHabits")
            views.setProgressBar(R.id.widget_progress_bar, 100, progress, false)

            // Set up click intent to open the app
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

