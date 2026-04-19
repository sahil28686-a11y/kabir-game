package com.kabir.game.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.viewmodel.GameSessionViewModel
import com.kabir.game.viewmodel.TicTacToeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(
    session: GameSessionViewModel,
    onEnd: () -> Unit,
    onQuit: () -> Unit,
) {
    val p1 by session.player1.collectAsState()
    val p2 by session.player2.collectAsState()
    if (p1 == null || p2 == null) {
        LaunchedEffect(Unit) { onQuit() }
        return
    }
    val player1 = p1!!
    val player2 = p2!!
    val vm: TicTacToeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TicTacToeViewModel(player1, player2) as T
        }
    )
    val state by vm.state.collectAsState()

    LaunchedEffect(state.winner, state.isDraw) {
        if (state.winner != null || state.isDraw) {
            session.setResult(state.winner, state.isDraw)
            onEnd()
        }
    }

    Scaffold(
        containerColor = YellowPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Tic-Tac-Toe") },
                navigationIcon = { TextButton(onClick = onQuit) { Text("Quit") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularPhoto(
                    bitmap = if (state.currentPlayerIndex == 0) player1.photo else player2.photo,
                    size = 48.dp,
                    borderColor = if (state.currentPlayerIndex == 0) CoralRed else SkyBlue,
                )
                Text(
                    "${if (state.currentPlayerIndex == 0) player1.name else player2.name}'s turn",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 3) {
                            val idx = row * 3 + col
                            TicTacToeCell(
                                cellValue = state.board[idx],
                                p1Photo = player1.photo,
                                p2Photo = player2.photo,
                                isWinning = state.winningLine?.contains(idx) == true,
                                onTap = { vm.tapCell(idx) },
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicTacToeCell(
    cellValue: Int?,
    p1Photo: Bitmap,
    p2Photo: Bitmap,
    isWinning: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (cellValue != null) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cellScale"
    )
    Box(
        modifier = modifier
            .background(
                color = if (isWinning) Color(0xFF95E06C) else Color.White,
                shape = RoundedCornerShape(16.dp)
            )
            .border(3.dp, Color(0xFFE0A000), RoundedCornerShape(16.dp))
            .clickable(enabled = cellValue == null, onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        if (cellValue != null) {
            Box(Modifier.scale(scale)) {
                CircularPhoto(
                    bitmap = if (cellValue == 0) p1Photo else p2Photo,
                    size = 80.dp,
                    borderColor = if (cellValue == 0) CoralRed else SkyBlue,
                )
            }
        }
    }
}
