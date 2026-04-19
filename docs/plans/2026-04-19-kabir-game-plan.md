# Kabir Game Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build a native Android app with Snakes & Ladders and Tic-Tac-Toe, where both players upload a photo + name before each match, photos appear as game pieces, and the APK is auto-built by GitHub Actions.

**Architecture:** Single-activity Jetpack Compose app. MVVM. One shared `GameSessionViewModel` holds both players. One ViewModel per game holds game state. Pure Kotlin game logic (unit-testable, no Android deps). Compose UI with bouncy spring animations. Photos captured via camera (FileProvider) or Android's modern Photo Picker, downscaled to 256×256 Bitmap, rendered with `clip(CircleShape)`.

**Tech Stack:** Kotlin 1.9+, Android Gradle Plugin 8.2+, Jetpack Compose (BOM 2024.02+), Compose Navigation, AndroidX Activity Result Contracts, FileProvider, JUnit4 for tests, GitHub Actions for CI.

**TDD note:** Pure game-logic tasks (S&L movement, TTT win detection) use strict Red→Green→Refactor. UI/Gradle/manifest tasks use "create file → verify builds/renders → commit" since they're not meaningfully unit-testable. Manual device testing covers UI.

---

## Task 0: Initialize Project Directory and Git

**Files:**
- Create: `.gitignore`
- Create: `README.md`

**Step 1: Initialize git**

Run from `c:/Users/SAHIL/Desktop/Kabir Game`:
```bash
git init
git branch -M main
```

Expected: `Initialized empty Git repository`

**Step 2: Create `.gitignore`**

```gitignore
# Gradle
.gradle/
build/
/local.properties
/.idea/
*.iml
.DS_Store
/captures
.externalNativeBuild
.cxx
local.properties

# Android
/app/release
/app/debug

# Keystore
*.jks
*.keystore

# Misc
*.log
```

**Step 3: Create `README.md`**

```markdown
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
```

**Step 4: First commit**

```bash
git add .gitignore README.md docs/
git commit -m "chore: initialize project with design doc and readme"
```

---

## Task 1: Gradle Build Configuration (root)

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts` (root)
- Create: `gradle.properties`
- Create: `gradle/libs.versions.toml`

**Step 1: Create `settings.gradle.kts`**

```kotlin
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "KabirGame"
include(":app")
```

**Step 2: Create root `build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
```

**Step 3: Create `gradle.properties`**

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

**Step 4: Create `gradle/libs.versions.toml`**

```toml
[versions]
agp = "8.2.2"
kotlin = "1.9.22"
coreKtx = "1.12.0"
lifecycleRuntimeKtx = "2.7.0"
activityCompose = "1.8.2"
composeBom = "2024.02.02"
navigationCompose = "2.7.7"
junit = "4.13.2"
androidxJunit = "1.1.5"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "androidxJunit" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version = "1.9.22" }
```

Note: `kotlin-compose` plugin version matches kotlin version 1.9.22 (compose compiler bundled with Kotlin plugin from 1.9+). If AGP complains, use the older approach with `composeOptions.kotlinCompilerExtensionVersion = "1.5.10"` in app build.gradle instead — covered in Task 2.

**Step 5: Commit**

```bash
git add settings.gradle.kts build.gradle.kts gradle.properties gradle/libs.versions.toml
git commit -m "chore: add gradle root config and version catalog"
```

---

## Task 2: App Module Gradle Config

**Files:**
- Create: `app/build.gradle.kts`
- Create: `app/proguard-rules.pro`

**Step 1: Create `app/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.kabir.game"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.kabir.game"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.10"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))

    debugImplementation(libs.androidx.ui.tooling)
}
```

**Step 2: Create `app/proguard-rules.pro`**

```
# Empty for debug builds; keep rules minimal
```

**Step 3: Remove the `kotlin-compose` plugin from root build (revision)**

Edit `build.gradle.kts` (root) to drop the compose plugin line we added in Task 1, since we use `composeOptions.kotlinCompilerExtensionVersion` in the app module instead. Final root build.gradle.kts becomes:

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}
```

And delete the `kotlin-compose` line from `gradle/libs.versions.toml` under `[plugins]`.

**Step 4: Commit**

```bash
git add app/build.gradle.kts app/proguard-rules.pro build.gradle.kts gradle/libs.versions.toml
git commit -m "chore: add app module gradle config"
```

---

## Task 3: Gradle Wrapper

**Files:**
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradlew` (shell script)
- Create: `gradlew.bat` (batch script)
- Note: `gradle-wrapper.jar` must be added — can be copied from any Android Studio project OR generated by running `gradle wrapper` if Gradle is installed locally.

**Step 1: Create `gradle/wrapper/gradle-wrapper.properties`**

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.2-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

**Step 2: Obtain gradle-wrapper.jar**

The jar is a binary; it must be copied from an existing Android project or downloaded from https://github.com/gradle/gradle/raw/v8.2.0/gradle/wrapper/gradle-wrapper.jar

Place it at `gradle/wrapper/gradle-wrapper.jar`.

**Step 3: Create `gradlew` (Unix)**

Download from https://github.com/gradle/gradle/raw/v8.2.0/gradlew and mark executable:
```bash
chmod +x gradlew
```

**Step 4: Create `gradlew.bat` (Windows)**

Download from https://github.com/gradle/gradle/raw/v8.2.0/gradlew.bat

**Step 5: Commit**

```bash
git add gradle/wrapper/ gradlew gradlew.bat
git commit -m "chore: add gradle wrapper"
```

**Alternative (if you have Gradle 8.2 installed locally):**
```bash
gradle wrapper --gradle-version 8.2
git add gradle/wrapper/ gradlew gradlew.bat
git commit -m "chore: add gradle wrapper"
```

---

## Task 4: Android Manifest + FileProvider config

**Files:**
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/res/xml/file_paths.xml`

