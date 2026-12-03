package com.schedule.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDateTime
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter

data class Lesson(val name: String, val start: String, val end: String)

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    companion object {
        private val schedule = mapOf(
            DayOfWeek.MONDAY to listOf(
                Lesson("Классный час", "14:15", "15:00"),
                Lesson("Казахский язык и литература", "15:05", "15:50"),
                Lesson("Казахский язык и литература", "16:05", "16:50"),
                Lesson("Естествознание", "17:00", "17:45"),
                Lesson("Физ. культура", "17:50", "18:35"),
                Lesson("Физ. культура", "18:40", "19:25")
            ),
            DayOfWeek.TUESDAY to listOf(
                Lesson("Математика", "14:15", "15:00"),
                Lesson("Математика", "15:05", "15:50"),
                Lesson("Информатика и искусственный интеллект", "16:05", "16:50"),
                Lesson("Художественный труд", "17:00", "17:45"),
                Lesson("Русский язык", "17:50", "18:35"),
                Lesson("Естествознание", "18:40", "19:25")
            ),
            DayOfWeek.WEDNESDAY to listOf(
                Lesson("История Казахстана", "14:15", "15:00"),
                Lesson("История Казахстана", "15:05", "15:50"),
                Lesson("Математика", "16:05", "16:50"),
                Lesson("Математика", "17:00", "17:45"),
                Lesson("Русский язык", "17:50", "18:35"),
                Lesson("Русский язык", "18:40", "19:25")
            ),
            DayOfWeek.THURSDAY to listOf(
                Lesson("Русская литература", "14:15", "15:00"),
                Lesson("Русская литература", "15:05", "15:50"),
                Lesson("Математика", "16:05", "16:50"),
                Lesson("Всемирная история", "17:00", "17:45"),
                Lesson("Информатика–английский", "17:50", "18:35"),
                Lesson("Иностранный язык", "18:40", "19:25")
            ),
            DayOfWeek.FRIDAY to listOf(
                Lesson("Музыка", "14:15", "15:00"),
                Lesson("Физическая культура", "15:05", "15:50"),
                Lesson("Казахский язык и литература", "16:05", "16:50"),
                Lesson("Казахский язык и литература", "17:00", "17:45"),
                Lesson("Иностранный язык", "17:50", "18:35"),
                Lesson("Художественный труд", "18:40", "19:25")
            )
        )

        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val now = LocalDateTime.now()
            val day = now.dayOfWeek
            val lessons = schedule[day].orEmpty()
            val nowText = now.format(DateTimeFormatter.ofPattern("HH:mm"))
            val currentMinutes = now.hour * 60 + now.minute
            val parsed = lessons.map { it to (toMinutes(it.start) to toMinutes(it.end)) }
            val current = parsed.firstOrNull { currentMinutes >= it.second.first && currentMinutes < it.second.second }
            val next = parsed.firstOrNull { currentMinutes < it.second.first }
            val dayName = when(day) {
                DayOfWeek.MONDAY -> "Понедельник"
                DayOfWeek.TUESDAY -> "Вторник"
                DayOfWeek.WEDNESDAY -> "Среда"
                DayOfWeek.THURSDAY -> "Четверг"
                DayOfWeek.FRIDAY -> "Пятница"
                DayOfWeek.SATURDAY -> "Суббота"
                else -> "Воскресенье"
            }
            val status = when {
                current != null -> "Сейчас: ${current.first.name}  •  до ${current.first.end}"
                next != null -> "Далее: ${next.first.name}  •  ${next.first.start}"
                lessons.isNotEmpty() -> "Уроки на сегодня закончились"
                else -> "Сегодня уроков нет"
            }
            val list = if (lessons.isEmpty()) "Отдыхай ✦" else lessons.mapIndexed { i, l ->
                "${i + 1}. ${l.start}–${l.end}  ${l.name}"
            }.joinToString("\n")
            val views = RemoteViews(context.packageName, R.layout.schedule_widget).apply {
                setTextViewText(R.id.day, "$dayName  •  $nowText")
                setTextViewText(R.id.status, status)
                setTextViewText(R.id.lessons, list)
            }
            manager.updateAppWidget(id, views)
        }

        private fun toMinutes(value: String): Int {
            val p = value.split(":")
            return p[0].toInt() * 60 + p[1].toInt()
        }
    }
}
