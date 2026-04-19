# Kabir Game — Design Document

**Date:** 2026-04-19
**Status:** Approved
**Author:** Sahil (owner) with Claude

## Overview

Kabir Game is a native Android app containing two personalized 2-player games: **Snakes & Ladders** and **Tic-Tac-Toe**. Both players upload a photo of their face and enter a name before each match. Their photos are used as player tokens on the S&L board and as the X/O marks in Tic-Tac-Toe. Pass-and-play on a single device.

## Goals

- Fun, personal, party-style 2-player game for family/friends
- Dead-simple UX — no accounts, no internet, no clutter
- Playful, colorful, cartoonish visual style
- Shippable as an Android APK via GitHub Actions auto-build

## Non-Goals (v1)

- No online multiplayer
- No single-player vs AI
- No saved profiles / accounts
- No iOS (Android only)
- No sound/music
- No more than 2 players

## Core Decisions

| Decision | Choice |
|---|---|
| Platform | Native Android (Kotlin + Jetpack Compose) |
| Mode | Pass-and-play, 2 players on one device |
| Photo source | Camera or gallery (player chooses each time) |
| Photo shape | Circular crop everywhere |
| Setup timing | Fresh name + photo before every match |
| First player (TTT) | Player 1 always goes first |
| S&L rules | Classic 10×10, exact roll to finish, roll-6 = extra turn |
| Board size (S&L) | 10×10, 100 squares |
| Post-game flow | Play Again (same setup) / Main Menu (fresh setup) |
| Visual style | Playful & colorful, cartoonish |
| Build/ship | GitHub Actions auto-builds debug APK on push |

## App Screens

1. **Main Menu** — two cards: "Snakes & Ladders", "Tic-Tac-Toe"
2. **Player Setup** — shared for both games; Player 1 + Player 2 cards with name field + photo slot (camera/gallery)
3. **Snakes & Ladders** — 10×10 board, dice, circular photo tokens
4. **Tic-Tac-Toe** — 3×3 grid, photos fill cells on tap
5. **Winner** — winner's photo + name celebration, "Play Again" / "Main Menu"

## Architecture

- Single-activity Compose app
- Compose Navigation for screen transitions
- MVVM: one ViewModel per game + a shared `GameSessionViewModel` holding the two `Player` objects for the session
- In-memory only — no database, no persistence between sessions
- Pure Kotlin game logic (testable without Android)

### Data Model

```kotlin
data class Player(val name: String, val photo: Bitmap)
```

### Shared Session State

`GameSessionViewModel` holds `player1: Player?` and `player2: Player?` — populated by PlayerSetupScreen, consumed by both game screens and WinnerScreen. Cleared when user returns to main menu.

## Photo Handling

- **Camera:** `ActivityResultContracts.TakePicture` + `FileProvider` to app cache dir. Runtime `CAMERA` permission.
- **Gallery:** `ActivityResultContracts.PickVisualMedia` (modern photo picker, no runtime permission needed).
- **Processing:** center-crop to square, downscale to 256×256 `Bitmap`
- **Memory:** each photo ≈ 256 KB; total footprint negligible
- **Circular rendering:** Compose `clip(CircleShape)` modifier on Image

## Snakes & Ladders — Game Rules

- Both players start at square 0 (off-board)
- Turn = roll dice → animated token movement → check for snake/ladder → turn passes
- **Roll 6 = extra turn** (repeatable, no 3-sixes-forfeit)
- **Exact roll to win:** must land precisely on square 100; overshoot means stay in place, turn passes
- First to 100 wins

### Snake & Ladder Positions (classic set)

**Ladders (bottom → top):**
1→38, 4→14, 9→31, 21→42, 28→84, 36→44, 51→67, 71→91, 80→100

**Snakes (head → tail):**
17→7, 54→34, 62→19, 64→60, 87→24, 93→73, 95→75, 98→79

### State

```kotlin
data class SnakesLaddersState(
    val player1Position: Int,
    val player2Position: Int,
    val currentPlayerIndex: Int,
    val lastDiceRoll: Int?,
    val isRolling: Boolean,
    val isMoving: Boolean,
    val winner: Player?
)
```