**Step 1: Create `AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-feature android:name="android.hardware.camera" android:required="false" />
    <uses-permission android:name="android.permission.CAMERA" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.KabirGame">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.KabirGame">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.fileprovider"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/file_paths" />
        </provider>
    </application>
</manifest>
```

**Step 2: Create `res/xml/file_paths.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <cache-path name="photos" path="photos/" />
</paths>
```

**Step 3: Commit**

```bash
git add app/src/main/AndroidManifest.xml app/src/main/res/xml/file_paths.xml
git commit -m "feat: add manifest with camera permission and file provider"
```

---

## Task 5: App Resources (theme, colors, strings, launcher icons)

**Files:**
- Create: `app/src/main/res/values/strings.xml`
- Create: `app/src/main/res/values/colors.xml`
- Create: `app/src/main/res/values/themes.xml`
- Create: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- Create: `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`
- Create: `app/src/main/res/drawable/ic_launcher_background.xml`
- Create: `app/src/main/res/drawable/ic_launcher_foreground.xml`

**Step 1: Create `strings.xml`**

```xml
<resources>
    <string name="app_name">Kabir Game</string>
</resources>
```

**Step 2: Create `colors.xml`**

```xml
<resources>
    <color name="yellow_primary">#FFD93D</color>
    <color name="coral_red">#FF6B6B</color>
    <color name="sky_blue">#4ECDC4</color>
    <color name="leaf_green">#95E06C</color>
    <color name="soft_purple">#A06CD5</color>
    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
</resources>
```

**Step 3: Create `themes.xml`**

```xml
<resources>
    <style name="Theme.KabirGame" parent="android:Theme.Material.Light.NoActionBar">
        <item name="android:statusBarColor">@color/yellow_primary</item>
        <item name="android:windowBackground">@color/white</item>
    </style>
</resources>
```

**Step 4: Create launcher icon drawables (simple colored square for v1)**

`res/drawable/ic_launcher_background.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/yellow_primary" />
</shape>
```

`res/drawable/ic_launcher_foreground.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#FF6B6B"
        android:pathData="M54,28 L74,68 L34,68 Z" />
</vector>
```

`res/mipmap-anydpi-v26/ic_launcher.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

`res/mipmap-anydpi-v26/ic_launcher_round.xml`: (same contents as `ic_launcher.xml`)

**Step 5: Commit**

```bash
git add app/src/main/res/
git commit -m "feat: add resources, theme, and launcher icon"
```

---

## Task 6: Compose Theme (Colors, Typography)

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/theme/Color.kt`
- Create: `app/src/main/java/com/kabir/game/ui/theme/Type.kt`
- Create: `app/src/main/java/com/kabir/game/ui/theme/Theme.kt`

**Step 1: Create `Color.kt`**

```kotlin
package com.kabir.game.ui.theme

import androidx.compose.ui.graphics.Color

val YellowPrimary = Color(0xFFFFD93D)
val CoralRed = Color(0xFFFF6B6B)
val SkyBlue = Color(0xFF4ECDC4)
val LeafGreen = Color(0xFF95E06C)
val SoftPurple = Color(0xFFA06CD5)
val White = Color(0xFFFFFFFF)
val Black = Color(0xFF1A1A1A)
```

**Step 2: Create `Type.kt`**

```kotlin
package com.kabir.game.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
    ),
)
```

**Step 3: Create `Theme.kt`**

```kotlin
package com.kabir.game.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = YellowPrimary,
    secondary = CoralRed,
    tertiary = SkyBlue,
    background = White,
    surface = White,
    onPrimary = Black,
    onSecondary = White,
    onBackground = Black,
    onSurface = Black,
)

@Composable
fun KabirGameTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
```

**Step 4: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/theme/
git commit -m "feat: add compose theme with playful color palette"
```

---

## Task 7: Player Model

**Files:**
- Create: `app/src/main/java/com/kabir/game/model/Player.kt`

**Step 1: Create file**

```kotlin
package com.kabir.game.model

import android.graphics.Bitmap

data class Player(
    val name: String,
    val photo: Bitmap,
)
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/model/Player.kt
git commit -m "feat: add Player model"
```

---

## Task 8: Snakes & Ladders Pure Logic (TDD — RED)

**Files:**
- Create: `app/src/main/java/com/kabir/game/game/SnakesLaddersLogic.kt` (stub)
- Test: `app/src/test/java/com/kabir/game/game/SnakesLaddersLogicTest.kt`

**Step 1: Write failing tests**

Create `app/src/test/java/com/kabir/game/game/SnakesLaddersLogicTest.kt`:

```kotlin
package com.kabir.game.game

import org.junit.Assert.assertEquals
import org.junit.Test

class SnakesLaddersLogicTest {

    @Test
    fun normalMove_movesByDiceAmount() {
        assertEquals(5, SnakesLaddersLogic.resolveMove(from = 0, diceRoll = 5))
    }

