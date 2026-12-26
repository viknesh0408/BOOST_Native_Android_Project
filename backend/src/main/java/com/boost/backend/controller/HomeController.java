package com.boost.backend.controller;

import com.boost.backend.service.RoomManagerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class HomeController {

    private final RoomManagerService roomManager;

    public HomeController(RoomManagerService roomManager) {
        this.roomManager = roomManager;
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String index() {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>BOOST Classic - Backend Status</title>
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                        background: #FFF4DB;
                        color: #29190F;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        min-height: 100vh;
                        margin: 0;
                        padding: 16px;
                    }
                    .card {
                        background: #FFFFFF;
                        border-radius: 16px;
                        box-shadow: 0 10px 25px rgba(41, 25, 15, 0.12);
                        padding: 32px;
                        max-width: 480px;
                        width: 100%;
                        text-align: center;
                        border: 2px solid #E7A83E;
                    }
                    .badge {
                        display: inline-block;
                        background: #E8F5E9;
                        color: #2E7D32;
                        font-weight: bold;
                        padding: 6px 16px;
                        border-radius: 20px;
                        font-size: 14px;
                        margin-bottom: 16px;
                    }
                    h1 {
                        margin: 0 0 8px 0;
                        font-size: 26px;
                        color: #57351F;
                        letter-spacing: 1px;
                    }
                    p {
                        color: #666;
                        font-size: 14px;
                        line-height: 1.5;
                        margin: 0 0 20px 0;
                    }
                    .instruction {
                        background: #FFE9B5;
                        color: #29190F;
                        padding: 14px;
                        border-radius: 10px;
                        font-size: 13px;
                        font-weight: 500;
                        margin-bottom: 20px;
                    }
                    .endpoints {
                        text-align: left;
                        background: #FAF8F5;
                        border-radius: 8px;
                        padding: 12px 16px;
                        font-size: 12px;
                        color: #555;
                    }
                    .endpoints code {
                        background: #EFEFEF;
                        padding: 2px 6px;
                        border-radius: 4px;
                        font-weight: bold;
                        color: #57351F;
                    }
                </style>
            </head>
            <body>
                <div class="card">
                    <div class="badge">● SERVER LIVE & RUNNING</div>
                    <h1>BOOST Classic Multiplayer</h1>
                    <p>Traditional Tamil Children's Card Game Backend is active and ready for online multiplayer connections.</p>
                    <div class="instruction">
                        📱 <strong>How to connect:</strong> Copy this browser's URL and paste it into the <strong>BOOST Classic</strong> Android app under <em>Online Server</em>.
                    </div>
                    <div class="endpoints">
                        <div><strong>Endpoints:</strong></div>
                        <ul style="margin: 6px 0 0 0; padding-left: 20px;">
                            <li>Health Check: <code>/api/health</code></li>
                            <li>Rooms API: <code>/api/rooms</code></li>
                            <li>WebSocket STOMP: <code>/ws-boost</code></li>
                        </ul>
                    </div>
                </div>
            </body>
            </html>
            """;
    }

    @GetMapping(value = "/join/{code}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> joinRedirect(@PathVariable String code) {
        String safeCode = code == null ? "" : code.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (!roomManager.isRoomJoinable(safeCode)) {
            String expiredHtml = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Room Expired - Boost</title>
                    <style>
                        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #FFF8E7; color: #1A0F05; display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; padding: 16px; }
                        .card { background: #FFFFFF; border-radius: 20px; border: 3px solid #1A0F05; box-shadow: 0 5px 0 #1A0F05; padding: 28px; max-width: 380px; width: 100%%; text-align: center; }
                        h1 { margin: 0 0 8px 0; font-size: 24px; color: #C62828; }
                        .code { font-size: 28px; font-weight: 900; letter-spacing: 5px; color: #757575; background: #F5F5F5; border: 2px dashed #BDBDBD; border-radius: 12px; padding: 10px; margin: 14px 0; text-decoration: line-through; }
                        .btn { display: block; text-decoration: none; font-weight: 800; padding: 14px; border-radius: 14px; border: 2.5px solid #1A0F05; margin-top: 12px; font-size: 15px; background: #5A3015; color: #FFFFFF; }
                        p { font-size: 13px; color: #555; line-height: 1.5; }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <h1>⏳ Room Link Expired</h1>
                        <div class="code">%s</div>
                        <p>This room code has expired or is no longer active. Unstarted rooms expire automatically after 10 minutes. Ask the host for a new invite link!</p>
                        <a class="btn" href="https://play.google.com/store/apps/details?id=com.yuvinatech.boost">📲 Get Boost on Google Play</a>
                    </div>
                </body>
                </html>
                """.formatted(safeCode);
            return ResponseEntity.status(HttpStatus.GONE).body(expiredHtml);
        }
        String joinHtml = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Join Boost Room %s</title>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #FFF8E7; color: #1A0F05; display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; padding: 16px; }
                    .card { background: #FFFFFF; border-radius: 20px; border: 3px solid #1A0F05; box-shadow: 0 5px 0 #1A0F05; padding: 28px; max-width: 380px; width: 100%%; text-align: center; }
                    h1 { margin: 0 0 8px 0; font-size: 26px; color: #5A3015; }
                    .code { font-size: 36px; font-weight: 900; letter-spacing: 6px; color: #1A0F05; background: #FFE8A0; border: 2px solid #1A0F05; border-radius: 12px; padding: 10px; margin: 14px 0; }
                    .btn { display: block; text-decoration: none; font-weight: 800; padding: 14px; border-radius: 14px; border: 2.5px solid #1A0F05; margin-top: 12px; font-size: 15px; }
                    .btn-primary { background: #FFCB45; color: #1A0F05; }
                    .btn-secondary { background: #5A3015; color: #FFFFFF; }
                    p { font-size: 13px; color: #555; }
                </style>
                <script>
                    window.onload = function() {
                        window.location.href = "intent://join/%s#Intent;scheme=boost;package=com.yuvinatech.boost;end";
                        setTimeout(function() {
                            window.location.href = "boost://join/%s";
                        }, 400);
                    };
                </script>
            </head>
            <body>
                <div class="card">
                    <h1>🎮 Join Boost Room</h1>
                    <p>You're invited to play Boost Online!</p>
                    <div class="code">%s</div>
                    <a class="btn btn-primary" href="intent://join/%s#Intent;scheme=boost;package=com.yuvinatech.boost;S.browser_fallback_url=https://play.google.com/store/apps/details?id=com.yuvinatech.boost;end">🚀 Open in Boost App</a>
                    <a class="btn btn-secondary" href="https://play.google.com/store/apps/details?id=com.yuvinatech.boost">📲 Get Boost on Google Play</a>
                </div>
            </body>
            </html>
            """.formatted(safeCode, safeCode, safeCode, safeCode, safeCode);
        return ResponseEntity.ok(joinHtml);
    }

    @GetMapping(value = "/app-ads.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> appAdsTxt() {
        return ResponseEntity.ok("google.com, pub-4716096601341962, DIRECT, f08c47fec0942fa0\n");
    }

    @GetMapping(value = "/googled38cfdd0adc9a9a2.html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> googleSiteVerification() {
        return ResponseEntity.ok("google-site-verification: googled38cfdd0adc9a9a2.html");
    }

    @GetMapping(value = "/.well-known/assetlinks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> assetLinks() {
        String rawFingerprints = System.getenv().getOrDefault(
                "APP_SHA256_FINGERPRINT",
                "E0:59:BE:3B:49:DC:A2:FC:E0:CF:8A:82:6A:9D:7B:9E:26:F2:B2:91:BD:68:D3:3A:36:64:3E:2E:B0:57:8A:8F"
        );
        StringBuilder fpJson = new StringBuilder();
        for (String fp : rawFingerprints.split(",")) {
            String trimmed = fp.trim();
            if (!trimmed.isEmpty()) {
                if (fpJson.length() > 0) fpJson.append(", ");
                fpJson.append("\"").append(trimmed).append("\"");
            }
        }
        String fingerprintsArray = "[" + fpJson + "]";
        String json = """
            [
              {
                "relation": ["delegate_permission/common.handle_all_urls"],
                "target": {
                  "namespace": "android_app",
                  "package_name": "com.yuvinatech.boost",
                  "sha256_cert_fingerprints": %s
                }
              },
              {
                "relation": ["delegate_permission/common.handle_all_urls"],
                "target": {
                  "namespace": "android_app",
                  "package_name": "com.boost.classic",
                  "sha256_cert_fingerprints": %s
                }
              }
            ]
            """.formatted(fingerprintsArray, fingerprintsArray);
        return ResponseEntity.ok(json);
    }

    @GetMapping(value = {"/privacy-policy", "/privacy"}, produces = MediaType.TEXT_HTML_VALUE)
    public String privacyPolicy() {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Privacy Policy - BOOST Classic</title>
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                        background: #FFF8E7;
                        color: #29190F;
                        margin: 0;
                        padding: 24px 16px;
                        line-height: 1.6;
                    }
                    .container {
                        max-width: 720px;
                        margin: 0 auto;
                        background: #FFFFFF;
                        border-radius: 20px;
                        border: 3px solid #1A0F05;
                        box-shadow: 0 6px 0 #1A0F05;
                        padding: 28px;
                    }
                    h1 {
                        margin: 0 0 6px 0;
                        font-size: 28px;
                        color: #57351F;
                    }
                    .meta {
                        font-size: 13px;
                        color: #7A5C48;
                        margin-bottom: 20px;
                        font-weight: 600;
                    }
                    h2 {
                        font-size: 17px;
                        color: #57351F;
                        margin: 22px 0 8px 0;
                        border-bottom: 2px solid #FFE8A0;
                        padding-bottom: 4px;
                    }
                    p, li {
                        font-size: 14px;
                        color: #3D281A;
                    }
                    ul {
                        padding-left: 20px;
                        margin: 8px 0;
                    }
                    .highlight {
                        background: #FFF4DB;
                        border: 1.5px solid #E7A83E;
                        border-radius: 12px;
                        padding: 12px 16px;
                        margin: 16px 0;
                        font-size: 13px;
                    }
                    a {
                        color: #8B4513;
                        font-weight: 700;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <h1>☕ Privacy Policy — BOOST Classic</h1>
                    <div class="meta">Package: com.boost.classic • Effective Date: December 6, 2026</div>

                    <div class="highlight">
                        <strong>Summary:</strong> BOOST Classic is a casual card game. We do not sell your data, run third-party ad trackers, or require account registration.
                    </div>

                    <h2>1. Information Stored Locally on Your Device</h2>
                    <p>BOOST Classic stores your gameplay preferences and progress locally on your device using Android SharedPreferences:</p>
                    <ul>
                        <li>Your chosen display name and avatar emoji</li>
                        <li>Career statistics, daily play streak, badges, and match history</li>
                        <li>Saved custom slip packs and recent online opponent display names</li>
                        <li>App settings (sound effects, haptics, language, and notification preferences)</li>
                    </ul>
                    <p>You can clear your statistics or match history anytime inside the app's Profile / Match History screens, or by uninstalling the app.</p>

                    <h2>2. Online Multiplayer Data</h2>
                    <p>When you create or join an online multiplayer room, the app sends your chosen display name and an anonymous, randomly generated client identifier (UUID) to our game server solely to manage active rooms, player turns, quick reactions, and reconnects. Room state is temporary and kept in memory only while a room is active.</p>

                    <h2>3. Microphone Permission (Optional Voice Chat)</h2>
                    <p>The <code>RECORD_AUDIO</code> permission is requested only if you choose to enable the optional in-game microphone during an online match. Live voice audio is relayed in real time to other players in your current room and is <strong>never recorded or stored</strong> on our servers.</p>

                    <h2>4. Notifications</h2>
                    <p>If you grant the <code>POST_NOTIFICATIONS</code> permission, BOOST Classic schedules optional local daily game reminders on your device. You can disable these anytime in the app's Settings screen or in your Android system settings.</p>

                    <h2>5. Third-Party Sharing &amp; Advertising</h2>
                    <p>BOOST Classic does not sell, rent, or trade personal information to third parties and does not use third-party advertising SDKs.</p>

                    <h2>6. Children's Privacy</h2>
                    <p>BOOST Classic does not knowingly collect personal information such as email addresses, phone numbers, or real-world identities from children. Display names are user-chosen nicknames.</p>

                    <h2>7. Contact Us</h2>
                    <p>If you have any questions about this Privacy Policy or data handling, contact us at <a href="mailto:viknesh0408@gmail.com">viknesh0408@gmail.com</a>.</p>
                </div>
            </body>
            </html>
            """;
    }

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> rootHealth() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("game", "BOOST Classic");
        status.put("version", "1.0.0");
        status.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(status);
    }
}
