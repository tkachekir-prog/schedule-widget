package com.example.schedulewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private val DAYS_RU = mapOf(
            Calendar.MONDAY to "ПОНЕДЕЛЬНИК",
            Calendar.TUESDAY to "ВТОРНИК",
            Calendar.WEDNESDAY to "СРЕДА",
            Calendar.THURSDAY to "ЧЕТВЕРГ",
            Calendar.FRIDAY to "ПЯТНИЦА",
            Calendar.SATURDAY to "СУББОТА",
            Calendar.SUNDAY to "ВОСКРЕСЕНЬЕ"
        )

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidget::class.java))
            for (id in ids) {
                updateAppWidget(context, manager, id)
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val calendar = Calendar.getInstance()
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

            val prefs = context.getSharedPreferences("schedule_prefs", Context.MODE_PRIVATE)
            val rawText = prefs.getString("day_$dayOfWeek", "")?.trim() ?: ""

            views.setTextViewText(R.id.tv_day_title, DAYS_RU[dayOfWeek] ?: "СЕГОДНЯ")

            if (rawText.isEmpty()) {
                views.setTextViewText(R.id.tv_next_lesson, "Свободно")
                views.setTextViewText(R.id.tv_next_time, "Нажми, чтобы задать")
                views.setTextViewText(R.id.tv_full_schedule, "Расписание не заполнено")
            } else {
                val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                var nextLesson = "Уроки закончились"
                var nextTime = "Отдыхай"

                for (line in lines) {
                    val parts = line.split(" ", limit = 2)
                    if (parts.size == 2 && parts[0].contains(":")) {
                        val timeParts = parts[0].split(":")
                        val h = timeParts.getOrNull(0)?.toIntOrNull() ?: continue
                        val m = timeParts.getOrNull(1)?.toIntOrNull() ?: continue
                        val lessonMinutes = h * 60 + m

                        if (lessonMinutes > currentMinutes) {
                            nextLesson = parts[1]
                            nextTime = "в ${parts[0]}"
                            break
                        }
                    }
                }

                views.setTextViewText(R.id.tv_next_lesson, nextLesson)
                views.setTextViewText(R.id.tv_next_time, nextTime)
                views.setTextViewText(R.id.tv_full_schedule, lines.joinToString("\n"))
            }

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