    @Test
    fun landingOnLadderBottom_climbsToTop() {
        // 4 -> 14 is a ladder
        assertEquals(14, SnakesLaddersLogic.resolveMove(from = 3, diceRoll = 1))
    }

    @Test
    fun landingOnSnakeHead_slidesToTail() {
        // 17 -> 7 is a snake
        assertEquals(7, SnakesLaddersLogic.resolveMove(from = 15, diceRoll = 2))
    }

    @Test
    fun overshootPast100_staysInPlace() {
        assertEquals(98, SnakesLaddersLogic.resolveMove(from = 98, diceRoll = 4))
    }

    @Test
    fun exactLandingOn100_wins() {
        assertEquals(100, SnakesLaddersLogic.resolveMove(from = 96, diceRoll = 4))
    }

    @Test
    fun landingOn80LadderReaches100_wins() {
        // 80 -> 100 is a ladder
        assertEquals(100, SnakesLaddersLogic.resolveMove(from = 77, diceRoll = 3))
    }

    @Test
    fun rollOf6_meansExtraTurn() {
        assertEquals(true, SnakesLaddersLogic.grantsExtraTurn(6))
        assertEquals(false, SnakesLaddersLogic.grantsExtraTurn(5))
        assertEquals(false, SnakesLaddersLogic.grantsExtraTurn(1))
    }

    @Test
    fun isWinningPosition_only100() {
        assertEquals(true, SnakesLaddersLogic.isWinningPosition(100))
        assertEquals(false, SnakesLaddersLogic.isWinningPosition(99))
        assertEquals(false, SnakesLaddersLogic.isWinningPosition(0))
    }
}
```

**Step 2: Create stub `SnakesLaddersLogic.kt` so test compiles but fails**

```kotlin
package com.kabir.game.game

object SnakesLaddersLogic {
    fun resolveMove(from: Int, diceRoll: Int): Int = TODO()
    fun grantsExtraTurn(diceRoll: Int): Boolean = TODO()
    fun isWinningPosition(position: Int): Boolean = TODO()
}
```

**Step 3: Run tests — expect failures**

```bash
./gradlew :app:testDebugUnitTest --tests "com.kabir.game.game.SnakesLaddersLogicTest"
```
Expected: 8 tests fail with `NotImplementedError`.

**Step 4: Commit the failing tests**

```bash
git add app/src/test/java/com/kabir/game/game/SnakesLaddersLogicTest.kt app/src/main/java/com/kabir/game/game/SnakesLaddersLogic.kt
git commit -m "test: add failing tests for S&L game logic"
```

---

## Task 9: Snakes & Ladders Pure Logic (TDD — GREEN)

**Files:**
- Modify: `app/src/main/java/com/kabir/game/game/SnakesLaddersLogic.kt`

**Step 1: Implement logic**

```kotlin
package com.kabir.game.game

object SnakesLaddersLogic {

    private val ladders = mapOf(
        1 to 38, 4 to 14, 9 to 31, 21 to 42, 28 to 84,
        36 to 44, 51 to 67, 71 to 91, 80 to 100,
    )

    private val snakes = mapOf(
        17 to 7, 54 to 34, 62 to 19, 64 to 60,
        87 to 24, 93 to 73, 95 to 75, 98 to 79,
    )

    val jumps: Map<Int, Int> = ladders + snakes

    fun resolveMove(from: Int, diceRoll: Int): Int {
        val target = from + diceRoll
        if (target > 100) return from
        return jumps[target] ?: target
    }

    fun grantsExtraTurn(diceRoll: Int): Boolean = diceRoll == 6

    fun isWinningPosition(position: Int): Boolean = position == 100
}
```

**Step 2: Run tests — expect pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.kabir.game.game.SnakesLaddersLogicTest"
```
Expected: all 8 tests PASS.

**Step 3: Commit**

```bash
git add app/src/main/java/com/kabir/game/game/SnakesLaddersLogic.kt
git commit -m "feat: implement S&L game logic"
```

---

## Task 10: Tic-Tac-Toe Pure Logic (TDD — RED)

**Files:**
- Create: `app/src/main/java/com/kabir/game/game/TicTacToeLogic.kt` (stub)
- Test: `app/src/test/java/com/kabir/game/game/TicTacToeLogicTest.kt`

**Step 1: Write failing tests**

```kotlin
package com.kabir.game.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TicTacToeLogicTest {

    @Test
    fun emptyBoard_noWinner() {
        val board = listOf(null, null, null, null, null, null, null, null, null)
        assertNull(TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun topRowAllPlayer0_winsWithLine012() {
        val board = listOf(0, 0, 0, null, null, null, null, null, null)
        assertEquals(listOf(0, 1, 2), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun middleRowAllPlayer1_winsWithLine345() {
        val board = listOf(null, null, null, 1, 1, 1, null, null, null)
        assertEquals(listOf(3, 4, 5), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun leftColumnAllPlayer0_winsWithLine036() {
        val board = listOf(0, null, null, 0, null, null, 0, null, null)
        assertEquals(listOf(0, 3, 6), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun diagonalTopLeftAllPlayer1_winsWithLine048() {
        val board = listOf(1, null, null, null, 1, null, null, null, 1)
        assertEquals(listOf(0, 4, 8), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun diagonalTopRightAllPlayer0_winsWithLine246() {
        val board = listOf(null, null, 0, null, 0, null, 0, null, null)
        assertEquals(listOf(2, 4, 6), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun mixedLineInRow_noWinner() {
        val board = listOf(0, 1, 0, null, null, null, null, null, null)
        assertNull(TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun fullBoardNoWinner_isDraw() {
        val board = listOf(0, 1, 0, 0, 1, 1, 1, 0, 0)
        assertNull(TicTacToeLogic.checkWinningLine(board))
        assertEquals(true, TicTacToeLogic.isDraw(board))
    }

    @Test
    fun partialBoard_notDraw() {
        val board = listOf(0, 1, null, null, null, null, null, null, null)
        assertEquals(false, TicTacToeLogic.isDraw(board))
    }
}
```