### Animations

- Dice spin: 500 ms, cycles through 1–6 then settles
- Token hop: 150 ms per square (roll of 6 ≈ 900 ms)
- Snake slide: 600 ms down the snake curve
- Ladder climb: 600 ms up

## Tic-Tac-Toe — Game Rules

- Player 1 always starts
- Tap empty cell → player's photo fills it (pop-in, 200 ms scale 0→1)
- 3-in-a-row (horizontal, vertical, or diagonal) wins
- Winning line gets a colored highlight bar (400 ms stroke animation)
- All 9 cells filled with no winner → draw → "It's a Draw!" screen

### State

```kotlin
data class TicTacToeState(
    val board: List<Int?>,          // 9 cells; null, 0, or 1
    val currentPlayerIndex: Int,
    val winner: Player?,
    val isDraw: Boolean,
    val winningLine: List<Int>?
)
```

### Win Detection

After each move, check all 8 lines: 3 rows (0,1,2; 3,4,5; 6,7,8), 3 columns (0,3,6; 1,4,7; 2,5,8), 2 diagonals (0,4,8; 2,4,6). Win if any line is all same player.

## Visual Style

- **Colors:** sunny yellow `#FFD93D`, coral red `#FF6B6B`, sky blue `#4ECDC4`, leaf green `#95E06C`, soft purple `#A06CD5`, white bg
- **Font:** Fredoka (Google Fonts), fallback sans-serif
- **Shapes:** rounded corners (16 dp cards, 24 dp buttons), soft shadows
- **Animations:** Compose spring animations (`Spring.DampingRatioMediumBouncy`), confetti on win
- **Sound:** none in v1

## Project Structure

```
KabirGame/
├── .github/workflows/build-apk.yml    # auto-build on push
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/kabir/game/
│       │   ├── MainActivity.kt
│       │   ├── KabirGameApp.kt
│       │   ├── model/Player.kt
│       │   ├── ui/theme/ (Colors, Theme, Type)
│       │   ├── ui/screens/ (MainMenu, PlayerSetup, SnakesLadders, TicTacToe, Winner)
│       │   ├── ui/components/ (PhotoPicker, DiceView, BoardCell, etc.)
│       │   └── viewmodel/ (GameSession, SnakesLadders, TicTacToe)
│       └── res/ (drawables, strings, themes)
├── gradle/, gradlew, settings.gradle.kts
└── README.md
```

## Testing Strategy

- **Unit tests** (JVM, fast, no Android deps) for:
  - S&L snake/ladder jump resolution
  - S&L exact-roll-to-win and overshoot rule
  - S&L roll-6 extra-turn logic
  - TTT win detection (all 8 lines)
  - TTT draw detection
- **Manual testing** on tablet for UI/animations/photo flows — no UI automation in v1

## Build & Ship Pipeline

- **GitHub Actions workflow** (`.github/workflows/build-apk.yml`) runs on push to `main`
- Uses `ubuntu-latest` + JDK 17 + Android SDK action
- Runs `./gradlew assembleDebug` → uploads `app-debug.apk` as workflow artifact
- User downloads APK from Actions tab → sideloads onto tablet

## Permissions

- `CAMERA` — runtime prompt when user taps "Take Photo"
- No storage permission (modern photo picker handles gallery without permission)
- No internet permission

## Risks & Mitigations

| Risk | Mitigation |
|---|---|
| Large photos exhaust memory | Downscale all photos to 256×256 on capture |
| Camera permission denied | Graceful fallback — show toast, keep gallery option |
| User closes camera without taking photo | Activity contract returns success=false; no state change |
| User enters only spaces for name | Trim and validate; "Start Game" button stays disabled |
| GitHub Actions build fails | Workflow logs show error; docs/plans/README covers local build as plan B |

## Open Questions

None — all decisions confirmed during brainstorming.

## Next Step

Implementation plan in `docs/plans/2026-04-19-kabir-game-plan.md`.
