package com.boost.backend.service;

import com.boost.backend.dto.PrivatePlayerStateDto;
import com.boost.backend.dto.PublicRoomStateDto;
import com.boost.backend.dto.VoicePacketDto;
import com.boost.backend.engine.AuthoritativeGameEngine;
import com.boost.backend.model.GameRoom;
import com.boost.backend.model.Player;
import com.boost.backend.model.RoomStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomManagerService {

    public static final long INACTIVITY_TIMEOUT_MS = 60_000L;
    public static final long ROOM_EXPIRY_MS = 5 * 60_000L;

    private final AuthoritativeGameEngine gameEngine;
    private final SimpMessagingTemplate messagingTemplate;
    private final SecureRandom random = new SecureRandom();

    private final Map<String, GameRoom> roomsByCode = new ConcurrentHashMap<>();
    private final Map<String, GameRoom> roomsById = new ConcurrentHashMap<>();
    private final Map<String, PlayerSessionInfo> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> wsSessionToToken = new ConcurrentHashMap<>();
    private final Map<String, String> playerTokenToWsSession = new ConcurrentHashMap<>();

    public static class PlayerSessionInfo {
        public final String roomCode;
        public final String playerId;
        public final String sessionToken;

        public PlayerSessionInfo(String roomCode, String playerId, String sessionToken) {
            this.roomCode = roomCode;
            this.playerId = playerId;
            this.sessionToken = sessionToken;
        }
    }

    public RoomManagerService(AuthoritativeGameEngine gameEngine, SimpMessagingTemplate messagingTemplate) {
        this.gameEngine = gameEngine;
        this.messagingTemplate = messagingTemplate;
    }

    public synchronized GameRoom createRoom(String hostDisplayName, List<String> customActors) {
        return createRoom(hostDisplayName, customActors, null);
    }

    public synchronized GameRoom createRoom(String hostDisplayName, List<String> customActors, String clientId) {
        String roomCode;
        do {
            roomCode = generateRoomCode();
        } while (roomsByCode.containsKey(roomCode));

        String roomId = UUID.randomUUID().toString();
        String hostId = "player_" + UUID.randomUUID().toString().substring(0, 8);
        String sessionToken = UUID.randomUUID().toString();

        GameRoom room = new GameRoom(roomId, roomCode, hostId);
        Player host = new Player(hostId, hostDisplayName.isBlank() ? "Host Player" : hostDisplayName.trim(), sessionToken, 0);
        host.setClientId(clientId);
        host.setReady(true);
        room.addPlayer(host);

        roomsByCode.put(roomCode, room);
        roomsById.put(roomId, room);
        sessions.put(sessionToken, new PlayerSessionInfo(roomCode, hostId, sessionToken));

        return room;
    }

    public synchronized Player joinRoom(String roomCode, String displayName) {
        return joinRoom(roomCode, displayName, null);
    }

    public synchronized Player joinRoom(String roomCode, String displayName, String clientId) {
        GameRoom room = getRoom(roomCode);

        // Idempotent rejoin: if the same client already holds a seat in this room, return it
        if (clientId != null && !clientId.isBlank()) {
            Optional<Player> existing = room.findByClientId(clientId);
            if (existing.isPresent()) {
                Player existingPlayer = existing.get();
                existingPlayer.setConnected(true);
                existingPlayer.touchActivity();
                broadcastPublicState(room);
                return existingPlayer;
            }
        }

        if (room.getStatus() != RoomStatus.WAITING && room.getStatus() != RoomStatus.READY) {
            throw new IllegalStateException("Room " + roomCode + " is already in progress.");
        }

        if (room.getPlayers().size() >= room.getMaxPlayers()) {
            throw new IllegalStateException("Room " + roomCode + " is full (max 10 players).");
        }

        String playerId = "player_" + UUID.randomUUID().toString().substring(0, 8);
        String sessionToken = UUID.randomUUID().toString();
        Player player = new Player(playerId, displayName.isBlank() ? "Player" : displayName.trim(), sessionToken, room.getPlayers().size());
        player.setClientId(clientId);

        room.addPlayer(player);
        sessions.put(sessionToken, new PlayerSessionInfo(roomCode, playerId, sessionToken));

        broadcastPublicState(room);
        return player;
    }

    public synchronized void setReady(String roomCode, String sessionToken, boolean isReady) {
        GameRoom room = getRoom(roomCode);
        Player player = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));

        player.touchActivity();
        player.setReady(isReady);
        if (room.areAllPlayersReady()) {
            room.setStatus(RoomStatus.READY);
        } else {
            room.setStatus(RoomStatus.WAITING);
        }

        broadcastPublicState(room);
    }

    public synchronized void startMatch(String roomCode, String sessionToken, List<String> customActors) {
        GameRoom room = getRoom(roomCode);
        Player player = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));

        if (!player.getId().equals(room.getHostPlayerId())) {
            throw new SecurityException("Only the host can start the match.");
        }

        player.touchActivity();
        gameEngine.startMatch(room, customActors);

        // Broadcast public state
        broadcastPublicState(room);

        // Send private secret cards to each authenticated player individually!
        for (Player p : room.getPlayers()) {
            sendPrivateState(roomCode, p);
        }
    }

    public synchronized void passCard(String roomCode, String sessionToken, String cardId) {
        passCard(roomCode, sessionToken, cardId, false);
    }

    public synchronized void passCard(String roomCode, String sessionToken, String cardId, boolean passBoostToken) {
        GameRoom room = getRoom(roomCode);
        Player player = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));

        player.touchActivity();
        gameEngine.passCard(room, player.getId(), cardId, passBoostToken);

        broadcastPublicState(room);

        // Update private cards for the passing player and the receiving player
        for (Player p : room.getPlayers()) {
            sendPrivateState(roomCode, p);
        }
    }

    public synchronized void declareBoost(String roomCode, String sessionToken) {
        GameRoom room = getRoom(roomCode);
        Player player = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));

        player.touchActivity();
        gameEngine.declareBoost(room, player.getId());

        broadcastPublicState(room);
    }

    public synchronized void submitHandStack(String roomCode, String sessionToken) {
        GameRoom room = getRoom(roomCode);
        Player player = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));

        player.touchActivity();
        gameEngine.submitHandStack(room, player.getId());

        broadcastPublicState(room);
    }

    /**
     * Relays low-latency voice packets to all players in the room.
     * Intentionally non-synchronized so audio frames never block card-passing operations.
     */
    public void relayVoicePacket(String roomCode, VoicePacketDto incoming) {
        if (incoming == null || incoming.getSessionToken() == null || incoming.getAudioBase64() == null) {
            return;
        }
        String normalizedCode = roomCode.trim().toUpperCase();
        GameRoom room = roomsByCode.get(normalizedCode);
        if (room == null) return;

        Player sender = room.findBySessionToken(incoming.getSessionToken()).orElse(null);
        if (sender == null) return;

        // Guard against oversized payloads (max ~32KB base64 per audio frame)
        if (incoming.getAudioBase64().length() > 32768) return;

        VoicePacketDto outgoing = new VoicePacketDto(
                sender.getId(),
                sender.getDisplayName(),
                incoming.getAudioBase64(),
                System.currentTimeMillis()
        );
        messagingTemplate.convertAndSend("/topic/room/" + room.getRoomCode() + "/voice", outgoing);
    }

    public synchronized Player reconnect(String sessionToken) {
        PlayerSessionInfo info = sessions.get(sessionToken);
        if (info == null) {
            throw new SecurityException("Session expired or invalid.");
        }

        GameRoom room = roomsByCode.get(info.roomCode);
        if (room == null) {
            throw new IllegalStateException("Room no longer exists.");
        }

        Player player = room.findById(info.playerId)
                .orElseThrow(() -> new IllegalStateException("Player not in room."));

        player.setConnected(true);
        player.touchActivity();
        broadcastPublicState(room);
        sendPrivateState(info.roomCode, player);

        return player;
    }

    public void registerWebSocketSession(String wsSessionId, String sessionToken) {
        if (wsSessionId == null || sessionToken == null || sessionToken.isBlank()) return;
        wsSessionToToken.put(wsSessionId, sessionToken);
        playerTokenToWsSession.put(sessionToken, wsSessionId);
    }

    public synchronized void handleWebSocketDisconnect(String wsSessionId) {
        if (wsSessionId == null) return;
        String sessionToken = wsSessionToToken.remove(wsSessionId);
        if (sessionToken == null) return;
        if (wsSessionId.equals(playerTokenToWsSession.get(sessionToken))) {
            playerTokenToWsSession.remove(sessionToken);
            removePlayerBySessionToken(sessionToken);
        }
    }

    public synchronized void heartbeat(String roomCode, String sessionToken) {
        if (roomCode == null || sessionToken == null) return;
        GameRoom room = roomsByCode.get(roomCode.toUpperCase());
        if (room == null) return;
        room.findBySessionToken(sessionToken).ifPresent(Player::touchActivity);
    }

    public synchronized boolean leaveRoom(String roomCode, String sessionToken) {
        if (roomCode == null || sessionToken == null) return false;
        GameRoom room = roomsByCode.get(roomCode.toUpperCase());
        if (room == null) return false;
        Optional<Player> playerOpt = room.findBySessionToken(sessionToken);
        if (playerOpt.isEmpty()) return false;
        kickPlayerFromRoom(room, playerOpt.get());
        return true;
    }

    public synchronized boolean removePlayerBySessionToken(String sessionToken) {
        if (sessionToken == null) return false;
        PlayerSessionInfo info = sessions.get(sessionToken);
        if (info == null) return false;
        GameRoom room = roomsByCode.get(info.roomCode);
        if (room == null) {
            sessions.remove(sessionToken);
            return false;
        }
        Optional<Player> playerOpt = room.findById(info.playerId);
        if (playerOpt.isEmpty()) {
            sessions.remove(sessionToken);
            return false;
        }
        kickPlayerFromRoom(room, playerOpt.get());
        return true;
    }

    @Scheduled(fixedRate = 5000)
    public synchronized void evictInactivePlayers() {
        evictInactivePlayersNow(System.currentTimeMillis());
    }

    public synchronized void evictInactivePlayersNow(long nowMillis) {
        for (GameRoom room : new ArrayList<>(roomsByCode.values())) {
            if (isRoomExpired(room, nowMillis)) {
                expireRoom(room);
                continue;
            }
            List<Player> toKick = new ArrayList<>();
            List<Player> players = room.getPlayers();
            for (Player p : players) {
                if (nowMillis - p.getLastActiveAt() >= INACTIVITY_TIMEOUT_MS) {
                    toKick.add(p);
                }
            }
            if (room.getStatus() == RoomStatus.PLAYING && !players.isEmpty()
                    && (nowMillis - room.getTurnStartedAt() >= INACTIVITY_TIMEOUT_MS)) {
                int idx = room.getCurrentTurnPlayerIndex();
                if (idx >= 0 && idx < players.size()) {
                    Player turnPlayer = players.get(idx);
                    if (!toKick.contains(turnPlayer)) {
                        toKick.add(turnPlayer);
                    }
                }
            }
            if (toKick.isEmpty()) continue;

            for (Player p : toKick) {
                removePlayerRecord(room, p);
            }
            finalizeRoomAfterRemovals(room);
        }
    }

    private void kickPlayerFromRoom(GameRoom room, Player player) {
        removePlayerRecord(room, player);
        finalizeRoomAfterRemovals(room);
    }

    private void removePlayerRecord(GameRoom room, Player player) {
        room.removePlayer(player.getId());
        sessions.remove(player.getSessionToken());
        String wsId = playerTokenToWsSession.remove(player.getSessionToken());
        if (wsId != null) {
            wsSessionToToken.remove(wsId);
        }
    }

    private void finalizeRoomAfterRemovals(GameRoom room) {
        if (room.getPlayers().isEmpty()) {
            roomsByCode.remove(room.getRoomCode());
            roomsById.remove(room.getId());
        } else {
            broadcastPublicState(room);
        }
    }

    public boolean isRoomExpired(GameRoom room, long nowMillis) {
        RoomStatus status = room.getStatus();
        boolean notStarted = (status == RoomStatus.WAITING || status == RoomStatus.READY);
        return notStarted && (nowMillis - room.getCreatedAt().toEpochMilli() >= ROOM_EXPIRY_MS);
    }

    public synchronized boolean isRoomJoinable(String roomCode) {
        if (roomCode == null || roomCode.isBlank()) return false;
        GameRoom room = roomsByCode.get(roomCode.trim().toUpperCase());
        if (room == null) return false;
        if (isRoomExpired(room, System.currentTimeMillis())) {
            expireRoom(room);
            return false;
        }
        RoomStatus status = room.getStatus();
        return status == RoomStatus.WAITING || status == RoomStatus.READY;
    }

    private void expireRoom(GameRoom room) {
        for (Player p : room.getPlayers()) {
            removePlayerRecord(room, p);
        }
        broadcastPublicState(room);
        roomsByCode.remove(room.getRoomCode());
        roomsById.remove(room.getId());
    }

    public synchronized GameRoom getRoom(String roomCode) {
        GameRoom room = roomsByCode.get(roomCode.toUpperCase());
        if (room == null) {
            throw new NoSuchElementException("Room " + roomCode + " not found.");
        }
        if (isRoomExpired(room, System.currentTimeMillis())) {
            expireRoom(room);
            throw new NoSuchElementException("Room " + roomCode + " has expired.");
        }
        return room;
    }

    public void broadcastPublicState(GameRoom room) {
        PublicRoomStateDto dto = PublicRoomStateDto.fromRoom(room);
        messagingTemplate.convertAndSend("/topic/room/" + room.getRoomCode() + "/public", dto);
    }

    public void sendPrivateState(String roomCode, Player player) {
        PrivatePlayerStateDto privateDto = PrivatePlayerStateDto.fromCards(
                player.getId(),
                player.getCards(),
                player.hasThreeMatchingCards(),
                player.getWinningActorName()
        );
        messagingTemplate.convertAndSend("/topic/room/" + roomCode + "/private/" + player.getId(), privateDto);
    }

    private String generateRoomCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // Removed ambiguous characters O, 0, 1, I
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
