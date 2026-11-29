package com.example.bt4_oop.data.model

import androidx.compose.ui.graphics.Color
import com.example.bt4_oop.R

val Primary = Color(0xFF2F5BEA)

enum class Category(val label: String, val bg: Color, val fg: Color) {
    STUDY("Học tập", Color(0xFFE3EAFD), Primary),
    LIFE("Cuộc sống", Color(0xFFFFE6D5), Color(0xFFB5470C))
}

enum class DayOption(val label: String) {
    TODAY("Hôm nay"),
    TOMORROW("Ngày mai"),
    THIS_WEEK("Tuần này")
}

enum class Priority(val label: String) {
    LOW("Thấp"),
    MEDIUM("Vừa"),
    HIGH("Cao")
}

enum class NotiType { DUE_SOON, OVERDUE, SUCCESS, REMINDER }

enum class ThemeMode { LIGHT, DARK, AUTO }

data class SubTask(
    val id: Int,
    val title: String,
    val done: Boolean = false
)

data class TodoTask(
    val id: Int,
    val title: String,
    val note: String = "",
    val category: Category,
    val day: DayOption,
    val hour: Int,
    val minute: Int,
    val priority: Priority = Priority.MEDIUM,
    val reminder: Boolean = true,
    val done: Boolean = false,
    val subtasks: List<SubTask> = emptyList()
) {
    val timeText: String get() = "%02d:%02d".format(hour, minute)
}

data class AppNotification(
    val id: Int,
    val type: NotiType,
    val title: String,
    val message: String,
    val time: String,
    val unread: Boolean
)

data class OnboardingPage(
    val imageRes: Int,
    val title: String,
    val description: String
)

val onboardingPages = listOf(
    OnboardingPage(
        imageRes = R.drawable.b,
        title = "Mọi việc, gọn trong một chỗ",
        description = "Ghi lại bài tập, việc nhà, lịch hẹn. Không còn quên việc nào."
    ),
    OnboardingPage(
        imageRes = R.drawable.c,
        title = "Chia theo Học tập và Cuộc sống",
        description = "Mỗi việc có nhóm riêng, nhìn là biết hôm nay cần lo gì."
    ),
    OnboardingPage(
        imageRes = R.drawable.d,
        title = "Nhắc đúng lúc.",
        description = "Bật thông báo để UTH Todo nhắc bạn trước hạn chót."
    )
)
