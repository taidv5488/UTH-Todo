package com.example.bt4_oop.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.ui.components.Avatar
import com.example.bt4_oop.ui.theme.AppColors
import com.example.bt4_oop.ui.theme.DangerRedColor
import com.example.bt4_oop.ui.theme.rememberAppColors
import com.example.bt4_oop.ui.viewmodel.TodoViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(
    viewModel: TodoViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors(viewModel)
    val context = LocalContext.current

    val tasks by viewModel.tasks.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val avatarUriString by viewModel.avatarUriString.collectAsState()

    var showEditNameDialog by rememberSaveable { mutableStateOf(false) }
    var tempName by rememberSaveable { mutableStateOf(userName) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}

            viewModel.updateUserProfile(name = userName, avatarUri = uri.toString())
            Toast.makeText(context, "Đã cập nhật ảnh đại diện", Toast.LENGTH_SHORT).show()
        }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Đổi tên hiển thị", color = colors.textPrimary) },
            text = {
                Column {
                    TextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Tên mới", color = colors.textMuted) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (tempName.isNotBlank()) {
                            viewModel.updateUserProfile(name = tempName.trim(), avatarUri = avatarUriString)
                            Toast.makeText(context, "Đã cập nhật tên thành công", Toast.LENGTH_SHORT).show()
                        }
                        showEditNameDialog = false
                    }
                ) {
                    Text("Lưu", color = colors.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Hủy", color = colors.textMuted)
                }
            },
            containerColor = colors.cardBg
        )
    }

    val total = tasks.size
    val doneCount = tasks.count { it.done }
    val pending = total - doneCount
    val percent = if (total == 0) 0 else doneCount * 100 / total

    val weekValues = listOf(40, 26, 0, 0, 0, 0, 0)
    val labels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    val todayIndex = 1

    Column(modifier = modifier.fillMaxSize().background(colors.screenBg).padding(16.dp)) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart).clickable(onClick = onBack),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text(" Trang chủ", color = colors.primary, fontSize = 15.sp)
            }
            Text("Hồ sơ", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = colors.textPrimary)
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        val displayEmail = currentUser?.email ?: (if (currentUser != null) "ID: ${currentUser.uid.take(12)}..." else "taidv5488@ut.edu.vn")

        Spacer(modifier = Modifier.height(12.dp))
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Avatar(
                    size = 90,
                    avatarUri = avatarUriString,
                    name = userName,
                    onClick = { launcher.launch("image/*") }
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "Đổi ảnh",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    tempName = userName
                    showEditNameDialog = true
                }
            ) {
                Text(userName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Sửa tên",
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(displayEmail, fontSize = 13.sp, color = colors.textMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (currentUser != null) "✓ Đã kết nối Firebase (${if (currentUser.isAnonymous) "Khách" else "Tài khoản"})" else "✓ Chưa đăng nhập",
                fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E8E5A),
                modifier = Modifier.background(Color(0xFFDDF5E8), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("$doneCount", "Việc đã xong", colors, Modifier.weight(1f))
            StatCard("$pending", "Đang chờ", colors, Modifier.weight(1f))
            StatCard("$percent%", "Hoàn thành", colors, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))
        Column(modifier = Modifier.fillMaxWidth().background(colors.cardBg, RoundedCornerShape(16.dp)).padding(16.dp)) {
            Row {
                Text("Tuần này", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text("Việc xong mỗi ngày", fontSize = 13.sp, color = colors.textMuted)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                labels.forEachIndexed { i, label ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val h = if (weekValues[i] == 0) 6 else weekValues[i]
                        val color = when {
                            weekValues[i] == 0 -> colors.divider
                            i == todayIndex -> colors.primary
                            else -> Color(0xFFB0BFF7)
                        }
                        Box(Modifier.width(24.dp).height(h.dp).background(color, RoundedCornerShape(5.dp)))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            label, fontSize = 11.sp,
                            fontWeight = if (i == todayIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (i == todayIndex) colors.textPrimary else colors.textMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.cardBg, RoundedCornerShape(16.dp))
                .clickable(onClick = onLogout)
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = DangerRedColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Đăng xuất", color = DangerRedColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun StatCard(value: String, label: String, colors: AppColors, modifier: Modifier = Modifier) {
    Column(modifier = modifier.background(colors.cardBg, RoundedCornerShape(14.dp)).padding(12.dp)) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        Text(label, fontSize = 12.sp, color = colors.textMuted)
    }
}
