package com.example.bt4_oop.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.R
import com.example.bt4_oop.data.model.Category
import com.example.bt4_oop.data.model.Priority
import com.example.bt4_oop.data.model.TodoTask
import com.example.bt4_oop.ui.theme.AppColors
import com.example.bt4_oop.ui.theme.DangerRedColor
import com.example.bt4_oop.ui.theme.SwitchGreenColor

@Composable
fun AppHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.a),
            contentDescription = "avatar",
            modifier = Modifier.size(50.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "UTH",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Todo",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2F5BEA)
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Bỏ qua",
            fontSize = 16.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun NextButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
        shape = RoundedCornerShape(25.dp)
    ) {
        Text(
            text = "Tiếp theo",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun CategoryChip(category: Category) {
    Text(
        text = category.label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = category.fg,
        modifier = Modifier
            .background(category.bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun CheckCircle(checked: Boolean, primaryColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .then(
                if (checked) Modifier.background(primaryColor)
                else Modifier.border(1.5.dp, Color(0xFFC7C7CC), CircleShape)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun TaskRow(task: TodoTask, showDay: Boolean, colors: AppColors, onToggle: () -> Unit, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.cardBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CheckCircle(task.done, colors.primary, onToggle)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (task.done) Color.Gray else colors.textPrimary,
                textDecoration = if (task.done) TextDecoration.LineThrough else null
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryChip(task.category)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showDay) "${task.day.label}, ${task.timeText}" else task.timeText,
                    fontSize = 12.sp,
                    color = colors.textMuted
                )
            }
        }
        if (showDay && task.priority == Priority.HIGH && !task.done) {
            Text(
                "Gấp", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DangerRedColor,
                modifier = Modifier.background(Color(0xFFFFE0E0), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        if (!showDay) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.textMuted)
        }
    }
}

@Composable
fun Avatar(
    size: Int,
    avatarUri: String? = null,
    name: String = "Văn Tài",
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val bitmap = remember(avatarUri) {
        if (!avatarUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(avatarUri)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        } else null
    }

    val initials = name.trim().split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .takeLast(2)
        .joinToString("")
        .ifEmpty { "VT" }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFFE3EAFD))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                color = Color(0xFF1D4ED8),
                fontWeight = FontWeight.Bold,
                fontSize = (size * 0.32f).sp
            )
        }
    }
}

@Composable
fun ProgressRing(progress: Float) {
    Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 8.dp.toPx()
            val inset = strokeW / 2
            val arcSize = Size(size.width - strokeW, size.height - strokeW)
            val stroke = Stroke(width = strokeW, cap = StrokeCap.Round)
            drawArc(Color.White.copy(alpha = 0.3f), 0f, 360f, false, Offset(inset, inset), arcSize, style = stroke)
            drawArc(Color.White, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = stroke)
        }
        Text("${(progress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun AppSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedTrackColor = SwitchGreenColor,
            checkedThumbColor = Color.White,
            checkedBorderColor = Color.Transparent,
            uncheckedTrackColor = Color(0xFFD1D1D6),
            uncheckedThumbColor = Color.White,
            uncheckedBorderColor = Color.Transparent
        )
    )
}
