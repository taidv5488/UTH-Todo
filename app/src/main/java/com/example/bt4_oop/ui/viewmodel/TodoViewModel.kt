package com.example.bt4_oop.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bt4_oop.data.model.AppNotification
import com.example.bt4_oop.data.model.NotiType
import com.example.bt4_oop.data.model.ThemeMode
import com.example.bt4_oop.data.model.TodoTask
import com.example.bt4_oop.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TodoViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    val tasks: StateFlow<List<TodoTask>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userName: StateFlow<String> = repository.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Văn Tài")

    val avatarUriString: StateFlow<String?> = repository.avatarUriString
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val notifications = mutableStateListOf(
        AppNotification(1, NotiType.DUE_SOON, "Sắp đến hạn", "Ôn chương 3 – Cấu trúc dữ liệu lúc 14:00.", "13:45", true),
        AppNotification(2, NotiType.OVERDUE, "Đã quá hạn", "Bài đọc tham khảo môn Mạng máy tính chưa xong.", "10:10", true),
        AppNotification(3, NotiType.SUCCESS, "Làm tốt lắm!", "Bạn đã xong 2 việc trong sáng nay.", "11:30", false),
        AppNotification(4, NotiType.REMINDER, "Nhắc việc", "Họp nhóm đồ án trong tuần này.", "Hôm qua", false)
    )

    var themeMode by mutableStateOf(ThemeMode.LIGHT)
    var accentIndex by mutableIntStateOf(0)
    var remindEnabled by mutableStateOf(true)
    var soundEnabled by mutableStateOf(true)
    var dailySummary by mutableStateOf(false)

    init {
        syncWithFirestore()
    }

    fun syncWithFirestore() {
        repository.syncWithFirestore()
    }

    fun syncWithApi() {
        repository.syncWithApi()
    }

    fun addTask(task: TodoTask) {
        repository.addTask(task)
    }

    fun updateTask(task: TodoTask) {
        repository.updateTask(task)
    }

    fun deleteTask(id: Int) {
        repository.deleteTask(id)
    }

    fun toggleTask(id: Int) {
        repository.toggleTask(id)
    }

    fun markAllRead() {
        for (i in notifications.indices) {
            notifications[i] = notifications[i].copy(unread = false)
        }
    }

    fun updateUserProfile(name: String, avatarUri: String?) {
        repository.updateUserProfile(name, avatarUri)
    }

    fun handleGuestLogin(context: Context, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        repository.handleGuestLogin(context, onSuccess, onFailure)
    }
}
