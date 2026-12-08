package com.example.bt4_oop.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.data.model.Category
import com.example.bt4_oop.data.model.DayOption
import com.example.bt4_oop.data.model.Priority
import com.example.bt4_oop.ui.components.AppSwitch
import com.example.bt4_oop.ui.theme.rememberAppColors
import com.example.bt4_oop.ui.viewmodel.TodoViewModel

@Composable
fun EditTaskScreen(
    viewModel: TodoViewModel,
    taskId: Int,
    onCancel: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors(viewModel)
    val tasks by viewModel.tasks.collectAsState()
    val task = tasks.find { it.id == taskId }

    if (task == null) {
        Column(
            modifier = modifier.fillMaxSize().background(colors.screenBg).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Công việc không tồn tại hoặc đã bị xóa.", color = colors.textMuted)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onCancel, colors = ButtonDefaults.buttonColors(containerColor = colors.primary)) {
                Text("Quay lại", color = Color.White)
            }
        }
        return
    }

    var title by rememberSaveable(task.id) { mutableStateOf(task.title) }
    var note by rememberSaveable(task.id) { mutableStateOf(task.note) }
    var category by rememberSaveable(task.id) { mutableStateOf(task.category) }
    var day by rememberSaveable(task.id) { mutableStateOf(task.day) }
    var hour by rememberSaveable(task.id) { mutableIntStateOf(task.hour) }
    var minute by rememberSaveable(task.id) { mutableIntStateOf(task.minute) }
    var reminder by rememberSaveable(task.id) { mutableStateOf(task.reminder) }
    var priority by rememberSaveable(task.id) { mutableStateOf(task.priority) }

    val context = LocalContext.current
    val canSave = title.isNotBlank()

    fun save() {
        if (!canSave) return
        val updatedTask = task.copy(
            title = title.trim(),
            note = note.trim(),
            category = category,
            day = day,
            hour = hour,
            minute = minute,
            priority = priority,
            reminder = reminder
        )
        viewModel.updateTask(updatedTask)
        onSaveSuccess()
    }

    Column(modifier = modifier.fillMaxSize().background(colors.screenBg)) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hủy", color = colors.primary, fontSize = 16.sp, modifier = Modifier.clickable(onClick = onCancel))
            Text("Sửa công việc", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = colors.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text(
                "Lưu", fontSize = 16.sp,
                color = if (canSave) colors.primary else colors.textMuted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(enabled = canSave) { save() }
            )
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            // Card 1: Title and Note
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.cardBg)) {
                val transparentColors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên công việc", color = colors.textMuted) },
                    placeholder = { Text("Ví dụ: Tập thể dục 30 phút", color = colors.textMuted) },
                    colors = transparentColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                TextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú", color = colors.textMuted) },
                    placeholder = { Text("Thêm ghi chú (không bắt buộc)", color = colors.textMuted) },
                    colors = transparentColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 2: Nhóm
            FieldLabel("Nhóm", colors)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Category.entries.forEach { cat ->
                    val sel = cat == category
                    val btnBg = if (sel) cat.bg else colors.cardBg
                    val btnBorderColor = if (sel) cat.fg else colors.divider
                    val btnTextColor = if (sel) cat.fg else colors.textPrimary

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(btnBg)
                            .border(if (sel) 1.5.dp else 1.dp, btnBorderColor, RoundedCornerShape(12.dp))
                            .clickable { category = cat }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cat.label, fontWeight = FontWeight.Bold, color = btnTextColor, fontSize = 15.sp)
                    }
                }
            }

            // Section 3: Ngày
            FieldLabel("Ngày", colors)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DayOption.entries.forEach { d ->
                    val sel = d == day
                    val btnBg = if (sel) (if (colors.isDark) Color(0xFF1E284A) else Color(0xFFE3EAFD)) else colors.cardBg
                    val btnBorderColor = if (sel) colors.primary else colors.divider
                    val btnTextColor = if (sel) colors.primary else colors.textPrimary

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(btnBg)
                            .border(if (sel) 1.5.dp else 1.dp, btnBorderColor, RoundedCornerShape(12.dp))
                            .clickable { day = d }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(d.label, fontWeight = FontWeight.Bold, color = btnTextColor, fontSize = 15.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card 4: Giờ & Nhắc tôi
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.cardBg)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AccessTime, null, tint = colors.textMuted, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Giờ", fontSize = 16.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.divider)
                            .clickable {
                                TimePickerDialog(context, { _, h, m -> hour = h; minute = m }, hour, minute, false).show()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(formatTime12(hour, minute), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.AccessTime, null, tint = colors.textMuted, modifier = Modifier.size(16.dp))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.NotificationsNone, null, tint = colors.textMuted, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nhắc tôi", fontSize = 16.sp, color = colors.textPrimary)
                        Text("Trước 15 phút", fontSize = 12.sp, color = colors.textMuted)
                    }
                    AppSwitch(reminder) { reminder = it }
                }
            }

            // Section 5: Mức ưu tiên
            FieldLabel("Mức ưu tiên", colors)
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.divider).padding(3.dp)
            ) {
                Priority.entries.forEach { p ->
                    val sel = p == priority
                    Text(
                        p.label,
                        textAlign = TextAlign.Center,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        color = if (sel) colors.textPrimary else colors.textMuted,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) colors.cardBg else Color.Transparent)
                            .clickable { priority = p }
                            .padding(vertical = 10.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Bottom Button: Lưu thay đổi
        Button(
            onClick = { save() },
            enabled = canSave,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                disabledContainerColor = colors.divider,
                disabledContentColor = colors.textMuted
            ),
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
        ) {
            Text("Lưu thay đổi", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
