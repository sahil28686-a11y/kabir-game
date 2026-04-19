package com.kabir.game

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.kabir.game.nav.Routes
import com.kabir.game.ui.screens.MainMenuScreen
import com.kabir.game.ui.screens.PlayerSetupScreen
import com.kabir.game.ui.screens.SnakesLaddersScreen
import com.kabir.game.ui.screens.TicTacToeScreen
import com.kabir.game.ui.screens.WinnerScreen
import com.kabir.game.viewmodel.GameSessionViewModel

@Composable
fun KabirGameApp() {
    val navController = rememberNavController()
    val session: GameSessionViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.MAIN_MENU) {
        composable(Routes.MAIN_MENU) {
            MainMenuScreen(
                onSnakesLaddersSelected = {
                    session.clear()
                    navController.navigate(Routes.playerSetup(Routes.GAME_SL))
                },
                onTicTacToeSelected = {
                    session.clear()
                    navController.navigate(Routes.playerSetup(Routes.GAME_TTT))
                }
            )
        }
        composable(
            Routes.PLAYER_SETUP,
            arguments = listOf(navArgument("game") { type = NavType.StringType })
        ) { backStack ->
            val game = backStack.arguments?.getString("game") ?: Routes.GAME_SL
            PlayerSetupScreen(
                session = session,
                onStart = {
                    val dest = if (game == Routes.GAME_SL) Routes.SNAKES_LADDERS else Routes.TIC_TAC_TOE
                    navController.navigate(dest) {
                        popUpTo(Routes.MAIN_MENU)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SNAKES_LADDERS) {
            SnakesLaddersScreen(
                session = session,
                onWin = { navController.navigate(Routes.winner(Routes.GAME_SL)) { popUpTo(Routes.MAIN_MENU) } },
                onQuit = { navController.popBackStack(Routes.MAIN_MENU, inclusive = false) }
            )
        }
        composable(Routes.TIC_TAC_TOE) {
            TicTacToeScreen(
                session = session,
                onEnd = { navController.navigate(Routes.winner(Routes.GAME_TTT)) { popUpTo(Routes.MAIN_MENU) } },
                onQuit = { navController.popBackStack(Routes.MAIN_MENU, inclusive = false) }
            )
        }
        composable(
            Routes.WINNER,
            arguments = listOf(navArgument("game") { type = NavType.StringType })
        ) { backStack ->
            val game = backStack.arguments?.getString("game") ?: Routes.GAME_SL
            WinnerScreen(
                session = session,
                game = game,
                onPlayAgain = {
                    val dest = if (game == Routes.GAME_SL) Routes.SNAKES_LADDERS else Routes.TIC_TAC_TOE
                    navController.navigate(dest) { popUpTo(Routes.MAIN_MENU) }
                },
                onMainMenu = {
                    session.clear()
                    navController.popBackStack(Routes.MAIN_MENU, inclusive = false)
                }
            )
        }
    }
}
