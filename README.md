# Kabir Game

A playful Android game app with **Snakes & Ladders** and **Tic-Tac-Toe**. Both players upload a photo of their face + enter a name before each match; their faces become the game pieces on the board / grid. Pass-and-play on a single device.

## Features

- **Snakes & Ladders** — classic 10×10 board, dice, photo tokens, animated movement
- **Tic-Tac-Toe** — 3×3 grid, photos fill cells, winning-line highlight
- **Photo capture** — camera or gallery picker, auto crop + rotate
- **Pass-and-play** — 2 players, 1 device
- **No internet, no accounts, no ads**

## How to Get the APK

### Option A — GitHub Actions (recommended, no local setup)

1. Push this repo to GitHub
2. The `Build APK` workflow runs automatically on every push to `main`
3. Open the Actions tab → click the completed run → download `app-debug-apk` from Artifacts
4. Extract the zip → you have `app-debug.apk`
5. Transfer to your Android tablet/phone
6. Enable **Settings → Security → Install unknown apps** for your file manager
7. Open the APK file → tap Install

### Option B — Local build (requires JDK 17 + Android SDK)

If you have JDK 17 and the Android SDK (platform 34 + build-tools 34.0.0) installed:
```
./gradlew assembleDebug
```
APK appears at `app/build/outputs/apk/debug/app-debug.apk`.

On Windows:
```
.\gradlew.bat assembleDebug
```

## How to Play

1. Open the app → pick **Snakes & Ladders** or **Tic-Tac-Toe**
2. Both players enter a name + upload/take a face photo
3. Play! Photos appear as tokens (S&L) or marks (TTT)
4. Winner screen → **Play Again** (same setup) or **Main Menu** (fresh setup)

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Compose Navigation
- MVVM with StateFlow
- Android minSdk 26, targetSdk 34
- JUnit4 for unit tests (pure Kotlin game logic)

## Project Structure

```
app/src/main/java/com/kabir/game/
├── MainActivity.kt              # Compose entry point
├── KabirGameApp.kt              # NavHost + routes
├── model/Player.kt              # Player data (name + Bitmap photo)
├── game/
│   ├── SnakesLaddersLogic.kt    # pure game rules (unit-tested)
│   └── TicTacToeLogic.kt        # win/draw detection (unit-tested)
├── viewmodel/
│   ├── GameSessionViewModel.kt  # shared player + result state
│   ├── SnakesLaddersViewModel.kt
│   └── TicTacToeViewModel.kt
├── ui/
│   ├── theme/                   # Color, Type, Theme
│   ├── components/              # CircularPhoto, Dice, SnakesLaddersBoard
│   └── screens/                 # MainMenu, PlayerSetup, SnakesLadders, TicTacToe, Winner
├── nav/Routes.kt
└── util/PhotoUtil.kt            # Bitmap loading + EXIF rotation
```

## Running Tests

```
./gradlew testDebugUnitTest
```
17 unit tests covering Snakes & Ladders movement (ladders, snakes, overshoot, exact-win) and Tic-Tac-Toe win/draw detection.
