package com.kabir.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun Dice(
    value: Int?,
    isRolling: Boolean,
    modifier: Modifier = Modifier,
) {
    var display by remember(value, isRolling) { mutableStateOf(value ?: 1) }

    LaunchedEffect(isRolling) {
        if (isRolling) {
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 500) {
                display = Random.nextInt(1, 7)
                delay(60)
            }
        } else if (value != null) {
            display = value
        }
    }

    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = display.toString(),
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
        )
    }
}
