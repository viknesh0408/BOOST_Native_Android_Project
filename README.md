# BOOST Classic – Native Android & Multiplayer Backend

BOOST is a modern Android and Spring Boot implementation of the traditional Tamil children's indoor card/paper game popular during the 1990s and 2000s.

---

## 🎮 Game Overview & Traditional Rules

- **Actors and Cards**: Every chosen actor has exactly 3 identical folded paper slips. Total cards = $3 \times N$ for $N$ players (3 to 10 players).
- **BOOST Token**: A special unfolded token separate from the actor card deck. Initially belongs to Player 1 (rotates to Player 2 on Match 2, Player 3 on Match 3, etc.) and rotates clockwise to the next player each round. It cannot be passed as an actor card.
- **Round 1 Authentic Rule**: No player can shout BOOST until Round 1 completes and the BOOST token rotates to the next person.
- **Sequential Passing**: Passing happens clockwise one player at a time. Player 1 secretly selects one actor card and passes it to Player 2; Player 2 picks from their cards and passes clockwise to Player 3; continuing sequentially until all players in the round have passed.
- **Winning Condition**: The instant any player collects all 3 matching actor cards, they shout **BOOST!** and place their hand down. Card passing halts immediately.
- **Hand Stacking**: Other players race to stack their hands on top of the pile. The order of placement determines 2nd, 3rd, and subsequent ranks.

---

## 🏗️ Architecture

```
BOOST_Native_Android_Project/
├── app/                                 # Native Android Application (Jetpack Compose, MVVM)
│   ├── src/main/java/com/boost/classic/
│   │   ├── MainActivity.kt              # App entry & screen navigation
│   │   ├── core/engine/                 # Pure, UI-independent Game Engine
│   │   │   ├── BoostGameEngine.kt       # Turn, passing, token rotation & win evaluation
│   │   │   ├── GameModels.kt            # Immutable GameState, Card, Player, Phase
│   │   │   └── RulesValidator.kt        # Invariants and validation rules
│   │   ├── data/network/                # Networking & Real-Time Sync
│   │   │   ├── BoostApiClient.kt        # Retrofit-style REST API client
│   │   │   ├── BoostStompClient.kt      # STOMP WebSocket client over OkHttp
│   │   │   └── NetworkModels.kt         # DTOs with strict card privacy
│   │   ├── ui/
│   │   │   ├── theme/                   # Nostalgic Indian childhood palette
│   │   │   ├── i18n/BoostStrings.kt     # Full Tamil & English bilingual strings
│   │   │   ├── components/              # FoldedCardView, BoostTokenBadge, HandStackPileView
│   │   │   └── screens/                 # 10 Dedicated Game Screens
│   │   └── viewmodel/
│   │       ├── LocalGameViewModel.kt    # Pass-the-phone offline gameplay
│   │       └── OnlineGameViewModel.kt   # Realtime multiplayer coordination
│   └── src/test/                        # Automated Android Unit Tests
│       └── BoostGameEngineTest.kt       # 8 unit tests covering all rules
│
└── backend/                             # Server-Authoritative Spring Boot Backend
    ├── src/main/java/com/boost/backend/
    │   ├── BoostBackendApplication.java # Spring Boot entry point
    │   ├── config/WebSocketConfig.java  # STOMP broker & WebSocket endpoints
    │   ├── engine/                      # Server-Authoritative Game Engine
    │   ├── model/                       # GameRoom, Player, Card, RoomStatus
    │   ├── dto/                         # Public room state vs Private secret cards
    │   ├── service/RoomManagerService   # Room lifecycle, ready status, reconnections
    │   └── controller/                  # REST APIs and STOMP WebSocket mappings
    ├── src/test/                        # Spring Boot Engine Tests
    ├── Dockerfile                       # Multi-stage container build
    └── pom.xml                          # Maven build definition
```

---

## 🏆 Authentic Scoring & Tournament System

BOOST Classic follows the traditional scoring model where the top score scales directly with the number of players ($N$):

$$\text{Points}(\text{rank}, N) = \max(100, (N - \text{rank} + 1) \times 100)$$