**Step 2: Create stub**

```kotlin
package com.kabir.game.game

object TicTacToeLogic {
    fun checkWinningLine(board: List<Int?>): List<Int>? = TODO()
    fun isDraw(board: List<Int?>): Boolean = TODO()
}
```

**Step 3: Run tests — expect failures**

```bash
./gradlew :app:testDebugUnitTest --tests "com.kabir.game.game.TicTacToeLogicTest"
```
Expected: 9 tests fail.

**Step 4: Commit**

```bash
git add app/src/test/java/com/kabir/game/game/TicTacToeLogicTest.kt app/src/main/java/com/kabir/game/game/TicTacToeLogic.kt
git commit -m "test: add failing tests for TTT game logic"
```

---

## Task 11: Tic-Tac-Toe Pure Logic (TDD — GREEN)

**Files:**
- Modify: `app/src/main/java/com/kabir/game/game/TicTacToeLogic.kt`

**Step 1: Implement**

```kotlin
package com.kabir.game.game

object TicTacToeLogic {

    private val winningLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),   // rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),   // columns
        listOf(0, 4, 8), listOf(2, 4, 6),                     // diagonals
    )

    fun checkWinningLine(board: List<Int?>): List<Int>? {
        for (line in winningLines) {
            val (a, b, c) = line
            val v = board[a]
            if (v != null && v == board[b] && v == board[c]) {
                return line
            }
        }
        return null
    }

    fun isDraw(board: List<Int?>): Boolean {
        return board.all { it != null } && checkWinningLine(board) == null
    }
}
```

**Step 2: Run tests — expect pass**

```bash
./gradlew :app:testDebugUnitTest --tests "com.kabir.game.game.TicTacToeLogicTest"
```
Expected: all 9 tests PASS.

**Step 3: Commit**

```bash
git add app/src/main/java/com/kabir/game/game/TicTacToeLogic.kt
git commit -m "feat: implement TTT game logic with win/draw detection"
```

---

## Task 12: Photo Utility (Bitmap scaling/cropping)

**Files:**
- Create: `app/src/main/java/com/kabir/game/util/PhotoUtil.kt`

**Step 1: Create file**

```kotlin
package com.kabir.game.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.InputStream
import kotlin.math.min

object PhotoUtil {

    private const val TARGET_SIZE = 256

    fun loadAndPrepare(context: Context, uri: Uri): Bitmap? {
        return try {
            val original = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: return null

            val rotated = applyExifRotation(context, uri, original)
            centerCropSquare(rotated).let { cropped ->
                Bitmap.createScaledBitmap(cropped, TARGET_SIZE, TARGET_SIZE, true)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun centerCropSquare(src: Bitmap): Bitmap {
        val size = min(src.width, src.height)
        val x = (src.width - size) / 2
        val y = (src.height - size) / 2
        return Bitmap.createBitmap(src, x, y, size, size)
    }

    private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val input: InputStream = context.contentResolver.openInputStream(uri) ?: return bitmap
            val exif = ExifInterface(input)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            input.close()
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                else -> return bitmap
            }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
        }
    }
}
```

**Step 2: Add exifinterface dependency**

Add to `gradle/libs.versions.toml` under `[versions]`:
```toml
exifinterface = "1.3.7"
```
Under `[libraries]`:
```toml
androidx-exifinterface = { group = "androidx.exifinterface", name = "exifinterface", version.ref = "exifinterface" }
```
Add to `app/build.gradle.kts` dependencies:
```kotlin
implementation(libs.androidx.exifinterface)
```

**Step 3: Build to verify**

```bash
./gradlew :app:compileDebugKotlin
```
Expected: BUILD SUCCESSFUL.

**Step 4: Commit**

```bash
git add app/src/main/java/com/kabir/game/util/PhotoUtil.kt gradle/libs.versions.toml app/build.gradle.kts
git commit -m "feat: add photo loading utility with exif rotation and square crop"
```

---

## Task 13: GameSessionViewModel (shared player state)

**Files:**
- Create: `app/src/main/java/com/kabir/game/viewmodel/GameSessionViewModel.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.viewmodel

import androidx.lifecycle.ViewModel
import com.kabir.game.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameSessionViewModel : ViewModel() {

    private val _player1 = MutableStateFlow<Player?>(null)
    val player1: StateFlow<Player?> = _player1.asStateFlow()

    private val _player2 = MutableStateFlow<Player?>(null)
    val player2: StateFlow<Player?> = _player2.asStateFlow()

    fun setPlayer1(player: Player) { _player1.value = player }
    fun setPlayer2(player: Player) { _player2.value = player }

    fun clear() {
        _player1.value = null
        _player2.value = null
    }

    fun bothReady(): Boolean = _player1.value != null && _player2.value != null
}
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/viewmodel/GameSessionViewModel.kt
git commit -m "feat: add GameSessionViewModel holding both players"
```

