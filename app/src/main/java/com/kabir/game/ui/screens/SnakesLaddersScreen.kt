package com.kabir.game.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.components.Dice
import com.kabir.game.ui.components.SnakesLaddersBoard
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.LeafGreen
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.viewmodel.GameSessionViewModel
import com.kabir.game.viewmodel.SnakesLaddersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnakesLaddersScreen(
    session: GameSessionViewModel,
    onWin: () -> Unit,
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
    val vm: SnakesLaddersViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SnakesLaddersViewModel(player1, player2) as T
        }
    )
    val state by vm.state.collectAsState()

    LaunchedEffect(state.winner) {
        val w = state.winner
        if (w != null) {
            session.setResult(w, false)
            onWin()
        }
    }

    Scaffold(
        containerColor = YellowPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Snakes & Ladders") },
                navigationIcon = {
                    TextButton(onClick = onQuit) { Text("Quit") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TurnIndicator(
                currentPlayerIndex = state.currentPlayerIndex,
                p1Name = player1.name,
                p2Name = player2.name,
                p1Photo = player1.photo,
                p2Photo = player2.photo,
            )

            SnakesLaddersBoard(
                player1Position = state.player1Position,
                player2Position = state.player2Position,
                player1Photo = player1.photo,
                player2Photo = player2.photo,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Dice(value = state.lastDiceRoll, isRolling = state.isRolling)
                Button(
                    onClick = { vm.rollDice() },
                    enabled = !state.isRolling && !state.isMoving && state.winner == null,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LeafGreen),
                ) {
                    Text("Roll Dice", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun TurnIndicator(
    currentPlayerIndex: Int,
    p1Name: String,
    p2Name: String,
    p1Photo: Bitmap,
    p2Photo: Bitmap,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularPhoto(
            bitmap = if (currentPlayerIndex == 0) p1Photo else p2Photo,
            size = 48.dp,
            borderColor = if (currentPlayerIndex == 0) CoralRed else SkyBlue,
        )
        Text(
            "${if (currentPlayerIndex == 0) p1Name else p2Name}'s turn",
            style = MaterialTheme.typography.titleLarge
        )
    }
}
