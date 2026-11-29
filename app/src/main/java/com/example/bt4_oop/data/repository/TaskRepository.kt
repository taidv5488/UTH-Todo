package com.example.bt4_oop.data.repository

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.example.bt4_oop.RealtimeDatabaseManager
import com.example.bt4_oop.TaskApi
import com.example.bt4_oop.data.model.Category
import com.example.bt4_oop.data.model.DayOption
import com.example.bt4_oop.data.model.Priority
import com.example.bt4_oop.data.model.SubTask
import com.example.bt4_oop.data.model.TodoTask
import com.example.bt4_oop.toTodoTask
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class TaskRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var tasksListenerRegistration: ListenerRegistration? = null
    private var userProfileListenerRegistration: ListenerRegistration? = null
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
    val tasks: StateFlow<List<TodoTask>> = _tasks.asStateFlow()

    private val _userName = MutableStateFlow("Văn Tài")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _avatarUriString = MutableStateFlow<String?>(null)
    val avatarUriString: StateFlow<String?> = _avatarUriString.asStateFlow()

    fun syncWithFirestore() {
        val uid = auth.currentUser?.uid ?: return

        userProfileListenerRegistration?.remove()
        userProfileListenerRegistration = db.collection("users").document(uid).addSnapshotListener { doc, _ ->
            if (doc != null && doc.exists()) {
                doc.getString("name")?.let { if (it.isNotBlank()) _userName.value = it }
                doc.getString("avatarUri")?.let { _avatarUriString.value = it }
            }
        }

        tasksListenerRegistration?.remove()
        val userTasksRef = db.collection("users").document(uid).collection("tasks")
        tasksListenerRegistration = userTasksRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener

            if (snapshot.isEmpty) {
                val sampleTasks = listOf(
                    TodoTask(1, "Tập thể dục 30 phút", category = Category.LIFE, day = DayOption.TODAY, hour = 6, minute = 30, done = true),
                    TodoTask(
                        2, "Nộp bài tập Lập trình di động",
                        note = "Nộp file .zip lên hệ thống của trường. Nhớ kèm ảnh chụp màn hình app.",
                        category = Category.STUDY, day = DayOption.TODAY, hour = 9, minute = 0, done = true,
                        priority = Priority.HIGH,
                        subtasks = listOf(
                            SubTask(1, "Hoàn thiện màn hình đăng nhập", true),
                            SubTask(2, "Chụp ảnh màn hình app", true),
                            SubTask(3, "Nén file và nộp bài", true)
                        )
                    ),
                    TodoTask(3, "Ôn chương 3 – Cấu trúc dữ liệu", category = Category.STUDY, day = DayOption.TODAY, hour = 14, minute = 0),
                    TodoTask(4, "Đi chợ mua đồ cho tuần", category = Category.LIFE, day = DayOption.TODAY, hour = 17, minute = 30),
                    TodoTask(5, "Gọi điện về nhà", category = Category.LIFE, day = DayOption.TOMORROW, hour = 21, minute = 0),
                    TodoTask(6, "Họp nhóm đồ án", category = Category.STUDY, day = DayOption.THIS_WEEK, hour = 20, minute = 0, priority = Priority.HIGH)
                )
                sampleTasks.forEach { task ->
                    userTasksRef.document(task.id.toString()).set(taskToMap(task))
                }
            } else {
                val list = snapshot.documents.mapNotNull { doc ->
                    val id = doc.getLong("id")?.toInt() ?: doc.id.toIntOrNull() ?: 0
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val note = doc.getString("note") ?: ""
                    val categoryName = doc.getString("category") ?: "STUDY"
                    val dayName = doc.getString("day") ?: "TODAY"
                    val hour = doc.getLong("hour")?.toInt() ?: 12
                    val minute = doc.getLong("minute")?.toInt() ?: 0
                    val priorityName = doc.getString("priority") ?: "MEDIUM"
                    val reminder = doc.getBoolean("reminder") ?: true
                    val done = doc.getBoolean("done") ?: false

                    val subtasks = (doc.get("subtasks") as? List<*>)?.mapNotNull { item ->
                        val m = item as? Map<*, *> ?: return@mapNotNull null
                        SubTask(
                            id = (m["id"] as? Number)?.toInt() ?: 0,
                            title = m["title"] as? String ?: return@mapNotNull null,
                            done = m["done"] as? Boolean ?: false
                        )
                    } ?: emptyList()

                    val category = try { Category.valueOf(categoryName) } catch (_: Exception) { Category.STUDY }
                    val day = try { DayOption.valueOf(dayName) } catch (_: Exception) { DayOption.TODAY }
                    val priority = try { Priority.valueOf(priorityName) } catch (_: Exception) { Priority.MEDIUM }

                    TodoTask(
                        id = id, title = title, note = note, category = category,
                        day = day, hour = hour, minute = minute, priority = priority,
                        reminder = reminder, done = done, subtasks = subtasks
                    )
                }
                _tasks.value = list.sortedBy { it.id }
            }
        }
    }

    fun syncWithApi() {
        repositoryScope.launch {
            TaskApi.listTasks()
                .onSuccess { list ->
                    if (list.isEmpty()) {
                        syncWithFirestore()
                        return@onSuccess
                    }
                    val base = list.mapNotNull { parseDateMillis(it.date) }.minOrNull()
                    val mapped = list.map { it.toTodoTask(base) }.sortedBy { it.id }
                    _tasks.value = mapped
                    Log.d("TASK_REPOSITORY", "Đã tải ${mapped.size} việc từ API")
                }
                .onFailure { syncWithFirestore() }
        }
    }

    private fun parseDateMillis(date: String): Long? = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)?.time
    } catch (_: Exception) {
        null
    }

    private fun taskToMap(task: TodoTask): Map<String, Any> {
        return hashMapOf(
            "id" to task.id,
            "title" to task.title,
            "note" to task.note,
            "category" to task.category.name,
            "day" to task.day.name,
            "hour" to task.hour,
            "minute" to task.minute,
            "priority" to task.priority.name,
            "reminder" to task.reminder,
            "done" to task.done,
            "subtasks" to task.subtasks.map { mapOf("id" to it.id, "title" to it.title, "done" to it.done) },
            "updatedAt" to System.currentTimeMillis()
        )
    }

    fun addTask(task: TodoTask) {
        val newId = (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1
        val taskWithId = task.copy(id = newId)
        _tasks.value = _tasks.value + taskWithId

        TaskApi.createAsync(taskWithId)

        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("tasks")
            .document(taskWithId.id.toString())
            .set(taskToMap(taskWithId))
    }

    fun updateTask(task: TodoTask) {
        val currentList = _tasks.value.toMutableList()
        val i = currentList.indexOfFirst { it.id == task.id }
        if (i >= 0) {
            currentList[i] = task
            _tasks.value = currentList
        }
        TaskApi.patchAsync(task)

        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("tasks")
            .document(task.id.toString())
            .set(taskToMap(task))
    }

    fun deleteTask(id: Int) {
        _tasks.value = _tasks.value.filterNot { it.id == id }
        TaskApi.deleteAsync(id)

        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("tasks")
            .document(id.toString())
            .delete()
    }

    fun toggleTask(id: Int) {
        val currentList = _tasks.value.toMutableList()
        val i = currentList.indexOfFirst { it.id == id }
        if (i >= 0) {
            val updated = currentList[i].copy(done = !currentList[i].done)
            currentList[i] = updated
            _tasks.value = currentList
            TaskApi.patchAsync(updated)

            val uid = auth.currentUser?.uid ?: return
            db.collection("users").document(uid).collection("tasks")
                .document(id.toString())
                .update("done", updated.done)
        }
    }

    fun updateUserProfile(name: String, avatarUri: String?) {
        _userName.value = name
        _avatarUriString.value = avatarUri

        val uid = auth.currentUser?.uid ?: return
        val updates = hashMapOf<String, Any?>(
            "name" to name,
            "avatarUri" to avatarUri,
            "updatedAt" to System.currentTimeMillis()
        )
        db.collection("users").document(uid).set(updates, SetOptions.merge())
    }

    fun handleGuestLogin(context: Context, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        auth.signInAnonymously().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = task.result?.user
                if (user != null) {
                    val userData = hashMapOf<String, Any>(
                        "uid" to user.uid,
                        "isAnonymous" to user.isAnonymous,
                        "createdAt" to System.currentTimeMillis()
                    )
                    RealtimeDatabaseManager.getUserRef(user.uid).updateChildren(userData)
                    db.collection("users").document(user.uid).set(userData, SetOptions.merge())

                    val analytics = FirebaseAnalytics.getInstance(context)
                    val bundle = Bundle().apply {
                        putString(FirebaseAnalytics.Param.METHOD, "anonymous")
                    }
                    analytics.logEvent(FirebaseAnalytics.Event.LOGIN, bundle)
                }

                syncWithFirestore()
                onSuccess()
            } else {
                val err = task.exception?.localizedMessage ?: "Đăng nhập thất bại"
                onFailure(err)
            }
        }
    }
}