| Player Count ($N$) | 1st (BOOST Shouter) | 2nd (First to Stack) | 3rd Hand | 4th Hand | 5th Hand (Top/Last) |
|:---:|:---:|:---:|:---:|:---:|:---:|
| **3 Players** | **300 PTS** 🥇 | **200 PTS** 🥈 | **100 PTS** 🥉 | — | — |
| **4 Players** | **400 PTS** 🥇 | **300 PTS** 🥈 | **200 PTS** 🥉 | **100 PTS** 🏅 | — |
| **5 Players** | **500 PTS** 🥇 | **400 PTS** 🥈 | **300 PTS** 🥉 | **200 PTS** 🏅 | **100 PTS** 🏅 |
| **10 Players** | **1,000 PTS** 🥇 | **900 PTS** 🥈 | **800 PTS** 🥉 | ... | **100 PTS** 🏅 |

- **BOOST Shouter (1st Place)**: Claims the maximum reward ($N \times 100$ pts) for completing three matching actor cards.
- **Hand Stack Race**: Players rapidly place hands over the center pile; earlier hand stacks receive higher descending points in 100-point decrements.
- **Last Hand (Over the Top)**: Receives the floor of **100 points**.

---

## 🌐 Fully Online Multiplayer (No Same Wi-Fi Required!)

Play with friends anywhere in the world across 4G, 5G, mobile data, or separate Wi-Fi networks!

### Option 1: 1-Click Online PC Tunnel (Zero Config, Free)
Run the backend on your PC and expose it securely to the internet with Cloudflare Tunnel (no account or port-forwarding needed):
1. Double-click **`start-online-tunnel.bat`** (or run `.\start-online-tunnel.ps1`).
2. It automatically starts the backend and creates a secure public HTTPS link (e.g., `https://random-name.trycloudflare.com`).
3. The link is automatically copied to your clipboard.
4. On any phone (even on 4G/5G mobile data):
   - Open **BOOST Classic**.
   - Tap **Online Multiplayer** → Tap **🌐 ONLINE SERVER** at the top.
   - Tap **📋 Paste** and **⚡ Test Connection**.
   - Create a room and tap **📤 Share Invite** or **📋 Copy Code** to send the 6-character room code to friends!

### Option 2: 24/7 Free Cloud Deployment (No PC Needed)
Deploy the backend permanently to free cloud hosting (e.g. Render.com or Railway.app):
- The repository includes a production multi-stage [Dockerfile](backend/Dockerfile) and [render.yaml](render.yaml).
- Deploying to Render gives you a permanent URL like `https://boost-game.onrender.com`.
- Paste that URL into the app's Server settings once; it saves permanently in Android `SharedPreferences` across app restarts!

---

## 🚀 How to Run

### 1. Build & Run the Android App
1. Open this project in Android Studio (Ladybug / Iguana or newer with Android SDK Platform 35).
2. Run unit tests:
   ```powershell
   .\gradlew.bat test
   ```
3. Build the debug APK:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

### 2. Run the Spring Boot Multiplayer Backend
1. Requires Java 21 and Maven 3.9+:
   ```powershell
   cd backend
   mvn clean test
   mvn spring-boot:run
   ```
2. The server runs at `http://localhost:8080` (or `http://10.0.2.2:8080` from the Android Emulator).
3. Docker deployment:
   ```bash
   cd backend
   docker build -t boost-backend:latest .
   docker run -p 8080:8080 boost-backend:latest
   ```

---

## 🔒 Security & Anti-Cheat
- **Private Card Security**: Secret cards are **never** included in public room broadcasts (`/topic/room/{code}/public`). They are delivered strictly to the authenticated player via `/topic/room/{code}/private/{playerId}` or private API response.
- **Server-Authoritative Validation**: The backend validates turn order, card ownership, round progression, legitimate 3-matching cards before accepting BOOST, and strictly prevents duplicate hand stacking.
- **Reconnection Handling**: Preserves player cards, room position, and allows re-entry using secure session tokens.
