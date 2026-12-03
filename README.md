# Boost – Native Android & Multiplayer Backend

**Boost** (by YuvinaTech) is a native Android (Jetpack Compose) and Spring Boot implementation of the traditional Tamil children's indoor folded-paper card game popular during the 1990s and 2000s.

---

## ✨ Key Features

- **Local Pass-and-Play & Online Multiplayer**: Play with 3 to 10 players offline on one device or online across any network.
- **Clickable Room Invite Links**: Share an invite link (`https://boost-native-android-project.onrender.com/join/{roomCode}`) that redirects straight into the Boost app (`boost://join/{roomCode}`) and automatically joins the room—or offers an APK download if the app isn't installed yet.
- **In-Game Voice Chat**: Real-time push/toggle microphone voice chat in multiplayer lobbies and gameplay, routed to the device loudspeaker.
- **In-Game App Updates**: Automatically checks `/api/app-version` on startup (and manually from Settings) and prompts players on older versions to download the latest APK directly from `/api/download-apk`.
- **Bilingual Support (English & Tamil)**: Full UI and gameplay support in both English and Tamil.
- **Traditional Audio & Haptics**: Classic sound effects, minimal adapted background music, and tactile haptic feedback.

---

## 🎮 Game Overview & Traditional Rules

- **Actors and Cards**: Every chosen actor has exactly 3 identical folded paper slips. Total cards = $3 \times N$ for $N$ players (3 to 10 players).
- **BOOST Token**: A special unfolded token separate from the actor card deck. Initially belongs to Player 1 (rotates to Player 2 on Match 2, Player 3 on Match 3, etc.) and rotates clockwise to the next player each round. It cannot be passed as an actor card.
- **Round 1 Authentic Rule**: No player can shout BOOST until Round 1 completes and the BOOST token rotates to the next person.
- **Sequential Passing**: Passing happens clockwise one player at a time. Player 1 secretly selects one actor card and passes it to Player 2; Player 2 picks from their cards and passes clockwise to Player 3; continuing sequentially until all players in the round have passed.
- **Winning Condition**: The instant any player collects all 3 matching actor cards, they shout **BOOST!** and place their hand down. Card passing halts immediately.
- **Hand Stacking**: Other players race to stack their hands on top of the pile. The order of placement determines 2nd, 3rd, and subsequent ranks.

---

## 🏆 Authentic Scoring & Tournament System

Boost follows the traditional scoring model where the top score scales directly with the number of players ($N$):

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

## 🏗️ Architecture

```
BOOST_Native_Android_Project/
├── app/                                 # Native Android Application (Jetpack Compose, MVVM)
│   ├── build.gradle.kts                 # App config, versionCode/versionName & custom buildDir
│   └── src/main/java/com/boost/classic/
│       ├── MainActivity.kt              # App entry, deep link handling & screen navigation
│       ├── core/engine/                 # Pure, UI-independent Game Engine
│       │   ├── BoostGameEngine.kt       # Turn, passing, token rotation & win evaluation
│       │   ├── GameModels.kt            # Immutable GameState, Card, Player, Phase
│       │   └── RulesValidator.kt        # Invariants and validation rules
│       ├── data/network/                # Networking, Real-Time Sync & Voice
│       │   ├── BoostApiClient.kt        # REST client (rooms, app-version)
│       │   ├── BoostStompClient.kt      # STOMP WebSocket client over OkHttp
│       │   ├── NetworkModels.kt         # DTOs with strict card privacy
│       │   └── VoiceChatManager.kt      # AudioRecord / AudioTrack voice chat manager
│       ├── notifications/
│       │   └── BoostNotificationHelper.kt # Daily game reminder notifications
│       ├── ui/
│       │   ├── theme/Theme.kt           # Nostalgic Indian childhood palette
│       │   ├── i18n/BoostStrings.kt     # Full Tamil & English bilingual strings
│       │   ├── components/              # Components, HapticHelper, SettingsPrefs, SoundEffects
│       │   └── screens/                 # MenuScreens, LocalGameScreens, OnlineLobbyScreen, OnlineGameplayScreen
│       └── viewmodel/
│           ├── LocalGameViewModel.kt    # Pass-the-phone offline gameplay
│           └── OnlineGameViewModel.kt   # Realtime multiplayer, voice & update coordination
│
├── backend/                             # Server-Authoritative Spring Boot Backend
│   ├── src/main/java/com/boost/backend/
│   │   ├── BoostBackendApplication.java # Spring Boot entry point
│   │   ├── config/WebSocketConfig.java  # STOMP broker & WebSocket endpoints (/ws-boost)
│   │   ├── engine/AuthoritativeGameEngine.java
│   │   ├── model/                       # GameRoom, Player, Card, RoomStatus
│   │   ├── dto/                         # Public/Private DTOs & VoicePacketDto
│   │   ├── service/RoomManagerService.java
│   │   └── controller/
│   │       ├── HomeController.java      # Status page (/), /api/health, /join/{code} redirect
│   │       ├── RoomRestController.java  # /api/rooms, /api/app-version, /api/download-apk
│   │       └── GameWebSocketController.java
│   ├── src/test/                        # Spring Boot Engine Tests
│   └── pom.xml                          # Maven build definition
│
├── Dockerfile                           # Root multi-stage Docker build (bundles BOOST-Classic-debug.apk)
├── render.yaml                          # Render.com cloud deployment config
├── BOOST-Classic-debug.apk              # Latest prebuilt APK served by /api/download-apk
├── start-backend.bat                    # Start Spring Boot backend locally
├── start-online-tunnel.bat / .ps1       # 1-Click Cloudflare Tunnel for local PC hosting
└── README.md
```

