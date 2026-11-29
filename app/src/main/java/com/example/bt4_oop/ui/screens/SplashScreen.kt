package com.example.bt4_oop.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashScreen(onNavigateToMain: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(key1 = true) {
        delay(1000.milliseconds)
        onNavigateToMain()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF2196F3))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Image(
            painter = painterResource(id = R.drawable.a),
            contentDescription = "avatar",
            modifier = Modifier.size(130.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Việc học, việc nhà - gọn gàng mỗi ngày",
            color = Color.White,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Phiên bản 2.1.0",
            color = Color.White,
            fontSize = 15.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )
    }
}
