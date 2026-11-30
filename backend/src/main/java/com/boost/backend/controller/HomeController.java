package com.boost.backend.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class HomeController {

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
