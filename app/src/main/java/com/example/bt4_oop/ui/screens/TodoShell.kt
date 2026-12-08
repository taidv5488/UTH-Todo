package com.example.bt4_oop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.data.model.AppNotification
import com.example.bt4_oop.data.model.Category
import com.example.bt4_oop.data.model.DayOption
import com.example.bt4_oop.data.model.NotiType
import com.example.bt4_oop.data.model.ThemeMode
import com.example.bt4_oop.data.model.TodoTask
import com.example.bt4_oop.ui.components.AppSwitch
import com.example.bt4_oop.ui.components.Avatar
import com.example.bt4_oop.ui.components.ProgressRing
import com.example.bt4_oop.ui.components.TaskRow
import com.example.bt4_oop.ui.theme.AppColors
import com.example.bt4_oop.ui.theme.DangerRedColor
import com.example.bt4_oop.ui.theme.rememberAppColors
import com.example.bt4_oop.ui.viewmodel.TodoViewModel
import java.util.Calendar

@Composable
fun TodoShell(
    viewModel: TodoViewModel,
    onAddClick: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTask: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var listCategoryFilter by rememberSaveable { mutableIntStateOf(-1) }
    val colors = rememberAppColors(viewModel)

    Column(modifier = modifier.fillMaxSize().background(colors.screenBg)) {
        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                0 -> HomeTab(
                    viewModel = viewModel,
                    colors = colors,
                    onOpenProfile = onOpenProfile,
                    onSeeAll = {
                        listCategoryFilter = -1
                        tab = 1
                    },
                    onSelectCategory = { category ->
                        listCategoryFilter = category.ordinal
                        tab = 1
                    },
                    onOpenNotifications = { tab = 2 },
                    onOpenTask = { onOpenTask(it, "home") }
                )
                1 -> ListTab(
                    viewModel = viewModel,
                    colors = colors,
                    selectedFilter = listCategoryFilter,
                    onFilterChange = { listCategoryFilter = it },
                    onOpenTask = { onOpenTask(it, "list") }
                )
                2 -> NotificationsTab(viewModel = viewModel, colors = colors)
                else -> SettingsTab(viewModel = viewModel, colors = colors, onOpenProfile = onOpenProfile)
            }
        }
        BottomBar(selected = tab, colors = colors, onSelect = { tab = it }, onAdd = onAddClick)
    }
}

@Composable
fun BottomBar(selected: Int, colors: AppColors, onSelect: (Int) -> Unit, onAdd: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(color = colors.cardBg, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem(Icons.Default.Home, "Trang chủ", selected == 0, colors, Modifier.weight(1f)) { onSelect(0) }
                NavItem(Icons.AutoMirrored.Filled.List, "Danh sách", selected == 1, colors, Modifier.weight(1f)) { onSelect(1) }
                Spacer(modifier = Modifier.weight(1f))
                NavItem(Icons.Default.Notifications, "Thông báo", selected == 2, colors, Modifier.weight(1f)) { onSelect(2) }
                NavItem(Icons.Default.Settings, "Cài đặt", selected == 3, colors, Modifier.weight(1f)) { onSelect(3) }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            shape = CircleShape,
            containerColor = colors.primary,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (-22).dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Thêm việc")
        }
    }
}

@Composable
fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    colors: AppColors,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val color = if (selected) colors.primary else colors.textMuted
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = color, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

fun todayLabel(): String {
    val c = Calendar.getInstance()
    val days = arrayOf("Chủ nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy")
    return "${days[c.get(Calendar.DAY_OF_WEEK) - 1]}, ${c.get(Calendar.DAY_OF_MONTH)} tháng ${c.get(Calendar.MONTH) + 1}"
}

@Composable
fun HomeTab(
    viewModel: TodoViewModel,
    colors: AppColors,
    onOpenProfile: () -> Unit,
    onSeeAll: () -> Unit,
    onSelectCategory: (Category) -> Unit = {},
    onOpenNotifications: () -> Unit,
    onOpenTask: (Int) -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val avatarUriString by viewModel.avatarUriString.collectAsState()

    val today = tasks.filter { it.day == DayOption.TODAY }
    val doneCount = today.count { it.done }
    val progress = if (today.isEmpty()) 0f else doneCount.toFloat() / today.size
    val hasUnread = viewModel.notifications.any { it.unread }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(48, avatarUri = avatarUriString, name = userName, onClick = onOpenProfile)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(todayLabel(), fontSize = 13.sp, color = colors.textMuted)
                    Text("Chào $userName!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.cardBg).clickable(onClick = onOpenNotifications),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Notifications, "Thông báo", tint = colors.textPrimary)
                    if (hasUnread) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(10.dp).size(8.dp).clip(CircleShape).background(DangerRedColor)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().background(colors.primary, RoundedCornerShape(20.dp)).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tiến độ hôm nay", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Text("$doneCount/${today.size} việc", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = when {
                            today.isNotEmpty() && doneCount == today.size -> "Tuyệt vời, xong hết rồi!"
                            progress >= 0.5f -> "Đã hơn nửa chặng, cố lên!"
                            else -> "Bắt đầu thôi nào!"
                        },
                        color = Color.White, fontSize = 13.sp
                    )
                }
                ProgressRing(progress)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryCard(
                    Category.STUDY,
                    tasks.count { it.category == Category.STUDY && !it.done },
                    colors,
                    Modifier.weight(1f),
                    onClick = { onSelectCategory(Category.STUDY) }
                )
                CategoryCard(
                    Category.LIFE,
                    tasks.count { it.category == Category.LIFE && !it.done },
                    colors,
                    Modifier.weight(1f),
                    onClick = { onSelectCategory(Category.LIFE) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Việc hôm nay", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text("Xem tất cả", fontSize = 14.sp, color = colors.primary, fontWeight = FontWeight.Medium, modifier = Modifier.clickable(onClick = onSeeAll))
            }
        }

        items(today, key = { it.id }) { task ->
            TaskRow(task, showDay = false, colors = colors, onToggle = { viewModel.toggleTask(task.id) }, onClick = { onOpenTask(task.id) })
        }
    }
}

