package com.kabir.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    onSnakesLaddersSelected: () -> Unit,
    onTicTacToeSelected: () -> Unit,
) {
    Scaffold(containerColor = YellowPrimary) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "Kabir Game",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Pick a game",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF1A1A1A),
            )
            Spacer(Modifier.height(48.dp))

            GameCard(
                title = "Snakes & Ladders",
                emoji = "\ud83d\udc0d",
                color = CoralRed,
                onClick = onSnakesLaddersSelected,
            )
            Spacer(Modifier.height(24.dp))
            GameCard(
                title = "Tic-Tac-Toe",
                emoji = "\u274c\u2b55",
                color = SkyBlue,
                onClick = onTicTacToeSelected,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameCard(title: String, emoji: String, color: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = Modifier.fillMaxWidth().height(120.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(emoji, style = MaterialTheme.typography.displayLarge)
            Text(
                title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
        }
    }
}
