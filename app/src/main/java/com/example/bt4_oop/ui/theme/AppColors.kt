package com.example.bt4_oop.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.bt4_oop.data.model.ThemeMode
import com.example.bt4_oop.ui.viewmodel.TodoViewModel
import java.util.Calendar

val PrimaryColor = Color(0xFF2F5BEA)
val ScreenBgColor = Color(0xFFF4F4F7)
val TextMutedColor = Color(0xFF6B6F7B)
val TextDarkColor = Color(0xFF1C1C1E)
val DangerRedColor = Color(0xFFD93025)
val SwitchGreenColor = Color(0xFF34C759)

data class AppColors(
    val primary: Color,
    val screenBg: Color,
    val cardBg: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val divider: Color,
    val isDark: Boolean
)

@Composable
fun rememberAppColors(viewModel: TodoViewModel): AppColors {
    val isDark = when (viewModel.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            hour !in 6..<18 // 18h00 - 6h00 là Chế độ Tối (DARK)
        }
    }

    val accents = listOf(Color(0xFF2F5BEA), Color(0xFF0B8A5F), Color(0xFFC8440F), Color(0xFF7C3AED))
    val primaryColor = accents.getOrElse(viewModel.accentIndex) { Color(0xFF2F5BEA) }

    return if (isDark) {
        AppColors(
            primary = primaryColor,
            screenBg = Color(0xFF121212),       // Đen tuyền cho Nền Tối
            cardBg = Color(0xFF1E1E1E),         // Nền thẻ màu tối
            textPrimary = Color.White,          // Chữ trắng
            textMuted = Color(0xFFA0A5B5),       // Chữ phụ màu mờ sáng
            divider = Color(0xFF2C2C2E),
            isDark = true
        )
    } else {
        AppColors(
            primary = primaryColor,
            screenBg = Color(0xFFF4F4F7),       // Nền sáng trắng/xám nhạt
            cardBg = Color.White,               // Nền thẻ màu trắng
            textPrimary = Color(0xFF1C1C1E),    // Chữ đen
            textMuted = Color(0xFF6B6F7B),       // Chữ phụ màu xám
            divider = Color(0xFFEDEDF0),
            isDark = false
        )
    }
}
