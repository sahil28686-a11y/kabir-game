package com.kabir.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.LeafGreen
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.viewmodel.GameSessionViewModel

@Composable
fun WinnerScreen(
    session: GameSessionViewModel,
    game: String,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val winner by session.lastWinner.collectAsState()
    val isDraw by session.lastDraw.collectAsState()
    val p1 by session.player1.collectAsState()
    val p2 by session.player2.collectAsState()

    if (p1 == null || p2 == null) {
        LaunchedEffect(Unit) { onMainMenu() }
        return
    }

    Scaffold(containerColor = YellowPrimary) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when {
                isDraw -> {
                    Text("\ud83e\udd1d", fontSize = 72.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "It's a Draw!",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                winner != null -> {
                    Text("\ud83c\udfc6", fontSize = 72.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Winner!",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(24.dp))
                    CircularPhoto(bitmap = winner!!.photo, size = 160.dp, borderColor = LeafGreen)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        winner!!.name,
                        style = MaterialTheme.typography.headlineLarge,
                    )
                }
                else -> {
                    Text(
                        "Game Over",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LeafGreen),
            ) {
                Text("Play Again", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onMainMenu,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(24.dp),
            ) {
                Text("Main Menu", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