@Composable
fun CategoryCard(
    category: Category,
    remaining: Int,
    colors: AppColors,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardBg)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(category.bg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (category == Category.STUDY) Icons.AutoMirrored.Filled.List else Icons.Default.Home,
                null, tint = category.fg, modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(category.label, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
        Text("$remaining việc còn lại", fontSize = 13.sp, color = colors.textMuted)
    }
}

@Composable
fun ListTab(
    viewModel: TodoViewModel,
    colors: AppColors,
    selectedFilter: Int = -1,
    onFilterChange: (Int) -> Unit = {},
    onOpenTask: (Int) -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    val filtered = tasks.filter { t ->
        t.title.contains(query, ignoreCase = true) &&
                (selectedFilter == -1 || t.category.ordinal == selectedFilter)
    }
    val pending = filtered.filter { !it.done }
    val done = filtered.filter { it.done }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Danh sách", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text("${tasks.count { !it.done }} việc chưa xong", fontSize = 13.sp, color = colors.textMuted)
            }
        }
        item {
            val fieldBg = if (colors.isDark) Color(0xFF2C2C2E) else Color(0xFFE9E9EE)
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Tìm công việc", color = colors.textMuted) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = colors.textMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = fieldBg,
                    unfocusedContainerColor = fieldBg,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPill("Tất cả", selectedFilter == -1, colors) { onFilterChange(-1) }
                FilterPill("Học tập", selectedFilter == 0, colors) { onFilterChange(0) }
                FilterPill("Cuộc sống", selectedFilter == 1, colors) { onFilterChange(1) }
            }
        }

        if (pending.isNotEmpty()) {
            item { SectionLabel("CẦN LÀM", colors) }
            items(pending, key = { it.id }) { TaskRow(it, showDay = true, colors = colors, onToggle = { viewModel.toggleTask(it.id) }, onClick = { onOpenTask(it.id) }) }
        }
        if (done.isNotEmpty()) {
            item { SectionLabel("ĐÃ XONG", colors) }
            items(done, key = { it.id }) { TaskRow(it, showDay = true, colors = colors, onToggle = { viewModel.toggleTask(it.id) }, onClick = { onOpenTask(it.id) }) }
        }
        if (pending.isEmpty() && done.isEmpty()) {
            item {
                Text(
                    "Không tìm thấy công việc nào.",
                    color = colors.textMuted, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp)
                )
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, colors: AppColors) {
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textMuted, modifier = Modifier.padding(top = 6.dp))
}

@Composable
fun FilterPill(label: String, selected: Boolean, colors: AppColors, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.textPrimary else colors.cardBg,
        border = if (selected) null else BorderStroke(1.dp, colors.divider)
    ) {
        Text(
            label,
            fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = if (selected) (if (colors.isDark) Color.Black else Color.White) else colors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun NotificationsTab(viewModel: TodoViewModel, colors: AppColors) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
            Text("Thông báo", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary, modifier = Modifier.weight(1f))
            Text("Đánh dấu đã đọc", color = colors.primary, fontSize = 14.sp, modifier = Modifier.clickable { viewModel.markAllRead() })
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.cardBg)
        ) {
            viewModel.notifications.forEachIndexed { index, n ->
                NotificationRow(n, colors)
                if (index < viewModel.notifications.lastIndex) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                }
            }
        }
    }
}

@Composable
fun NotificationRow(n: AppNotification, colors: AppColors) {
    val (icon: ImageVector, bg: Color, fg: Color) = when (n.type) {
        NotiType.DUE_SOON, NotiType.REMINDER -> Triple(Icons.Default.Notifications, Color(0xFFE3EAFD), colors.primary)
        NotiType.OVERDUE -> Triple(Icons.Default.Warning, Color(0xFFFFE0E0), DangerRedColor)
        NotiType.SUCCESS -> Triple(Icons.Default.Check, Color(0xFFDDF5E8), Color(0xFF1E8E5A))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (n.unread) (if (colors.isDark) Color(0xFF252A38) else Color(0xFFF3F6FF)) else colors.cardBg)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(bg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp)) }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row {
                Text(n.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text(n.time, fontSize = 12.sp, color = colors.textMuted)
            }
            Text(n.message, fontSize = 13.sp, color = colors.textMuted)
        }
        if (n.unread) {
            Box(
                Modifier.padding(start = 10.dp, top = 6.dp).size(8.dp).clip(CircleShape).background(colors.primary)
            )
        }
    }
}