---

## 📱 How to Play Online & Invite Friends

1. **Install the App**: Download `BOOST-Classic-debug.apk` from `/api/download-apk` on the hosted backend (or build it from source).
2. **Default Cloud Server**: The app defaults to `https://boost-native-android-project.onrender.com`, so you can create or join rooms immediately over Wi-Fi, 4G, or 5G.
3. **Create & Share a Room**:
   - Enter your display name and tap **Online Multiplayer** → **Create Room**.
   - Tap **📤 Share Invite** to send a clickable invite link (`https://boost-native-android-project.onrender.com/join/{roomCode}`) or **📋 Copy Code** to copy the 6-character code.
4. **Join via Link**:
   - When a friend taps the shared invite link on Android, the browser redirects to `boost://join/{roomCode}`, opens **Boost**, and automatically joins your lobby.
   - If they don't have the app installed yet, the page offers a **Download Boost App (APK)** button.
5. **Voice Chat**:
   - Tap the microphone toggle in the online lobby or gameplay screen (grant microphone permission when prompted) to talk with other players in the room.

### Optional: Host Temporarily from Your PC (Cloudflare Tunnel)
1. Double-click **`start-online-tunnel.bat`** (or run `.\start-online-tunnel.ps1`).
2. It starts the backend locally and opens a public HTTPS tunnel (`https://*.trycloudflare.com`), copying the URL to your clipboard.
3. In the app's **Online Multiplayer** screen, tap **🌐 ONLINE SERVER**, paste the tunnel URL, and tap **⚡ Test Connection**.

---

## 🛠️ Developer Guide: Build, Test & Release

### 1. Run Backend Tests & Server
Requires **Java 21** and **Maven 3.9+**:
```powershell
cd backend
mvn test
mvn spring-boot:run
```
- Local server runs at `http://localhost:8080` (or `http://10.0.2.2:8080` from the Android Emulator).
- Key backend endpoints:
  - `GET /` — Server status page
  - `GET /api/health` — Health check
  - `GET /join/{code}` — Deep-link redirect page (`boost://join/{code}` + APK fallback)
  - `GET /api/app-version` — Returns latest `versionCode`, `versionName`, and `downloadUrl`
  - `GET /api/download-apk` — Streams `/app/boost-latest.apk` (or local `BOOST-Classic-debug.apk`)
  - `POST /api/rooms` & `/ws-boost` — Room management & STOMP WebSocket endpoint

### 2. Build & Test the Android App
Requires **Android SDK Platform 35**:
```powershell
.\gradlew.bat testPlaystoreDebugUnitTest assembleSideloadRelease bundlePlaystoreRelease
```
The app uses two product flavors (`distribution` dimension):
- **`sideload`**: Includes `REQUEST_INSTALL_PACKAGES` and the in-game APK self-updater for GitHub/Render distribution.
- **`playstore`**: Excludes `REQUEST_INSTALL_PACKAGES` and disables in-game APK sideloading to comply with Google Play Store policies.

> **Important Note on Build Output Paths:**  
> `app/build.gradle.kts` sets `layout.buildDirectory` outside OneDrive to `C:/Users/vikne/AppData/Local/AndroidBuilds/BoostClassic/app`.  
> - **Sideload Release APK:** `C:\Users\vikne\AppData\Local\AndroidBuilds\BoostClassic\app\outputs\apk\sideload\release\app-sideload-release.apk`
> - **Play Store Release AAB:** `C:\Users\vikne\AppData\Local\AndroidBuilds\BoostClassic\app\outputs\bundle\playstoreRelease\app-playstore-release.aab`

### 3. Docker & Render Cloud Deployment
The root [Dockerfile](Dockerfile) builds the Spring Boot JAR and copies `BOOST-Classic-debug.apk` into `/app/boost-latest.apk`. [render.yaml](render.yaml) is configured with `autoDeploy: true` on `main`.

To test the container locally:
```powershell
docker build -t boost-backend:latest .
docker run -p 8085:8085 boost-backend:latest
```

