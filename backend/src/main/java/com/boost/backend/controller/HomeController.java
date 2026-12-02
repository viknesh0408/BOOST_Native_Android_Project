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
                        <p>This room code has expired or is no longer active. Unstarted rooms expire automatically after 5 minutes. Ask the host for a new invite link!</p>
                        <a class="btn" href="/api/download-apk">📲 Download Boost App (APK)</a>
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
                        window.location.href = "boost://join/%s";
                    };
                </script>
            </head>
            <body>
                <div class="card">
                    <h1>🎮 Join Boost Room</h1>
                    <p>You're invited to play Boost Online!</p>
                    <div class="code">%s</div>
                    <a class="btn btn-primary" href="boost://join/%s">🚀 Open in Boost App</a>
                    <a class="btn btn-secondary" href="/api/download-apk">📲 Download Boost App (APK)</a>
                </div>
            </body>
            </html>
            """.formatted(safeCode, safeCode, safeCode, safeCode);
        return ResponseEntity.ok(joinHtml);
    }

    @GetMapping(value = "/.well-known/assetlinks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> assetLinks() {
        String sha256 = System.getenv().getOrDefault(
                "APP_SHA256_FINGERPRINT",
                "E0:59:BE:3B:49:DC:A2:FC:E0:CF:8A:82:6A:9D:7B:9E:26:F2:B2:91:BD:68:D3:3A:36:64:3E:2E:B0:57:8A:8F"
        );
        String json = """
            [{
              "relation": ["delegate_permission/common.handle_all_urls"],
              "target": {
                "namespace": "android_app",
                "package_name": "com.boost.classic",
                "sha256_cert_fingerprints": ["%s"]
              }
            }]
            """.formatted(sha256);
        return ResponseEntity.ok(json);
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