@Composable
fun SettingsTab(viewModel: TodoViewModel, colors: AppColors, onOpenProfile: () -> Unit) {
    val userName by viewModel.userName.collectAsState()
    val avatarUriString by viewModel.avatarUriString.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Cài đặt", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary, modifier = Modifier.weight(1f))
            Avatar(40, avatarUri = avatarUriString, name = userName, onClick = onOpenProfile)
        }

        SettingsHeader("GIAO DIỆN", colors)
        Column(modifier = Modifier.fillMaxWidth().background(colors.cardBg, RoundedCornerShape(16.dp)).padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeOption("Sáng", viewModel.themeMode == ThemeMode.LIGHT, colors, Modifier.weight(1f), { viewModel.themeMode = ThemeMode.LIGHT }) {
                    MiniScreen(Color(0xFFF4F4F7), Color(0xFFD5D5DA), Color.White)
                }
                ThemeOption("Tối", viewModel.themeMode == ThemeMode.DARK, colors, Modifier.weight(1f), { viewModel.themeMode = ThemeMode.DARK }) {
                    MiniScreen(Color(0xFF121212), Color(0xFF555558), Color(0xFF2C2C2E))
                }
                ThemeOption("Tự động", viewModel.themeMode == ThemeMode.AUTO, colors, Modifier.weight(1f), { viewModel.themeMode = ThemeMode.AUTO }) {
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxSize()) { MiniScreen(Color(0xFFF4F4F7), Color(0xFFD5D5DA), Color.White) }
                        Box(Modifier.weight(1f).fillMaxSize()) { MiniScreen(Color(0xFF121212), Color(0xFF555558), Color(0xFF2C2C2E)) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Màu chủ đạo", fontSize = 16.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                val accents = listOf(Color(0xFF2F5BEA), Color(0xFF0B8A5F), Color(0xFFC8440F), Color(0xFF7C3AED))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    accents.forEachIndexed { i, c ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .then(if (viewModel.accentIndex == i) Modifier.border(2.dp, c, CircleShape).padding(3.dp) else Modifier)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { viewModel.accentIndex = i }
                        )
                    }
                }
            }
        }

        SettingsHeader("THÔNG BÁO", colors)
        Column(modifier = Modifier.fillMaxWidth().background(colors.cardBg, RoundedCornerShape(16.dp))) {
            ToggleRow("Nhắc việc", "Báo trước hạn chót 15 phút", viewModel.remindEnabled, colors) { viewModel.remindEnabled = it }
            RowDivider(colors)
            ToggleRow("Âm thanh", "Phát âm khi có thông báo", viewModel.soundEnabled, colors) { viewModel.soundEnabled = it }
            RowDivider(colors)
            ToggleRow("Tổng kết cuối ngày", "Gửi lúc 21:00 mỗi tối", viewModel.dailySummary, colors) { viewModel.dailySummary = it }
        }

        SettingsHeader("CHUNG", colors)
        Column(modifier = Modifier.fillMaxWidth().background(colors.cardBg, RoundedCornerShape(16.dp))) {
            ValueRow("Ngôn ngữ", "Tiếng Việt", colors)
            RowDivider(colors)
            ValueRow("Giới thiệu UTH Todo", "Phiên bản 1.0", colors)
        }
    }
}

@Composable
fun SettingsHeader(text: String, colors: AppColors) {
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textMuted, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
}

@Composable
fun RowDivider(colors: AppColors) {
    Box(Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(colors.divider))
}

@Composable
fun ToggleRow(title: String, subtitle: String, checked: Boolean, colors: AppColors, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, color = colors.textPrimary)
            Text(subtitle, fontSize = 12.sp, color = colors.textMuted)
        }
        AppSwitch(checked, onChange)
    }
}

@Composable
fun ValueRow(title: String, value: String, colors: AppColors) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 16.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, color = colors.textMuted)
    }
}

@Composable
fun ThemeOption(
    label: String,
    selected: Boolean,
    colors: AppColors,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    Column(modifier = modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.divider, RoundedCornerShape(12.dp))
        ) { preview() }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, fontSize = 13.sp, color = if (selected) colors.primary else colors.textMuted, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun MiniScreen(bg: Color, bar: Color, card: Color) {
    Column(Modifier.fillMaxSize().background(bg).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.width(24.dp).height(5.dp).background(bar, RoundedCornerShape(3.dp)))
        Box(Modifier.fillMaxWidth().height(12.dp).background(card, RoundedCornerShape(4.dp)))
        Box(Modifier.fillMaxWidth().height(12.dp).background(card, RoundedCornerShape(4.dp)))
    }
}