---

## Task 14: SnakesLaddersViewModel

**Files:**
- Create: `app/src/main/java/com/kabir/game/viewmodel/SnakesLaddersViewModel.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kabir.game.game.SnakesLaddersLogic
import com.kabir.game.model.Player
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SnakesLaddersState(
    val player1Position: Int = 0,
    val player2Position: Int = 0,
    val currentPlayerIndex: Int = 0,
    val lastDiceRoll: Int? = null,
    val isRolling: Boolean = false,
    val isMoving: Boolean = false,
    val winner: Player? = null,
)

class SnakesLaddersViewModel(
    private val player1: Player,
    private val player2: Player,
) : ViewModel() {

    private val _state = MutableStateFlow(SnakesLaddersState())
    val state: StateFlow<SnakesLaddersState> = _state.asStateFlow()

    fun rollDice() {
        val current = _state.value
        if (current.isRolling || current.isMoving || current.winner != null) return

        viewModelScope.launch {
            _state.value = current.copy(isRolling = true, lastDiceRoll = null)
            delay(500)
            val roll = Random.nextInt(1, 7)
            _state.value = _state.value.copy(isRolling = false, lastDiceRoll = roll, isMoving = true)
            delay(200)
            applyMove(roll)
            _state.value = _state.value.copy(isMoving = false)

            val winner = computeWinner()
            if (winner != null) {
                _state.value = _state.value.copy(winner = winner)
                return@launch
            }
            if (!SnakesLaddersLogic.grantsExtraTurn(roll)) {
                _state.value = _state.value.copy(
                    currentPlayerIndex = 1 - _state.value.currentPlayerIndex
                )
            }
        }
    }

    private fun applyMove(roll: Int) {
        val s = _state.value
        _state.value = if (s.currentPlayerIndex == 0) {
            s.copy(player1Position = SnakesLaddersLogic.resolveMove(s.player1Position, roll))
        } else {
            s.copy(player2Position = SnakesLaddersLogic.resolveMove(s.player2Position, roll))
        }
    }

    private fun computeWinner(): Player? {
        val s = _state.value
        return when {
            SnakesLaddersLogic.isWinningPosition(s.player1Position) -> player1
            SnakesLaddersLogic.isWinningPosition(s.player2Position) -> player2
            else -> null
        }
    }

    fun reset() { _state.value = SnakesLaddersState() }

    fun playerAt(index: Int): Player = if (index == 0) player1 else player2
}
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/viewmodel/SnakesLaddersViewModel.kt
git commit -m "feat: add S&L view model with dice and turn logic"
```

---

## Task 15: TicTacToeViewModel

**Files:**
- Create: `app/src/main/java/com/kabir/game/viewmodel/TicTacToeViewModel.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.viewmodel

import androidx.lifecycle.ViewModel
import com.kabir.game.game.TicTacToeLogic
import com.kabir.game.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TicTacToeState(
    val board: List<Int?> = List(9) { null },
    val currentPlayerIndex: Int = 0,
    val winner: Player? = null,
    val isDraw: Boolean = false,
    val winningLine: List<Int>? = null,
)

class TicTacToeViewModel(
    private val player1: Player,
    private val player2: Player,
) : ViewModel() {

    private val _state = MutableStateFlow(TicTacToeState())
    val state: StateFlow<TicTacToeState> = _state.asStateFlow()

    fun tapCell(index: Int) {
        val s = _state.value
        if (s.winner != null || s.isDraw) return
        if (s.board[index] != null) return

        val newBoard = s.board.toMutableList().apply { this[index] = s.currentPlayerIndex }
        val winningLine = TicTacToeLogic.checkWinningLine(newBoard)
        val winner = winningLine?.let { if (s.currentPlayerIndex == 0) player1 else player2 }
        val isDraw = winner == null && TicTacToeLogic.isDraw(newBoard)

        _state.value = s.copy(
            board = newBoard,
            currentPlayerIndex = if (winner != null || isDraw) s.currentPlayerIndex else 1 - s.currentPlayerIndex,
            winner = winner,
            isDraw = isDraw,
            winningLine = winningLine,
        )
    }

    fun reset() { _state.value = TicTacToeState() }

    fun playerAt(index: Int): Player = if (index == 0) player1 else player2
}
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/viewmodel/TicTacToeViewModel.kt
git commit -m "feat: add TTT view model with turn and win state"
```

---

## Task 16: Navigation Routes + MainActivity + App Root

**Files:**
- Create: `app/src/main/java/com/kabir/game/MainActivity.kt`
- Create: `app/src/main/java/com/kabir/game/KabirGameApp.kt`
- Create: `app/src/main/java/com/kabir/game/nav/Routes.kt`

**Step 1: Create `nav/Routes.kt`**

```kotlin
package com.kabir.game.nav

object Routes {
    const val MAIN_MENU = "main_menu"
    const val PLAYER_SETUP = "player_setup/{game}"
    const val SNAKES_LADDERS = "snakes_ladders"
    const val TIC_TAC_TOE = "tic_tac_toe"
    const val WINNER = "winner/{game}"

    fun playerSetup(game: String) = "player_setup/$game"
    fun winner(game: String) = "winner/$game"

    const val GAME_SL = "sl"
    const val GAME_TTT = "ttt"
}
```

**Step 2: Create `MainActivity.kt`**

```kotlin
package com.kabir.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kabir.game.ui.theme.KabirGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KabirGameTheme {
                KabirGameApp()
            }
        }
    }
}
```

