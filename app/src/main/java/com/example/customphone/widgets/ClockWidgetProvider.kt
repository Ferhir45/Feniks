package com.example.customphone.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.customphone.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val color = prefs.getInt("clock_color", 0xFF80DEEA.toInt())
        val now = Calendar.getInstance().time
        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val dateText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
            .format(now).replaceFirstChar { it.uppercase() }

        appWidgetIds.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setTextViewText(R.id.widget_time, timeText)
            views.setTextViewText(R.id.widget_date, dateText)
            views.setTextColor(R.id.widget_time, color)
            views.setTextColor(R.id.widget_date, color)
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}
