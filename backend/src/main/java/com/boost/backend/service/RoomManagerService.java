package com.boost.backend.service;

import com.boost.backend.dto.PrivatePlayerStateDto;
import com.boost.backend.dto.PublicRoomStateDto;
import com.boost.backend.dto.PublicRoomSummaryDto;
import com.boost.backend.dto.QuickReactionDto;
import com.boost.backend.dto.VoicePacketDto;
import com.boost.backend.engine.AuthoritativeGameEngine;
import com.boost.backend.model.Card;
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
    public static final long ROOM_EXPIRY_MS = 10 * 60_000L;
    public static final int QUICK_MATCH_TARGET_PLAYERS = 5;
    public static final long QUICK_MATCH_WAIT_MS = 15_000L;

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
        return createRoom(hostDisplayName, customActors, clientId, false);
    }

    public synchronized GameRoom createRoom(String hostDisplayName, List<String> customActors, String clientId, boolean isPublic) {
        return createRoom(hostDisplayName, customActors, clientId, isPublic, null);
    }

    public synchronized GameRoom createRoom(String hostDisplayName, List<String> customActors, String clientId, boolean isPublic, String roomName) {
        return createRoom(hostDisplayName, customActors, clientId, isPublic, roomName, 5);
    }

    public synchronized GameRoom createRoom(String hostDisplayName, List<String> customActors, String clientId, boolean isPublic, String roomName, int totalMatches) {
        String roomCode;
        do {
            roomCode = generateRoomCode();
        } while (roomsByCode.containsKey(roomCode));

        String roomId = UUID.randomUUID().toString();
        String hostId = "player_" + UUID.randomUUID().toString().substring(0, 8);
        String sessionToken = UUID.randomUUID().toString();
        String safeHost = hostDisplayName.isBlank() ? "Host Player" : hostDisplayName.trim();
        String safeRoomName = (roomName != null && !roomName.isBlank()) ? roomName.trim() : (safeHost + "'s Room");

        GameRoom room = new GameRoom(roomId, roomCode, hostId);
        room.setPublic(isPublic);
        room.setRoomName(safeRoomName);
        room.setTotalMatches(totalMatches > 0 ? totalMatches : 5);
        room.setCustomActors(customActors);
        Player host = new Player(hostId, safeHost, sessionToken, 0);
        host.setClientId(clientId);
        host.setReady(true);
        room.addPlayer(host);

        roomsByCode.put(roomCode, room);
        roomsById.put(roomId, room);
        sessions.put(sessionToken, new PlayerSessionInfo(roomCode, hostId, sessionToken));

        return room;
    }

    public synchronized Player joinQuickMatch(String displayName, String clientId) {
        String safeName = (displayName == null || displayName.isBlank()) ? "Player" : displayName.trim();
        // 1. Check if this client is already in an active waiting Quick Match room
        if (clientId != null && !clientId.isBlank()) {
            for (GameRoom room : roomsByCode.values()) {
                if (room.isQuickMatch()
                        && (room.getStatus() == RoomStatus.WAITING || room.getStatus() == RoomStatus.READY)) {
                    Optional<Player> existing = room.findByClientId(clientId);
                    if (existing.isPresent()) {
                        Player p = existing.get();
                        p.setConnected(true);
                        p.touchActivity();
                        broadcastPublicState(room);
                        return p;
                    }
                }
            }
        }

        // 2. Find an open 5-player Quick Match room that still has seats
        GameRoom openQuickRoom = null;
        for (GameRoom room : roomsByCode.values()) {
            if (room.isQuickMatch()
                    && (room.getStatus() == RoomStatus.WAITING || room.getStatus() == RoomStatus.READY)
                    && room.getPlayers().size() < room.getTargetPlayers()) {
                openQuickRoom = room;
                break;
            }
        }

        if (openQuickRoom != null) {
            String playerId = "player_" + UUID.randomUUID().toString().substring(0, 8);
            String sessionToken = UUID.randomUUID().toString();
            Player player = new Player(playerId, safeName, sessionToken, openQuickRoom.getPlayers().size());
            player.setClientId(clientId);
            player.setReady(true);
            openQuickRoom.addPlayer(player);
            sessions.put(sessionToken, new PlayerSessionInfo(openQuickRoom.getRoomCode(), playerId, sessionToken));

            long now = System.currentTimeMillis();
            long remainingMs = openQuickRoom.getQuickMatchDeadlineAt() - now;
            if (openQuickRoom.getPlayers().size() >= openQuickRoom.getTargetPlayers()) {
                startQuickMatchRoom(openQuickRoom);
            } else {
                // Ensure a newly joined player never gets an almost-expired countdown
                if (openQuickRoom.getPlayers().size() == 1) {
                    openQuickRoom.setQuickMatchDeadlineAt(now + QUICK_MATCH_WAIT_MS);
                } else if (remainingMs < 6_000L) {
                    openQuickRoom.setQuickMatchDeadlineAt(now + 8_000L);
                }
                broadcastPublicState(openQuickRoom);
            }
            return player;
        }

        // 3. Otherwise open a fresh 5-player Quick Match room with a 15s matchmaking window
        String roomCode;
        do {
            roomCode = generateRoomCode();
        } while (roomsByCode.containsKey(roomCode));

        String roomId = UUID.randomUUID().toString();
        String hostId = "player_" + UUID.randomUUID().toString().substring(0, 8);
        String sessionToken = UUID.randomUUID().toString();

        GameRoom room = new GameRoom(roomId, roomCode, hostId);
        room.setQuickMatch(true);
        room.setPublic(false);
        room.setTargetPlayers(QUICK_MATCH_TARGET_PLAYERS);
        room.setQuickMatchDeadlineAt(System.currentTimeMillis() + QUICK_MATCH_WAIT_MS);
        room.setRoomName("Quick Match (5P)");
        room.setTotalMatches(5);

        Player firstPlayer = new Player(hostId, safeName, sessionToken, 0);
        firstPlayer.setClientId(clientId);
        firstPlayer.setReady(true);
        room.addPlayer(firstPlayer);

        roomsByCode.put(roomCode, room);
        roomsById.put(roomId, room);
        sessions.put(sessionToken, new PlayerSessionInfo(roomCode, hostId, sessionToken));

        return firstPlayer;
    }

    public synchronized String getRoomCodeForToken(String sessionToken) {
        PlayerSessionInfo info = sessions.get(sessionToken);
        return info != null ? info.roomCode : null;
    }

    private void startQuickMatchRoom(GameRoom room) {
        while (room.getPlayers().size() < room.getTargetPlayers()) {
            addBotInternal(room);
        }
        gameEngine.startMatch(room, room.getCustomActors());
        broadcastPublicState(room);
        for (Player p : room.getPlayers()) {
            sendPrivateState(room.getRoomCode(), p);
        }
    }

    private Player addBotInternal(GameRoom room) {
        String[] botNames = room.isQuickMatch()
                ? new String[]{"Karthik", "Priya", "Arjun", "Divya", "Vikram", "Sneha", "Rohan", "Ananya", "Surya"}
                : new String[]{"Bot Rajini", "Bot Vijay", "Bot Ajith", "Bot Kamal", "Bot Suriya", "Bot Vikram", "Bot Dhanush", "Bot Karthi", "Bot Sethu"};
        Set<String> usedNames = new HashSet<>();
        for (Player existing : room.getPlayers()) {
            usedNames.add(existing.getDisplayName().toLowerCase(Locale.ROOT));
        }
        int botIndex = (int) room.getPlayers().stream().filter(Player::isBot).count();
        String botName = botNames[botIndex % botNames.length];
        for (String candidate : botNames) {
            if (!usedNames.contains(candidate.toLowerCase(Locale.ROOT))) {
                botName = candidate;
                break;
            }
        }
        String botId = "bot_" + UUID.randomUUID().toString().substring(0, 8);
        String botToken = "bot_tok_" + UUID.randomUUID().toString();

        Player bot = new Player(botId, botName, botToken, room.getPlayers().size());
        bot.setBot(true);
        bot.setReady(true);
        room.addPlayer(bot);
        return bot;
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
                if (room.getStatus() != RoomStatus.WAITING && room.getStatus() != RoomStatus.READY) {
                    sendPrivateState(room.getRoomCode(), existingPlayer);
                }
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
        List<String> actorsToUse = (customActors != null && !customActors.isEmpty()) ? customActors : room.getCustomActors();
        gameEngine.startMatch(room, actorsToUse);

        // Broadcast public state
        broadcastPublicState(room);

        // Send private secret cards to each authenticated player individually!
        for (Player p : room.getPlayers()) {
            sendPrivateState(roomCode, p);
        }
    }

    public synchronized void startNextMatch(String roomCode, String sessionToken) {
        GameRoom room = getRoom(roomCode);
        Player player = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));

        if (!player.getId().equals(room.getHostPlayerId())) {
            throw new SecurityException("Only the host can start the next match.");
        }
        if (room.getStatus() != RoomStatus.COMPLETED) {
            throw new IllegalStateException("Current match is not completed yet.");
        }
        player.touchActivity();
        if (room.getMatchNumber() >= room.getTotalMatches()) {
            // Allow continuing with the same players by starting a fresh series
            room.setMatchNumber(1);
            for (Player p : room.getPlayers()) {
                p.setTotalScore(0);
            }
        } else {
            room.setMatchNumber(room.getMatchNumber() + 1);
        }
        gameEngine.startMatch(room, room.getCustomActors());
        broadcastPublicState(room);
        for (Player p : room.getPlayers()) {
            sendPrivateState(roomCode, p);
        }
    }

    public synchronized Player addBot(String roomCode, String sessionToken) {
        GameRoom room = getRoom(roomCode);
        Player requester = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));
        if (!requester.getId().equals(room.getHostPlayerId())) {
            throw new SecurityException("Only the host can add bots.");
        }
        if (room.isQuickMatch()) {
            throw new IllegalStateException("Bots are added automatically in Quick Match.");
        }
        if (room.getStatus() != RoomStatus.WAITING && room.getStatus() != RoomStatus.READY) {
            throw new IllegalStateException("Cannot add bots while match is in progress.");
        }
        if (room.getPlayers().size() >= room.getMaxPlayers()) {
            throw new IllegalStateException("Room is full (max 10 players).");
        }
        requester.touchActivity();

        Player bot = addBotInternal(room);
        if (room.areAllPlayersReady()) {
            room.setStatus(RoomStatus.READY);
        }
        broadcastPublicState(room);
        return bot;
    }

    public synchronized void removeBot(String roomCode, String sessionToken, String botId) {
        GameRoom room = getRoom(roomCode);
        Player requester = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));
        if (!requester.getId().equals(room.getHostPlayerId())) {
            throw new SecurityException("Only the host can remove bots.");
        }
        if (room.getStatus() != RoomStatus.WAITING && room.getStatus() != RoomStatus.READY) {
            throw new IllegalStateException("Cannot remove bots while match is in progress.");
        }
        requester.touchActivity();
        room.findById(botId).filter(Player::isBot).ifPresent(bot -> {
            room.removePlayer(bot.getId());
            if (room.areAllPlayersReady()) {
                room.setStatus(RoomStatus.READY);
            } else {
                room.setStatus(RoomStatus.WAITING);
            }
            broadcastPublicState(room);
        });
    }

    public synchronized void kickPlayerByHost(String roomCode, String sessionToken, String targetPlayerId) {
        GameRoom room = getRoom(roomCode);
        Player requester = room.findBySessionToken(sessionToken)
                .orElseThrow(() -> new SecurityException("Invalid session token"));
        if (!requester.getId().equals(room.getHostPlayerId())) {
            throw new SecurityException("Only the host can kick players.");
        }
        if (room.getStatus() != RoomStatus.WAITING && room.getStatus() != RoomStatus.READY) {
            throw new IllegalStateException("Cannot kick players while match is in progress.");
        }
        if (requester.getId().equals(targetPlayerId)) {
            throw new IllegalArgumentException("Host cannot kick themselves.");
        }
        requester.touchActivity();
        room.findById(targetPlayerId).ifPresent(target -> {
            removePlayerRecord(room, target);
            if (room.areAllPlayersReady()) {
                room.setStatus(RoomStatus.READY);
            } else {
                room.setStatus(RoomStatus.WAITING);
            }
            broadcastPublicState(room);
        });
    }

    public synchronized List<PublicRoomSummaryDto> listPublicRooms() {
        long now = System.currentTimeMillis();
        List<PublicRoomSummaryDto> result = new ArrayList<>();
        for (GameRoom room : new ArrayList<>(roomsByCode.values())) {
            if (isRoomExpired(room, now)) {
                expireRoom(room);
                continue;
            }
            if (room.isPublic()
                    && !room.isQuickMatch()
                    && (room.getStatus() == RoomStatus.WAITING || room.getStatus() == RoomStatus.READY)
                    && room.getPlayers().size() < room.getMaxPlayers()) {
                String hostName = room.findById(room.getHostPlayerId())
                        .map(Player::getDisplayName)
                        .orElse("Host");
                result.add(new PublicRoomSummaryDto(
                        room.getRoomCode(),
                        room.getRoomName(),
                        hostName,
                        room.getPlayers().size(),
                        room.getMaxPlayers()
                ));
            }
        }
        return result;
    }

    public void relayReaction(String roomCode, QuickReactionDto incoming) {
        if (incoming == null || incoming.getSessionToken() == null || incoming.getEmoji() == null) return;
        GameRoom room = roomsByCode.get(roomCode.trim().toUpperCase());
        if (room == null) return;
        Player sender = room.findBySessionToken(incoming.getSessionToken()).orElse(null);
        if (sender == null) return;
        sender.touchActivity();

        QuickReactionDto outgoing = new QuickReactionDto(
                sender.getId(),
                sender.getDisplayName(),
                incoming.getEmoji(),
                incoming.getLabel(),
                System.currentTimeMillis()
        );
        messagingTemplate.convertAndSend("/topic/room/" + room.getRoomCode() + "/reaction", outgoing);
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
            PlayerSessionInfo info = sessions.get(sessionToken);
            if (info != null) {
                GameRoom room = roomsByCode.get(info.roomCode);
                if (room != null) {
                    room.findById(info.playerId).ifPresent(p -> {
                        p.setConnected(false);
                        broadcastPublicState(room);
                    });
                }
            }
        }
    }

    public synchronized void heartbeat(String roomCode, String sessionToken) {
        if (roomCode == null || sessionToken == null) return;
        GameRoom room = roomsByCode.get(roomCode.toUpperCase());
        if (room == null) return;
        room.findBySessionToken(sessionToken).ifPresent(p -> {
            boolean wasDisconnected = !p.isConnected();
            p.touchActivity();
            if (wasDisconnected) {
                p.setConnected(true);
                broadcastPublicState(room);
            }
            if (room.getStatus() == RoomStatus.PLAYING
                    || room.getStatus() == RoomStatus.BOOST_DECLARED
                    || room.getStatus() == RoomStatus.STACKING) {
                sendPrivateState(room.getRoomCode(), p);
            }
        });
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

    @Scheduled(fixedRate = 1200)
    public synchronized void processBotTurns() {
        long now = System.currentTimeMillis();
        for (GameRoom room : new ArrayList<>(roomsByCode.values())) {
            List<Player> players = room.getPlayers();
            if (players.isEmpty()) continue;

            if (room.isQuickMatch()
                    && (room.getStatus() == RoomStatus.WAITING || room.getStatus() == RoomStatus.READY)
                    && room.getQuickMatchDeadlineAt() > 0L
                    && now >= room.getQuickMatchDeadlineAt()) {
                boolean hasHuman = players.stream().anyMatch(p -> !p.isBot());
                if (hasHuman) {
                    startQuickMatchRoom(room);
                } else {
                    expireRoom(room);
                }
                continue;
            }

            if (room.getStatus() == RoomStatus.PLAYING && now - room.getTurnStartedAt() >= 1100L) {
                int idx = room.getCurrentTurnPlayerIndex();
                if (idx >= 0 && idx < players.size()) {
                    Player cur = players.get(idx);
                    if (cur.isBot()) {
                        if (!room.isBoostShoutLocked() && cur.hasThreeMatchingCards()) {
                            gameEngine.declareBoost(room, cur.getId());
                            broadcastPublicState(room);
                        } else {
                            boolean passToken = idx == room.getBoostTokenHolderIndex()
                                    && !room.isBoostShoutLocked()
                                    && java.util.concurrent.ThreadLocalRandom.current().nextInt(100) < 20;
                            Card cardToPass = passToken ? null : chooseBotCardToPass(cur);
                            if (passToken || cardToPass != null) {
                                gameEngine.passCard(room, cur.getId(), cardToPass != null ? cardToPass.getId() : null, passToken);
                                broadcastPublicState(room);
                                for (Player p : room.getPlayers()) {
                                    if (!p.isBot()) sendPrivateState(room.getRoomCode(), p);
                                }
                            }
                        }
                    }
                }
            } else if (room.getStatus() == RoomStatus.BOOST_DECLARED || room.getStatus() == RoomStatus.STACKING) {
                // Medium bot reaction: wait 1.9s after BOOST is shouted, then stagger bots 1.1s apart
                long sinceBoost = now - room.getBoostDeclaredAt();
                long sinceLastBot = now - room.getLastBotStackAt();
                if (sinceBoost >= 1900L && (room.getLastBotStackAt() == 0L || sinceLastBot >= 1100L)) {
                    for (Player p : players) {
                        if (p.isBot() && !room.getHandStackOrder().contains(p.getId())) {
                            gameEngine.submitHandStack(room, p.getId());
                            room.setLastBotStackAt(now);
                            broadcastPublicState(room);
                            break;
                        }
                    }
                }
            }
        }
    }

    private Card chooseBotCardToPass(Player bot) {
        List<Card> hand = bot.getCards();
        if (hand.isEmpty()) return null;
        // Medium bot: 22% casual random pass, 78% smart card-counting
        if (java.util.concurrent.ThreadLocalRandom.current().nextInt(100) < 22) {
            return hand.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(hand.size()));
        }
        Map<String, Long> counts = hand.stream()
                .collect(java.util.stream.Collectors.groupingBy(Card::getActorName, java.util.stream.Collectors.counting()));
        return hand.stream()
                .min(Comparator.comparingLong(c -> counts.getOrDefault(c.getActorName(), 1L)))
                .orElse(hand.get(0));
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
                if (!p.isBot() && nowMillis - p.getLastActiveAt() >= INACTIVITY_TIMEOUT_MS) {
                    toKick.add(p);
                }
            }
            if (room.getStatus() == RoomStatus.PLAYING && !players.isEmpty()
                    && (nowMillis - room.getTurnStartedAt() >= INACTIVITY_TIMEOUT_MS)) {
                int idx = room.getCurrentTurnPlayerIndex();
                if (idx >= 0 && idx < players.size()) {
                    Player turnPlayer = players.get(idx);
                    if (!turnPlayer.isBot() && !toKick.contains(turnPlayer)) {
                        toKick.add(turnPlayer);
                    }
                }
            }
            if (toKick.isEmpty()) continue;

            boolean hostKicked = toKick.stream().anyMatch(p -> p.getId().equals(room.getHostPlayerId()));
            if (hostKicked && !room.isQuickMatch()) {
                closeRoomWithReason(room, "Host left the room due to inactivity. Everyone has been removed.");
            } else {
                for (Player p : toKick) {
                    removePlayerRecord(room, p);
                }
                if (hostKicked && room.isQuickMatch()) {
                    room.getPlayers().stream().filter(p -> !p.isBot()).findFirst()
                            .ifPresent(nextHost -> room.setHostPlayerId(nextHost.getId()));
                }
                finalizeRoomAfterRemovals(room);
            }
        }
    }

    private void kickPlayerFromRoom(GameRoom room, Player player) {
        if (player.getId().equals(room.getHostPlayerId()) && !room.isQuickMatch()) {
            closeRoomWithReason(room, "Host left the room. Everyone has been removed.");
            return;
        }
        removePlayerRecord(room, player);
        if (player.getId().equals(room.getHostPlayerId()) && room.isQuickMatch()) {
            room.getPlayers().stream().filter(p -> !p.isBot()).findFirst()
                    .ifPresent(nextHost -> room.setHostPlayerId(nextHost.getId()));
        }
        finalizeRoomAfterRemovals(room);
    }

    private void closeRoomWithReason(GameRoom room, String reason) {
        for (Player p : room.getPlayers()) {
            removePlayerRecord(room, p);
        }
        PublicRoomStateDto dto = PublicRoomStateDto.fromRoom(room);
        dto.setCloseReason(reason);
        messagingTemplate.convertAndSend("/topic/room/" + room.getRoomCode() + "/public", dto);
        roomsByCode.remove(room.getRoomCode());
        roomsById.remove(room.getId());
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
        boolean noHumansInQuickMatch = room.isQuickMatch()
                && room.getPlayers().stream().noneMatch(p -> !p.isBot());
        if (room.getPlayers().isEmpty() || noHumansInQuickMatch) {
            for (Player rem : new ArrayList<>(room.getPlayers())) {
                removePlayerRecord(room, rem);
            }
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
