package com.kabir.game.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SnakesLaddersBoard(
    player1Position: Int,
    player2Position: Int,
    player1Photo: Bitmap,
    player2Photo: Bitmap,
    modifier: Modifier = Modifier,
) {
    var sizePx by remember { mutableStateOf(IntSize2(0, 0)) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFF8DC))
            .border(3.dp, Color(0xFFE0A000), RoundedCornerShape(16.dp))
            .onSizeChanged { sizePx = IntSize2(it.width, it.height) },
    ) {
        Column(Modifier.fillMaxSize()) {
            for (row in 0 until 10) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    val boardRow = 9 - row
                    val baseSquare = boardRow * 10 + 1
                    val numbers = if (boardRow % 2 == 0) {
                        (baseSquare..baseSquare + 9).toList()
                    } else {
                        (baseSquare..baseSquare + 9).reversed().toList()
                    }
                    for (sq in numbers) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(0.5.dp, Color(0x33000000))
                                .background(cellColor(sq)),
                            contentAlignment = Alignment.TopStart,
                        ) {
                            Text(
                                sq.toString(),
                                fontSize = 9.sp,
                                color = Color.Black.copy(alpha = 0.6f),
                                modifier = Modifier.padding(2.dp),
                            )
                            val marker = jumpMarker(sq)
                            if (marker != null) {
                                Box(Modifier.align(Alignment.Center).padding(2.dp)) {
                                    Text(marker, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (sizePx.w > 0) {
            val cellPx = sizePx.w / 10f
            TokenOverlay(
                position = player1Position,
                photo = player1Photo,
                cellPx = cellPx,
                offsetX = -cellPx * 0.15f,
                density = density,
            )
            TokenOverlay(
                position = player2Position,
                photo = player2Photo,
                cellPx = cellPx,
                offsetX = cellPx * 0.15f,
                density = density,
            )
        }
    }
}

private data class IntSize2(val w: Int, val h: Int)

private fun cellColor(square: Int): Color {
    val ladderBottoms = setOf(1, 4, 9, 21, 28, 36, 51, 71, 80)
    val ladderTops = setOf(38, 14, 31, 42, 84, 44, 67, 91, 100)
    val snakeHeads = setOf(17, 54, 62, 64, 87, 93, 95, 98)
    val snakeTails = setOf(7, 34, 19, 60, 24, 73, 75, 79)
    return when (square) {
        in ladderBottoms -> Color(0xFFB8E986)
        in ladderTops -> Color(0xFF7ED321)
        in snakeHeads -> Color(0xFFFF9999)
        in snakeTails -> Color(0xFFFFCCCC)
        else -> if ((square % 2) == 0) Color(0xFFFFF8DC) else Color(0xFFFFF5B7)
    }
}

private fun jumpMarker(sq: Int): String? {
    val ladderBottoms = mapOf(
        1 to 38, 4 to 14, 9 to 31, 21 to 42, 28 to 84, 36 to 44,
        51 to 67, 71 to 91, 80 to 100,
    )
    val snakeHeads = mapOf(
        17 to 7, 54 to 34, 62 to 19, 64 to 60, 87 to 24, 93 to 73, 95 to 75, 98 to 79,
    )
    return when {
        sq in ladderBottoms -> "L\u2192${ladderBottoms[sq]}"
        sq in snakeHeads -> "S\u2192${snakeHeads[sq]}"
        else -> null
    }
}

@Composable
private fun TokenOverlay(
    position: Int,
    photo: Bitmap,
    cellPx: Float,
    offsetX: Float,
    density: Density,
) {
    if (position < 1) return
    val rowCol = squareToRowCol(position)
    val centerX = (rowCol.col + 0.5f) * cellPx + offsetX
    val centerY = (rowCol.row + 0.5f) * cellPx

    val animX by animateDpAsState(
        targetValue = with(density) { centerX.toDp() - 16.dp },
        animationSpec = tween(durationMillis = 400),
        label = "tokenX"
    )
    val animY by animateDpAsState(
        targetValue = with(density) { centerY.toDp() - 16.dp },
        animationSpec = tween(durationMillis = 400),
        label = "tokenY"
    )

    Box(modifier = Modifier.offset(x = animX, y = animY)) {
        CircularPhoto(bitmap = photo, size = 32.dp)
    }
}

private data class RowCol(val row: Int, val col: Int)

private fun squareToRowCol(square: Int): RowCol {
    val boardRow = (square - 1) / 10
    val col = if (boardRow % 2 == 0) {
        (square - 1) % 10
    } else {
        9 - ((square - 1) % 10)
    }
    val displayRow = 9 - boardRow
    return RowCol(displayRow, col)
}
