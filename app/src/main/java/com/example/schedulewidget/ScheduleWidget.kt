package com.example.schedulewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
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

        private fun parseMinutes(timeStr: String): Int? {
            val parts = timeStr.trim().split(":")
            if (parts.size != 2) return null
            val h = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            return h * 60 + m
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

            // Применяем выбранный фон и прозрачность
            val bgHex = prefs.getString("bg_color", "#121212") ?: "#121212"
            val alphaPercent = prefs.getInt("bg_alpha", 85)
            val alphaByte = (alphaPercent * 255) / 100
            val baseColor = try { Color.parseColor(bgHex) } catch (_: Exception) { Color.parseColor("#121212") }
            val finalColor = Color.argb(alphaByte, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
            views.setInt(R.id.iv_widget_bg, "setColorFilter", finalColor)

            views.setTextViewText(R.id.tv_day_title, DAYS_RU[dayOfWeek] ?: "СЕГОДНЯ")

            if (rawText.isEmpty()) {
                views.setTextViewText(R.id.tv_status_title, "СЛЕДУЮЩИЙ")
                views.setTextViewText(R.id.tv_next_lesson, "Свободно")
                views.setTextViewText(R.id.tv_next_time, "Нажми, чтобы задать")
                views.setTextViewText(R.id.tv_full_schedule, "Расписание не заполнено")
            } else {
                val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                var statusTitle = "СТАТУС"
                var nextLesson = "Уроки закончились"
                var nextTime = "Отдыхай"

                for (line in lines) {
                    val parts = line.split(" ", limit = 2)
                    if (parts.size == 2 && parts[0].contains(":")) {
                        val timeRange = parts[0]
                        val lessonName = parts[1].trim()

                        if (timeRange.contains("-")) {
                            val bounds = timeRange.split("-", limit = 2)
                            val startMin = parseMinutes(bounds[0]) ?: continue
                            val endMin = parseMinutes(bounds[1]) ?: continue

                            if (currentMinutes in startMin until endMin) {
                                statusTitle = "СЕЙЧАС"
                                nextLesson = lessonName
                                nextTime = timeRange
                                break
                            } else if (currentMinutes < startMin) {
                                statusTitle = "СЛЕДУЮЩИЙ"
                                nextLesson = lessonName
                                nextTime = timeRange
                                break
                            }
                        } else {
                            // На случай если кто-то ввёл без времени окончания: "08:30 Физика"
                            val startMin = parseMinutes(timeRange) ?: continue
                            if (currentMinutes < startMin) {
                                statusTitle = "СЛЕДУЮЩИЙ"
                                nextLesson = lessonName
                                nextTime = "с $timeRange"
                                break
                            }
                        }
                    }
                }

                views.setTextViewText(R.id.tv_status_title, statusTitle)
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
