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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bt4_oop.data.model.OnboardingPage
import com.example.bt4_oop.ui.components.AppHeader
import com.example.bt4_oop.ui.components.NextButton

@Composable
fun OnboardingScreen(
    page: OnboardingPage,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        AppHeader()

        Spacer(modifier = Modifier.height(50.dp))
        Image(
            painter = painterResource(id = page.imageRes),
            contentDescription = page.title,
            modifier = Modifier.size(300.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(80.dp))
        Text(
            text = page.title,
            fontSize = 40.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(25.dp))
        Text(
            text = page.description,
            fontSize = 16.sp,
            color = Color.Gray
        )

        if (onNext != null) {
            Spacer(modifier = Modifier.weight(1f))
            NextButton(onClick = onNext)
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