**Step 3: Create `KabirGameApp.kt`**

```kotlin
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
```

**Step 4: Commit**

```bash
git add app/src/main/java/com/kabir/game/MainActivity.kt app/src/main/java/com/kabir/game/KabirGameApp.kt app/src/main/java/com/kabir/game/nav/Routes.kt
git commit -m "feat: add MainActivity, app root, and navigation graph"
```

---

## Task 17: Reusable CircularPhoto Component

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/components/CircularPhoto.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image

@Composable
fun CircularPhoto(
    bitmap: Bitmap?,
    size: Dp = 64.dp,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    borderWidthDp: Dp = 3.dp,
    modifier: Modifier = Modifier,
) {
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(borderWidthDp, borderColor, CircleShape)
        )
    } else {
        Surface(
            shape = CircleShape,
            color = Color(0xFFE0E0E0),
            modifier = modifier.size(size)
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = Color.Gray,
            )
        }
    }
}
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/components/CircularPhoto.kt
git commit -m "feat: add CircularPhoto component"
```

---

## Task 18: MainMenuScreen

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/screens/MainMenuScreen.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
                emoji = "🐍",
                color = CoralRed,
                onClick = onSnakesLaddersSelected,
            )
            Spacer(Modifier.height(24.dp))
            GameCard(
                title = "Tic-Tac-Toe",
                emoji = "❌⭕",
                color = SkyBlue,
                onClick = onTicTacToeSelected,
            )
        }
    }
}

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
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/screens/MainMenuScreen.kt
git commit -m "feat: add main menu screen"
```

---

