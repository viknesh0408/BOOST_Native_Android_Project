package com.boost.backend.controller;

import com.boost.backend.dto.*;
import com.boost.backend.model.GameRoom;
import com.boost.backend.model.Player;
import com.boost.backend.service.RoomManagerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        status.put("game", "BOOST Classic");
        status.put("version", "1.0");
        status.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(status);
    }

    @PostMapping("/rooms")
    public ResponseEntity<CreateRoomResponse> createRoom(@RequestBody(required = false) CreateRoomRequest request) {
        String name = (request != null && request.getDisplayName() != null) ? request.getDisplayName() : "Host";
        List<String> actors = (request != null) ? request.getCustomActors() : null;
        GameRoom room = roomManager.createRoom(name, actors);
        Player host = room.getPlayers().get(0);

        return ResponseEntity.ok(new CreateRoomResponse(
                room.getId(),
                room.getRoomCode(),
                host.getId(),
                host.getSessionToken()
        ));
    }

    @PostMapping("/rooms/join")
    public ResponseEntity<JoinRoomResponse> joinRoom(@RequestBody JoinRoomRequest request) {
        if (request == null || request.getRoomCode() == null) {
            return ResponseEntity.badRequest().build();
        }
        Player player = roomManager.joinRoom(request.getRoomCode(), request.getDisplayName());
        GameRoom room = roomManager.getRoom(request.getRoomCode());

        return ResponseEntity.ok(new JoinRoomResponse(
                room.getId(),
                room.getRoomCode(),
                player.getId(),
                player.getSessionToken(),
                player.getSeatPosition()
        ));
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
            @RequestParam(defaultValue = "true") boolean ready
    ) {
        roomManager.setReady(code, sessionToken, ready);
        return ResponseEntity.ok(Map.of("status", "success", "isReady", ready));
    }

    @PostMapping("/rooms/{code}/start")
    public ResponseEntity<Map<String, Object>> startMatch(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken,
            @RequestBody(required = false) List<String> customActors
    ) {
        roomManager.startMatch(code, sessionToken, customActors);
        return ResponseEntity.ok(Map.of("status", "started"));
    }

    @PostMapping("/rooms/{code}/leave")
    public ResponseEntity<Map<String, Object>> leaveRoom(
            @PathVariable String code,
            @RequestHeader("X-Session-Token") String sessionToken
    ) {
        GameRoom room = roomManager.getRoom(code);
        room.findBySessionToken(sessionToken).ifPresent(p -> {
            room.removePlayer(p.getId());
            roomManager.broadcastPublicState(room);
        });
        return ResponseEntity.ok(Map.of("status", "left"));
    }

    @PostMapping("/players/reconnect")
    public ResponseEntity<Map<String, Object>> reconnect(@RequestHeader("X-Session-Token") String sessionToken) {
        Player player = roomManager.reconnect(sessionToken);
        return ResponseEntity.ok(Map.of(
                "status", "reconnected",
                "playerId", player.getId(),
                "displayName", player.getDisplayName()
        ));
    }

    @GetMapping("/matches/history")
    public ResponseEntity<List<Map<String, Object>>> getMatchHistory() {
        return ResponseEntity.ok(List.of());
    }
}
