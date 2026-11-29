package com.example.bt4_oop

import com.example.bt4_oop.data.model.Category
import com.example.bt4_oop.data.model.DayOption
import com.example.bt4_oop.data.model.Priority
import com.example.bt4_oop.data.model.SubTask
import com.example.bt4_oop.data.model.TodoTask
import java.text.SimpleDateFormat
import java.util.Locale

private fun parseDateMillis(date: String): Long? = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)?.time
} catch (_: Exception) {
    null
}

fun ApiTask.toTodoTask(baseMillis: Long?): TodoTask {
    val parts = time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    val dayOffset = if (baseMillis == null) 0L else {
        val d = parseDateMillis(date) ?: baseMillis
        Math.round((d - baseMillis) / 86_400_000.0)
    }
    val day = when {
        dayOffset <= 0L -> DayOption.TODAY
        dayOffset == 1L -> DayOption.TOMORROW
        else -> DayOption.THIS_WEEK
    }

    return TodoTask(
        id = id,
        title = title,
        note = note,
        category = if (category.equals("life", ignoreCase = true)) Category.LIFE else Category.STUDY,
        day = day,
        hour = hour,
        minute = minute,
        priority = when (priority.lowercase()) {
            "low" -> Priority.LOW
            "high" -> Priority.HIGH
            else -> Priority.MEDIUM
        },
        reminder = remind,
        done = done,
        subtasks = subtasks.mapIndexed { i, s -> SubTask(i + 1, s.title, s.done) }
    )
}