## Task 19: PlayerSetupScreen (camera + gallery)

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/screens/PlayerSetupScreen.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.kabir.game.model.Player
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.util.PhotoUtil
import com.kabir.game.viewmodel.GameSessionViewModel
import kotlinx.coroutines.flow.collectAsState
import androidx.compose.runtime.getValue
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSetupScreen(
    session: GameSessionViewModel,
    onStart: () -> Unit,
    onBack: () -> Unit,
) {
    var p1Name by rememberSaveable { mutableStateOf("") }
    var p2Name by rememberSaveable { mutableStateOf("") }
    var p1Photo by remember { mutableStateOf<Bitmap?>(null) }
    var p2Photo by remember { mutableStateOf<Bitmap?>(null) }

    Scaffold(
        containerColor = YellowPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Who's Playing?", color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PlayerCard(
                label = "Player 1",
                cardColor = CoralRed,
                name = p1Name,
                onNameChange = { p1Name = it.take(15) },
                photo = p1Photo,
                onPhotoPicked = { p1Photo = it },
            )
            PlayerCard(
                label = "Player 2",
                cardColor = SkyBlue,
                name = p2Name,
                onNameChange = { p2Name = it.take(15) },
                photo = p2Photo,
                onPhotoPicked = { p2Photo = it },
            )

            Spacer(Modifier.weight(1f))

            val ready = p1Name.isNotBlank() && p2Name.isNotBlank() && p1Photo != null && p2Photo != null
            Button(
                onClick = {
                    session.setPlayer1(Player(p1Name.trim(), p1Photo!!))
                    session.setPlayer2(Player(p2Name.trim(), p2Photo!!))
                    onStart()
                },
                enabled = ready,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            ) {
                Text("Start Game", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun PlayerCard(
    label: String,
    cardColor: Color,
    name: String,
    onNameChange: (String) -> Unit,
    photo: Bitmap?,
    onPhotoPicked: (Bitmap) -> Unit,
) {
    val context = LocalContext.current
    var showSheet by remember { mutableStateOf(false) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = PhotoUtil.loadAndPrepare(context, uri)
            if (bmp != null) onPhotoPicked(bmp)
            else Toast.makeText(context, "Couldn't load photo", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            val bmp = PhotoUtil.loadAndPrepare(context, pendingCameraUri!!)
            if (bmp != null) onPhotoPicked(bmp)
            else Toast.makeText(context, "Couldn't load photo", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createCameraUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Camera permission denied. Try Gallery instead.", Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(label, style = MaterialTheme.typography.labelLarge, color = cardColor)
                Spacer(Modifier.height(8.dp))
                CircularPhoto(
                    bitmap = photo,
                    size = 72.dp,
                    borderColor = cardColor,
                    modifier = Modifier
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showSheet = true }) {
                    Text("Add Photo", color = cardColor)
                }
            }
            Spacer(Modifier.width(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        showSheet = false
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Take Photo")
                }
                Button(
                    onClick = {
                        showSheet = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Choose from Gallery")
                }
            }
        }
    }
}

private fun createCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/screens/PlayerSetupScreen.kt
git commit -m "feat: add player setup screen with camera and gallery photo picker"
```

---

## Task 20: SnakesLaddersScreen (board + dice + tokens)

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/screens/SnakesLaddersScreen.kt`
- Create: `app/src/main/java/com/kabir/game/ui/components/SnakesLaddersBoard.kt`
- Create: `app/src/main/java/com/kabir/game/ui/components/Dice.kt`

**Step 1: Create `Dice.kt`**

```kotlin
package com.kabir.game.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import kotlinx.coroutines.delay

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
```

**Step 2: Create `SnakesLaddersBoard.kt`**

```kotlin
package com.kabir.game.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.graphics.Bitmap
import com.kabir.game.game.SnakesLaddersLogic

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
                    // Row 0 displayed is top of board = squares 91..100
                    // boustrophedon: rows alternate direction
                    val boardRow = 9 - row // 9 for top, 0 for bottom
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
                                Box(
                                    Modifier.align(Alignment.Center).padding(2.dp),
                                ) {
                                    Text(marker, fontSize = 14.sp)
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
        sq in ladderBottoms -> "🪜→${ladderBottoms[sq]}"
        sq in snakeHeads -> "🐍→${snakeHeads[sq]}"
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
    // square 1..100; displayed row 0 at top
    val boardRow = (square - 1) / 10 // 0 = bottom
    val col = if (boardRow % 2 == 0) {
        (square - 1) % 10
    } else {
        9 - ((square - 1) % 10)
    }
    val displayRow = 9 - boardRow
    return RowCol(displayRow, col)
}
```

**Step 3: Create `SnakesLaddersScreen.kt`**

```kotlin
package com.kabir.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.components.Dice
import com.kabir.game.ui.components.SnakesLaddersBoard
import com.kabir.game.ui.theme.*
import com.kabir.game.viewmodel.GameSessionViewModel
import com.kabir.game.viewmodel.SnakesLaddersViewModel
import kotlinx.coroutines.flow.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun SnakesLaddersScreen(
    session: GameSessionViewModel,
    onWin: () -> Unit,
    onQuit: () -> Unit,
) {
    val p1 = session.player1.collectAsState().value
    val p2 = session.player2.collectAsState().value
    if (p1 == null || p2 == null) {
        LaunchedEffect(Unit) { onQuit() }
        return
    }
    val vm: SnakesLaddersViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                SnakesLaddersViewModel(p1, p2) as T
        }
    )
    val state by vm.state.collectAsState()

    LaunchedEffect(state.winner) {
        if (state.winner != null) onWin()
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
            TurnIndicator(state.currentPlayerIndex, p1Name = p1.name, p2Name = p2.name,
                p1Photo = p1.photo, p2Photo = p2.photo)

            SnakesLaddersBoard(
                player1Position = state.player1Position,
                player2Position = state.player2Position,
                player1Photo = p1.photo,
                player2Photo = p2.photo,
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
    p1Photo: android.graphics.Bitmap,
    p2Photo: android.graphics.Bitmap,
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
```

**Step 4: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/screens/SnakesLaddersScreen.kt app/src/main/java/com/kabir/game/ui/components/SnakesLaddersBoard.kt app/src/main/java/com/kabir/game/ui/components/Dice.kt
git commit -m "feat: add snakes & ladders screen with board, dice, and animated tokens"
```

---

## Task 21: TicTacToeScreen

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/screens/TicTacToeScreen.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.viewmodel.GameSessionViewModel
import com.kabir.game.viewmodel.TicTacToeViewModel
import kotlinx.coroutines.flow.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(
    session: GameSessionViewModel,
    onEnd: () -> Unit,
    onQuit: () -> Unit,
) {
    val p1 = session.player1.collectAsState().value
    val p2 = session.player2.collectAsState().value
    if (p1 == null || p2 == null) {
        LaunchedEffect(Unit) { onQuit() }
        return
    }
    val vm: TicTacToeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                TicTacToeViewModel(p1, p2) as T
        }
    )
    val state by vm.state.collectAsState()

    LaunchedEffect(state.winner, state.isDraw) {
        if (state.winner != null || state.isDraw) onEnd()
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
                    bitmap = if (state.currentPlayerIndex == 0) p1.photo else p2.photo,
                    size = 48.dp,
                    borderColor = if (state.currentPlayerIndex == 0) CoralRed else SkyBlue,
                )
                Text(
                    "${if (state.currentPlayerIndex == 0) p1.name else p2.name}'s turn",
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
                                p1Photo = p1.photo,
                                p2Photo = p2.photo,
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
    p1Photo: android.graphics.Bitmap,
    p2Photo: android.graphics.Bitmap,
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
```

**Step 2: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/screens/TicTacToeScreen.kt
git commit -m "feat: add tic-tac-toe screen with photo cells and win highlight"
```

---

## Task 22: WinnerScreen

**Files:**
- Create: `app/src/main/java/com/kabir/game/ui/screens/WinnerScreen.kt`

**Step 1: Create**

```kotlin
package com.kabir.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.LeafGreen
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.viewmodel.GameSessionViewModel
import kotlinx.coroutines.flow.collectAsState

@Composable
fun WinnerScreen(
    session: GameSessionViewModel,
    game: String,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val p1 by session.player1.collectAsState()
    val p2 by session.player2.collectAsState()
    if (p1 == null || p2 == null) {
        onMainMenu()
        return
    }

    Scaffold(containerColor = YellowPrimary) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "🎉",
                fontSize = 72.sp,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Game Over!",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(32.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircularPhoto(bitmap = p1!!.photo, size = 96.dp, borderColor = CoralRed)
                CircularPhoto(bitmap = p2!!.photo, size = 96.dp, borderColor = SkyBlue)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "${p1!!.name} vs ${p2!!.name}",
                style = MaterialTheme.typography.titleLarge,
            )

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
```

Note: The winning-player display is simplified (shows "Game Over!" + both players). This is because the game ViewModels are recreated on re-entry to the game screen, so winner state isn't available here. A v1 tradeoff; both players' faces celebrate together. Extending this to pipe the winner through nav is a future enhancement (save result in session VM when `onWin`/`onEnd` fires).

Actually — let's do it properly. Update `GameSessionViewModel` to hold last winner and update the WinnerScreen to show it.

**Step 1a (revision): Extend `GameSessionViewModel`**

Edit `app/src/main/java/com/kabir/game/viewmodel/GameSessionViewModel.kt` — add:

```kotlin
private val _lastWinner = MutableStateFlow<Player?>(null)
val lastWinner: StateFlow<Player?> = _lastWinner.asStateFlow()

private val _lastDraw = MutableStateFlow(false)
val lastDraw: StateFlow<Boolean> = _lastDraw.asStateFlow()

fun setResult(winner: Player?, isDraw: Boolean) {
    _lastWinner.value = winner
    _lastDraw.value = isDraw
}

// In clear():
_lastWinner.value = null
_lastDraw.value = false
```

**Step 1b (revision): Pipe result from S&L screen**

Edit `SnakesLaddersScreen.kt` — change the `LaunchedEffect(state.winner)` block:
```kotlin
LaunchedEffect(state.winner) {
    if (state.winner != null) {
        session.setResult(state.winner, false)
        onWin()
    }
}
```

**Step 1c (revision): Pipe result from TTT screen**

Edit `TicTacToeScreen.kt`:
```kotlin
LaunchedEffect(state.winner, state.isDraw) {
    if (state.winner != null || state.isDraw) {
        session.setResult(state.winner, state.isDraw)
        onEnd()
    }
}
```

**Step 1d (revision): Update WinnerScreen to use result**

```kotlin
package com.kabir.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.LeafGreen
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.viewmodel.GameSessionViewModel
import kotlinx.coroutines.flow.collectAsState

@Composable
fun WinnerScreen(
    session: GameSessionViewModel,
    game: String,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val winner by session.lastWinner.collectAsState()
    val isDraw by session.lastDraw.collectAsState()

    Scaffold(containerColor = YellowPrimary) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (isDraw) {
                Text("🤝", fontSize = 72.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "It's a Draw!",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )
            } else if (winner != null) {
                Text("🏆", fontSize = 72.sp)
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
```

**Step 2: Build**

```bash
./gradlew :app:assembleDebug
```
Expected: BUILD SUCCESSFUL.

**Step 3: Commit**

```bash
git add app/src/main/java/com/kabir/game/ui/screens/WinnerScreen.kt app/src/main/java/com/kabir/game/viewmodel/GameSessionViewModel.kt app/src/main/java/com/kabir/game/ui/screens/SnakesLaddersScreen.kt app/src/main/java/com/kabir/game/ui/screens/TicTacToeScreen.kt
git commit -m "feat: add winner screen with winner/draw display piped through session"
```

---

## Task 23: GitHub Actions Workflow for APK Build

**Files:**
- Create: `.github/workflows/build-apk.yml`

**Step 1: Create**

```yaml
name: Build APK

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17

      - name: Set up Android SDK
        uses: android-actions/setup-android@v3

      - name: Cache Gradle
        uses: actions/cache@v4
        with:
          path: |
            ~/.gradle/caches
            ~/.gradle/wrapper
          key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*', '**/gradle-wrapper.properties', '**/libs.versions.toml') }}
          restore-keys: ${{ runner.os }}-gradle-

      - name: Grant execute permission for gradlew
        run: chmod +x gradlew

      - name: Build debug APK
        run: ./gradlew assembleDebug --no-daemon --stacktrace

      - name: Run unit tests
        run: ./gradlew testDebugUnitTest --no-daemon

      - name: Upload APK artifact
        uses: actions/upload-artifact@v4
        with:
          name: app-debug-apk
          path: app/build/outputs/apk/debug/app-debug.apk
          if-no-files-found: error
          retention-days: 14
```

**Step 2: Commit**

```bash
git add .github/workflows/build-apk.yml
git commit -m "ci: add github actions workflow to build and upload apk"
```

---

## Task 24: Final Build & Sanity Check

**Step 1: Build locally (if Gradle installed)**

```bash
./gradlew clean assembleDebug
```
Expected: BUILD SUCCESSFUL. APK at `app/build/outputs/apk/debug/app-debug.apk`.

If no local Gradle: skip — GitHub Actions will verify.

**Step 2: Run all unit tests**

```bash
./gradlew testDebugUnitTest
```
Expected: 17 tests pass (8 S&L + 9 TTT).

**Step 3: Push to GitHub**

```bash
# user creates empty repo on github.com, then:
git remote add origin https://github.com/<user>/kabir-game.git
git push -u origin main
```

**Step 4: Verify workflow runs**

Open the repo → Actions tab → watch "Build APK" run → when complete, click the run → scroll to Artifacts → download `app-debug-apk`.

**Step 5: Install on tablet**

1. Transfer `app-debug.apk` to tablet (email, Google Drive, USB, etc.)
2. On tablet: Settings → Security → enable "Install unknown apps" for the file manager
3. Open the APK file → Install → launch "Kabir Game"

---

## Summary

- **24 tasks**, mix of TDD (game logic) and file-creation (Gradle, manifest, Compose UI, CI)
- **17 unit tests** covering S&L and TTT logic
- **Gradle + GitHub Actions** producing downloadable APK on every push
- **All design decisions** from `docs/plans/2026-04-19-kabir-game-design.md` implemented

## Next Step for User

Run the tasks in order. Between tasks, I can help debug any build errors.