### 4. Releasing a New Sideload Version (In-Game Update Checklist)
Whenever you ship a new sideload APK so existing users receive the in-game update prompt:
1. Increment `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Update `APP_LATEST_VERSION_CODE`, `APP_LATEST_VERSION_NAME`, and `APP_RELEASE_NOTES` defaults in `backend/src/main/java/com/boost/backend/controller/RoomRestController.java` (or set those environment variables on Render).
3. Run backend tests (`cd backend; mvn test; cd ..`) and build the sideload release APK (`.\gradlew.bat testPlaystoreDebugUnitTest assembleSideloadRelease`).
4. Copy the newly built APK into the repo root so Docker serves the new version:
   ```powershell
   Copy-Item -Path "C:\Users\vikne\AppData\Local\AndroidBuilds\BoostClassic\app\outputs\apk\sideload\release\app-sideload-release.apk" -Destination "BOOST-Classic-debug.apk" -Force
   ```
5. Commit and push to `origin main` (Render will auto-deploy).

### 5. Google Play Store Upload Guide
Follow these steps to build and upload a compliant **Android App Bundle (`.aab`)** to Google Play Console:

1. **Generate a Release Upload Keystore** (one-time setup; keep the `.jks` file and passwords private—never commit them to Git):
   ```powershell
   keytool -genkey -v -keystore boost-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias boost
   ```
2. **Create `keystore.properties`** in the project root (already ignored in `.gitignore`):
   ```properties
   storeFile=boost-upload.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=boost
   keyPassword=YOUR_KEY_PASSWORD
   ```
3. **Run Lint & Build the Signed Play Store Bundle**:
   ```powershell
   .\gradlew.bat testPlaystoreDebugUnitTest lintPlaystoreRelease bundlePlaystoreRelease
   ```
   The R8-shrunk `.aab` is generated at:
   `C:\Users\vikne\AppData\Local\AndroidBuilds\BoostClassic\app\outputs\bundle\playstoreRelease\app-playstore-release.aab`
4. **Upload to Google Play Console**:
   - Open **Google Play Console** → select your app (package `com.boost.classic`) → **Release** → **Internal testing** or **Production** → **Create new release**.
   - Upload `app-playstore-release.aab`.
   - In **App content / Data safety**, declare:
     - `RECORD_AUDIO` — used only for optional multiplayer voice chat.
     - `POST_NOTIFICATIONS` — used for daily game reminder notifications.
   - *(Optional for Direct App Links)*: After Google Play App Signing generates your **App signing key certificate SHA-256**, set `APP_SHA256_FINGERPRINT` in Render environment variables so `/.well-known/assetlinks.json` verifies Play Store installs directly.

### 6. Monetization & Google AdMob Setup Guide
Follow these steps when you are ready to apply for ads and integrate **Google AdMob** into `com.boost.classic`:

1. **Prerequisites**:
   - A Google Account (account holder must be 18+).
   - Ideally, publish the `playstore` `.aab` to Google Play first (AdMob lets you test with test IDs before publishing, but requires your app to be listed & reviewed on a supported store like Google Play before serving full live ads).
2. **Apply & Register the App in AdMob**:
   - Go to [admob.google.com](https://admob.google.com) and sign up (automatically links Google AdSense & Payments).
   - Open **Apps → Add app** → select **Android**.
   - If already on Google Play, choose **Yes** and link `com.boost.classic`; otherwise choose **No** and link the Play Store listing once published.
   - Save your **AdMob App ID** (`ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy`).
3. **Create Ad Units**:
   - In AdMob, open **Ad units → Add ad unit** and create the formats you want:
     - **Banner** (Home / Lobby screen)
     - **Interstitial** (shown between matches after the Results screen)
     - **Rewarded** (optional video ad for bonus career points / streak rewards)
   - Copy each **Ad Unit ID** (`ca-app-pub-xxxxxxxxxxxxxxxx/zzzzzzzzzz`).
4. **Integrate the Google Mobile Ads SDK**:
   - Add `com.google.android.gms:play-services-ads` to `app/build.gradle.kts` (tip: enable ads in the `playstore` flavor and keep `sideload` ad-free, or use a store-independent network like Start.io / AppLovin for sideloaded APKs).
   - Add `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="YOUR_ADMOB_APP_ID"/>` inside `<application>` in `app/src/main/AndroidManifest.xml`.
   - **Always use Google's official Test Ad Unit IDs** during development/debug builds—never tap your own live ads or AdMob will suspend the account for invalid traffic.
   - Add the **User Messaging Platform (UMP) SDK** consent prompt if serving users in the EEA/UK.
5. **Play Store & Verification Checklist**:
   - In **Google Play Console → App content → Ads**, declare **"Yes, my app contains ads"**.
   - Update the **Data safety** form to disclose Advertising ID / diagnostics collected by the Google Mobile Ads SDK.
   - Host an `app-ads.txt` file on the developer website listed in your Play Store profile so advertisers can verify ownership.
   - Link the published Play Store listing inside AdMob so your app status moves from *Getting ready* → *Ready*, then complete PIN/tax/bank verification when prompted.

---

## 🔒 Security & Anti-Cheat

- **Private Card Security**: Secret cards are **never** included in public room broadcasts (`/topic/room/{code}/public`). They are delivered strictly to the authenticated player via `/topic/room/{code}/private/{playerId}` or private API responses.
- **Server-Authoritative Validation**: The backend validates turn order, card ownership, round progression, legitimate 3-matching cards before accepting BOOST, and prevents duplicate hand stacking.
- **Reconnection Handling**: Preserves player cards and room position, allowing re-entry using session tokens.
