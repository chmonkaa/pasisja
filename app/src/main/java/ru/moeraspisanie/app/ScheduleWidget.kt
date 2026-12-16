package ru.moeraspisanie.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> update(context, manager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "ru.moeraspisanie.app.UPDATE_WIDGET") {
            val manager = AppWidgetManager.getInstance(context)
            val component = android.content.ComponentName(context, ScheduleWidget::class.java)
            manager.getAppWidgetIds(component).forEach { update(context, manager, it) }
        }
    }

    private fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.schedule_widget)
        val day = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
        val label = if (day in 0..4) ScheduleStore.days[day] else "Выходной"
        val lessons = ScheduleStore.load(context)[day].orEmpty()
        val content = if (lessons.isEmpty()) "На сегодня уроков нет" else lessons.take(4).joinToString("\n") {
            "${it.start}  ${it.name}" + if (it.room.isBlank()) "" else " · ${it.room}"
        }
        views.setTextViewText(R.id.widget_day, label)
        views.setTextViewText(R.id.widget_lessons, content)
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        views.setOnClickPendingIntent(R.id.widget_title, open)
        views.setOnClickPendingIntent(R.id.widget_day, open)
        views.setOnClickPendingIntent(R.id.widget_lessons, open)
        manager.updateAppWidget(id, views)
    }
}
