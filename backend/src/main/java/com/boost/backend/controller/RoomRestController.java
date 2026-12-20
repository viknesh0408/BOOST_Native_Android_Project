package com.boost.backend.controller;

import com.boost.backend.dto.*;
import com.boost.backend.model.GameRoom;
import com.boost.backend.model.Player;
import com.boost.backend.service.RoomManagerService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class RoomRestController {

    private final RoomManagerService roomManager;

    public RoomRestController(RoomManagerService roomManager) {
        this.roomManager = roomManager;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("game", "Boost");
        status.put("version", "1.1");
        status.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(status);
    }

    @GetMapping("/app-version")
    public ResponseEntity<Map<String, Object>> appVersion() {
        int latestCode = Integer.parseInt(System.getenv().getOrDefault("APP_LATEST_VERSION_CODE", "36"));
        String latestName = System.getenv().getOrDefault("APP_LATEST_VERSION_NAME", "1.35");
        String downloadUrl = System.getenv().getOrDefault(
                "APP_DOWNLOAD_URL",
                "https://boost-native-android-project.onrender.com/api/download-apk");
        String releaseNotes = System.getenv().getOrDefault(
                "APP_RELEASE_NOTES",
                "• Improved Rejoin Room banner contrast & visibility\n• Added Classic Cartoon Instagram Creator card (@ig_vickyftw) in Settings");
        boolean forceUpdate = Boolean.parseBoolean(System.getenv().getOrDefault("APP_FORCE_UPDATE", "false"));

        Map<String, Object> info = new HashMap<>();
        info.put("latestVersionCode", latestCode);
        info.put("latestVersionName", latestName);
        info.put("downloadUrl", downloadUrl);
        info.put("releaseNotes", releaseNotes);
        info.put("forceUpdate", forceUpdate);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/download-apk")
    public ResponseEntity<Resource> downloadApk() {
        File apk = new File("/app/boost-latest.apk");
        if (!apk.exists()) {
            apk = new File("BOOST-Classic-debug.apk");
        }
        if (!apk.exists()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(apk);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Boost-latest.apk\"")
                .contentType(MediaType.parseMediaType("application/vnd.android.package-archive"))
                .contentLength(apk.length())
                .body(resource);
    }

    @PostMapping("/rooms")
    public ResponseEntity<CreateRoomResponse> createRoom(@RequestBody(required = false) CreateRoomRequest request) {
        String name = (request != null && request.getDisplayName() != null) ? request.getDisplayName() : "Host";
        List<String> actors = (request != null) ? request.getCustomActors() : null;
        String clientId = (request != null) ? request.getClientId() : null;
        boolean isPublic = request != null && request.isPublic();
        String roomName = (request != null) ? request.getRoomName() : null;
        int totalMatches = (request != null && request.getTotalMatches() > 0) ? request.getTotalMatches() : 5;
        GameRoom room = roomManager.createRoom(name, actors, clientId, isPublic, roomName, totalMatches);
        Player host = room.getPlayers().get(0);

        return ResponseEntity.ok(new CreateRoomResponse(
                room.getId(),
                room.getRoomCode(),
                host.getId(),
                host.getSessionToken()));
    }

    @GetMapping("/rooms/public")
    public ResponseEntity<List<PublicRoomSummaryDto>> listPublicRooms() {
        return ResponseEntity.ok(roomManager.listPublicRooms());
    }

    @PostMapping("/rooms/quick-match")
    public ResponseEntity<JoinRoomResponse> quickMatch(@RequestBody(required = false) JoinRoomRequest request) {
        String displayName = (request != null && request.getDisplayName() != null) ? request.getDisplayName() : "Player";
        String clientId = (request != null) ? request.getClientId() : null;
        Player player = roomManager.joinQuickMatch(displayName, clientId);
        String roomCode = roomManager.getRoomCodeForToken(player.getSessionToken());
        GameRoom room = roomManager.getRoom(roomCode);

        return ResponseEntity.ok(new JoinRoomResponse(
                room.getId(),
                room.getRoomCode(),
                player.getId(),
                player.getSessionToken(),
                player.getSeatPosition()));
    }

    @PostMapping("/rooms/join")
    public ResponseEntity<JoinRoomResponse> joinRoom(@RequestBody JoinRoomRequest request) {
        if (request == null || request.getRoomCode() == null) {
            return ResponseEntity.badRequest().build();
        }
        Player player = roomManager.joinRoom(request.getRoomCode(), request.getDisplayName(), request.getClientId());
        GameRoom room = roomManager.getRoom(request.getRoomCode());

        return ResponseEntity.ok(new JoinRoomResponse(
                room.getId(),
                room.getRoomCode(),
                player.getId(),
                player.getSessionToken(),
                player.getSeatPosition()));
    }

    @GetMapping("/rooms/{code}")
    public ResponseEntity<PublicRoomStateDto> getRoomStatus(@PathVariable String code) {
        GameRoom room = roomManager.getRoom(code);
        return ResponseEntity.ok(PublicRoomStateDto.fromRoom(room));
    }

    @PostMapping("/rooms/{code}/ready")
    public ResponseEntity<Map<String, Object>> toggleReady(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken,
            @RequestParam(defaultValue = "true") boolean ready) {
        roomManager.setReady(code, sessionToken, ready);
        return ResponseEntity.ok(Map.of("status", "success", "isReady", ready));
    }

    @PostMapping("/rooms/{code}/start")
    public ResponseEntity<Map<String, Object>> startMatch(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken,
            @RequestBody(required = false) List<String> customActors) {
        roomManager.startMatch(code, sessionToken, customActors);
        return ResponseEntity.ok(Map.of("status", "started"));
    }

    @PostMapping("/rooms/{code}/next-match")
    public ResponseEntity<Map<String, Object>> nextMatch(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken) {
        roomManager.startNextMatch(code, sessionToken);
        return ResponseEntity.ok(Map.of("status", "started"));
    }

    @PostMapping("/rooms/{code}/add-bot")
    public ResponseEntity<Map<String, Object>> addBot(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken) {
        Player bot = roomManager.addBot(code, sessionToken);
        return ResponseEntity.ok(Map.of("status", "added", "botId", bot.getId(), "displayName", bot.getDisplayName()));
    }

    @PostMapping("/rooms/{code}/remove-bot")
    public ResponseEntity<Map<String, Object>> removeBot(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken,
            @RequestParam String botId) {
        roomManager.removeBot(code, sessionToken, botId);
        return ResponseEntity.ok(Map.of("status", "removed"));
    }

    @PostMapping("/rooms/{code}/kick")
    public ResponseEntity<Map<String, Object>> kickPlayer(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken,
            @RequestParam String playerId) {
        roomManager.kickPlayerByHost(code, sessionToken, playerId);
        return ResponseEntity.ok(Map.of("status", "kicked"));
    }

    @PostMapping("/rooms/{code}/leave")
    public ResponseEntity<Map<String, Object>> leaveRoom(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken) {
        roomManager.leaveRoom(code, sessionToken);
        return ResponseEntity.ok(Map.of("status", "left"));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Room not found or expired"));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Invalid room state"));
    }
}
