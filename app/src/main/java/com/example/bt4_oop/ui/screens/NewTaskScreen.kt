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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.data.model.Category
import com.example.bt4_oop.data.model.DayOption
import com.example.bt4_oop.data.model.Priority
import com.example.bt4_oop.data.model.TodoTask
import com.example.bt4_oop.ui.components.AppSwitch
import com.example.bt4_oop.ui.theme.AppColors
import com.example.bt4_oop.ui.theme.rememberAppColors
import com.example.bt4_oop.ui.viewmodel.TodoViewModel

@Composable
fun NewTaskScreen(
    viewModel: TodoViewModel,
    onCancel: () -> Unit,
    onSave: (TodoTask) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors(viewModel)
    var title by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.STUDY) }
    var day by rememberSaveable { mutableStateOf(DayOption.TODAY) }
    var hour by rememberSaveable { mutableIntStateOf(19) }
    var minute by rememberSaveable { mutableIntStateOf(0) }
    var reminder by rememberSaveable { mutableStateOf(true) }
    var priority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }

    val context = LocalContext.current
    val canSave = title.isNotBlank()

    fun save() {
        if (!canSave) return
        onSave(
            TodoTask(
                id = 0, title = title.trim(), note = note.trim(), category = category, day = day,
                hour = hour, minute = minute, priority = priority, reminder = reminder
            )
        )
    }

    Column(modifier = modifier.fillMaxSize().background(colors.screenBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hủy", color = colors.primary, fontSize = 16.sp, modifier = Modifier.clickable(onClick = onCancel))
            Text("Việc mới", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = colors.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text(
                "Lưu", fontSize = 16.sp,
                color = if (canSave) colors.primary else colors.textMuted,
                modifier = Modifier.clickable(enabled = canSave) { save() }
            )
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().background(colors.cardBg, RoundedCornerShape(16.dp))) {
                val transparentColors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
                TextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Tên công việc", color = colors.textMuted) },
                    placeholder = { Text("Ví dụ: Ôn chương 4 – Giải thuật", color = colors.textMuted) },
                    colors = transparentColors, modifier = Modifier.fillMaxWidth()
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                TextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("Ghi chú", color = colors.textMuted) },
                    placeholder = { Text("Thêm ghi chú (không bắt buộc)", color = colors.textMuted) },
                    colors = transparentColors, modifier = Modifier.fillMaxWidth()
                )
            }

            FieldLabel("Nhóm", colors)
            ChoiceRow(Category.entries, category, colors, { it.label }) { category = it }

            FieldLabel("Ngày", colors)
            ChoiceRow(DayOption.entries, day, colors, { it.label }) { day = it }

            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth().background(colors.cardBg, RoundedCornerShape(16.dp))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Giờ", fontSize = 16.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    Text(
                        formatTime12(hour, minute),
                        fontSize = 15.sp,
                        color = colors.textPrimary,
                        modifier = Modifier
                            .background(colors.divider, RoundedCornerShape(10.dp))
                            .clickable {
                                TimePickerDialog(context, { _, h, m -> hour = h; minute = m }, hour, minute, false).show()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nhắc tôi", fontSize = 16.sp, color = colors.textPrimary)
                        Text("Trước 15 phút", fontSize = 12.sp, color = colors.textMuted)
                    }
                    AppSwitch(reminder) { reminder = it }
                }
            }

            FieldLabel("Mức ưu tiên", colors)
            Row(
                modifier = Modifier.fillMaxWidth().background(colors.divider, RoundedCornerShape(12.dp)).padding(3.dp)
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
                            .background(if (sel) colors.cardBg else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { priority = p }
                            .padding(vertical = 10.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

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
            Text("Lưu công việc", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

fun formatTime12(hour: Int, minute: Int): String {
    val suffix = if (hour < 12) "SA" else "CH"
    val h = if (hour % 12 == 0) 12 else hour % 12
    return "%02d:%02d %s".format(h, minute, suffix)
}

@Composable
fun FieldLabel(text: String, colors: AppColors) {
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textMuted,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
fun <T> ChoiceRow(options: List<T>, selected: T, colors: AppColors, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { opt ->
            val sel = opt == selected
            Text(
                label(opt),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = if (sel) colors.primary else colors.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .background(if (sel) (if (colors.isDark) Color(0xFF1E284A) else Color(0xFFE3EAFD)) else colors.cardBg, RoundedCornerShape(12.dp))
                    .border(1.dp, if (sel) colors.primary else colors.divider, RoundedCornerShape(12.dp))
                    .clickable { onSelect(opt) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}
