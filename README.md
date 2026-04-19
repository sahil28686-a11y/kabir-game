# Kabir Game

A playful Android app with Snakes & Ladders and Tic-Tac-Toe. Both players upload a photo + name; their faces become the game pieces.

## Build the APK

### Option A — GitHub Actions (no local setup)
1. Push this repo to GitHub
2. Go to the Actions tab → wait ~5 min for "Build APK" workflow to finish
3. Click the completed run → download `app-debug.apk` from Artifacts
4. Transfer to your Android tablet, enable "Install unknown apps," tap to install

### Option B — Local (Android Studio)
1. Install [Android Studio](https://developer.android.com/studio)
2. Open this folder
3. Build → Build APK(s)
4. APK appears in `app/build/outputs/apk/debug/app-debug.apk`

## How to Play

1. Open app → pick Snakes & Ladders or Tic-Tac-Toe
2. Both players enter name + upload a face photo (camera or gallery)
3. Play — photos appear as game pieces
4. Winner screen → Play Again or Main Menu
