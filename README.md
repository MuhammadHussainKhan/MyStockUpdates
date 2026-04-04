# MyStockUpdates 📈

A real-time stock price tracker for Android built with Jetpack Compose.

It connects to a WebSocket server, sends price updates every 2 seconds for 25 stock symbols, and shows live price changes in the UI.

---

## Screenshots

| Feed Screen | Detail Screen |
|---|---|
| Live list of all stocks | Price details for one stock |
|![](screenshots/feed.jpeg)|![](screenshots/detail.jpeg)|
---

## What it does

- Shows **25 stock symbols** in a scrollable list (AAPL, NVDA, TSLA, etc.)
- Prices update **every 2 seconds** via WebSocket
- List is **sorted by price** — highest at the top
- Each row shows the symbol, current price, and a **green ↑ or red ↓** indicator
- Tap any stock to open its **detail screen**
- Price **flashes green or red for 1 second** when it changes
- Top bar has a **Start / Stop button** and a connection status dot 🟢🔴
- Supports **deep links** — open any stock directly with `stocks://symbol/NVDA`

---

## Tech Stack

| What | Why |
|---|---|
| Kotlin 2.0 | Language |
| Jetpack Compose | UI |
| Navigation Compose | Screen navigation |
| Hilt | Dependency injection |
| OkHttp | WebSocket client |
| StateFlow / SharedFlow | Reactive data streams |
| Clean Architecture + MVI | App structure |

---

## Project Structure

```
app/src/main/java/com/example/stockapp/
│
├── di/                          # Hilt modules (AppModule)
│
├── domain/                      # Business logic (no Android dependencies)
│   ├── model/Stock.kt           # Stock data class + 25 symbols
│   ├── repository/              # Repository interface
│   └── usecase/                 # Connect, Disconnect, ObserveStocks
│
├── data/                        # Data sources
│   ├── remote/                  # OkHttp WebSocket client
│   └── repository/              # Repository implementation
│
├── presentation/
│   ├── 
│   ├── navigation/NavGraph.kt   # NavHost with 2 screens + deep links
│   └── screens/
│       ├── feed
│       │   ├── FeedScreen.kt
│       │   ├── FeedViewModel.kt         # Feed screen logic
│       │   ├── FeedState.kt
│       │   ├── FeedEffect.kt            # One-time events like navigation
│       │   └── FeedIntent.kt            # User actions like tapping a stock
│       │
│       ├── detail
│       │   ├── DetailScreen.kt
│       │   ├── DetailViewModel.kt       # Detail screen logic
│       │   └── DetailState.kt
│       │
│       └── FlashType.kt
│
├── ui/theme/Theme.kt            # Dark theme colors
├── MainActivity.kt
└── MyApplication.kt                  # @HiltAndroidApp
```

---

## Architecture

This app uses **Clean Architecture** split into 3 layers:

```
UI  →  ViewModel  →  UseCase  →  Repository  →  WebSocket
              ↑__________________________________|
                     (Flow updates come back up)
```

**MVI** means the UI only does 3 things:
1. Sends an **Intent** (user did something)
2. Reads a **State** (what to show)
3. Reacts to an **Effect** (one-time event like navigation)

---

## How the WebSocket works

1. App connects to `wss://ws.postman-echo.com/raw`
2. Every 2 seconds, it sends a JSON message for each symbol:
   ```json
   { "symbol": "AAPL", "price": "189.45" }
   ```
3. The server echoes it back
4. App parses the echo and updates the UI

**Only one WebSocket connection is ever open** — both the Feed and Detail screens share the same data stream. This works because the repository is a `@Singleton` and uses `StateFlow` (a hot stream that any number of collectors can subscribe to for free).

---

## Navigation

```
Feed Screen  ──(tap a stock)──►  Detail Screen
                                        ▲
                               deep link also works:
                          stocks://symbol/{SYMBOL}
```

**Try a deep link via ADB:**
```bash
adb shell am start -a android.intent.action.VIEW \
  -d "stocks://symbol/NVDA" com.my.stock.upates
```

---

## Getting Started

**Requirements:**
- Android Studio Hedgehog or newer
- JDK 17
- Android device or emulator (API 26+)
- Internet connection

**Run:**
```bash
git clone https://github.com/MuhammadHussainKhan/MyStockUpdates.git
cd stockpulse
./gradlew installDebug
```

---

## Dependencies

```toml
# gradle/libs.versions.toml

kotlin                  = "2.0.21"
compose-bom             = "2024.04.01"
navigation-compose      = "2.8.5"
hilt                    = "2.51.1"
hilt-navigation-compose = "1.2.0"
okhttp                  = "4.12.0"
lifecycle               = "2.8.3"
coroutines              = "1.8.1"
```

> **Note:** Kotlin 2.0 requires the Compose Compiler Gradle plugin.
> It is already set up in this project. See [the official guide](https://d.android.com/r/studio-ui/compose-compiler) if you hit any issues.

---

## Common Issues

**Prices not updating?**
→ Tap the **Start** button in the top bar.

**Build fails with Hilt error?**
→ Make sure `@HiltAndroidApp` is on your `Application` class.

**Deep link not working?**
→ Check that `android:scheme="stocks"` is in your `AndroidManifest.xml`.

**Compose compiler warning?**
→ Make sure `alias(libs.plugins.compose.compiler)` is in your `app/build.gradle.kts`.

---


