package com.boost.backend;

import com.boost.backend.engine.AuthoritativeGameEngine;
import com.boost.backend.model.GameRoom;
import com.boost.backend.model.Player;
import com.boost.backend.service.RoomManagerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class RoomManagerServiceTest {

    private RoomManagerService roomManager;

    @BeforeEach
    void setUp() {
        MessageChannel noOpChannel = new MessageChannel() {
            @Override
            public boolean send(Message<?> message) {
                return true;
            }

            @Override
            public boolean send(Message<?> message, long timeout) {
                return true;
            }
        };
        SimpMessagingTemplate messagingTemplate = new SimpMessagingTemplate(noOpChannel);
        roomManager = new RoomManagerService(new AuthoritativeGameEngine(), messagingTemplate);
    }

    @Test
    void testLeaveRoomImmediatelyKicksPlayerAndDeletesEmptyRoom() {
        GameRoom room = roomManager.createRoom("Host", null);
        String code = room.getRoomCode();
        String hostToken = room.getPlayers().get(0).getSessionToken();

        Player p2 = roomManager.joinRoom(code, "Player 2");
        assertEquals(2, room.getPlayers().size());

        assertTrue(roomManager.leaveRoom(code, p2.getSessionToken()));
        assertEquals(1, room.getPlayers().size());
        assertEquals("Host", room.getPlayers().get(0).getDisplayName());

        assertTrue(roomManager.leaveRoom(code, hostToken));
        assertThrows(NoSuchElementException.class, () -> roomManager.getRoom(code));
    }

    @Test
    void testWebSocketDisconnectKeepsPlayerInRoomUntilTimeout() {
        GameRoom room = roomManager.createRoom("Host", null, "client-host");
        String code = room.getRoomCode();
        Player p2 = roomManager.joinRoom(code, "Player 2", "client-p2");

        roomManager.registerWebSocketSession("ws-p2", p2.getSessionToken());
        assertEquals(2, room.getPlayers().size());
        assertTrue(p2.isConnected());

        // Locking phone / dropping WebSocket must NOT kick player or close room before timeout
        roomManager.handleWebSocketDisconnect("ws-p2");
        assertEquals(2, room.getPlayers().size());
        assertTrue(room.findById(p2.getId()).isPresent());
        assertFalse(p2.isConnected());

        // Rejoining via clientId before timeout restores connected state
        Player rejoined = roomManager.joinRoom(code, "Player 2", "client-p2");
        assertEquals(p2.getId(), rejoined.getId());
        assertTrue(rejoined.isConnected());
    }

    @Test
    void testInactivePlayerFor60SecondsIsKickedWhileActivePlayerStays() throws InterruptedException {
        GameRoom room = roomManager.createRoom("Host", null);
        String code = room.getRoomCode();
        String hostToken = room.getPlayers().get(0).getSessionToken();
        Player p2 = roomManager.joinRoom(code, "Player 2");

        long start = p2.getLastActiveAt();
        // Before 60s, neither player is kicked
        roomManager.evictInactivePlayersNow(start + 59_000L);
        assertEquals(2, room.getPlayers().size(), "Neither player should be kicked before 60s");

        // Host stays active later than p2, then at p2's 60s timeout only p2 is kicked
        Thread.sleep(20);
        roomManager.heartbeat(code, hostToken);
        roomManager.evictInactivePlayersNow(start + RoomManagerService.INACTIVITY_TIMEOUT_MS);

        assertEquals(1, room.getPlayers().size());
        assertEquals("Host", room.getPlayers().get(0).getDisplayName());
    }

    @Test
    void testUnstartedRoomExpiresAfter10MinutesAndLinkBecomesInvalid() {
        assertEquals(10 * 60_000L, RoomManagerService.ROOM_EXPIRY_MS);
        GameRoom room = roomManager.createRoom("Host", null);
        String code = room.getRoomCode();
        assertTrue(roomManager.isRoomJoinable(code));

        long createdMs = room.getCreatedAt().toEpochMilli();
        assertFalse(roomManager.isRoomExpired(room, createdMs + RoomManagerService.ROOM_EXPIRY_MS - 1_000L));
        assertTrue(roomManager.isRoomExpired(room, createdMs + RoomManagerService.ROOM_EXPIRY_MS));

        // Even if host is active, evictInactivePlayersNow expires unstarted rooms at 10 minutes
        roomManager.evictInactivePlayersNow(createdMs + RoomManagerService.ROOM_EXPIRY_MS);
        assertFalse(roomManager.isRoomJoinable(code));
        assertThrows(NoSuchElementException.class, () -> roomManager.getRoom(code));
        assertThrows(NoSuchElementException.class, () -> roomManager.joinRoom(code, "Late Player"));
    }

    @Test
    void testStartedRoomDoesNotExpireAt5Minutes() {
        GameRoom room = roomManager.createRoom("Host", null);
        String code = room.getRoomCode();
        String hostToken = room.getPlayers().get(0).getSessionToken();
        roomManager.joinRoom(code, "Player 2");
        roomManager.joinRoom(code, "Player 3");

        roomManager.startMatch(code, hostToken, null);
        assertFalse(roomManager.isRoomJoinable(code));

        long createdMs = room.getCreatedAt().toEpochMilli();
        assertFalse(roomManager.isRoomExpired(room, createdMs + RoomManagerService.ROOM_EXPIRY_MS + 1_000L));
        assertNotNull(roomManager.getRoom(code));
        assertEquals(3, room.getPlayers().size());
    }

    @Test
    void testSamePlayerJoiningTwiceWithSameClientIdIsNotDuplicated() {
        GameRoom room = roomManager.createRoom("Host", null, "client-host");
        String code = room.getRoomCode();

        // Host tapping own invite link does not add a second host
        Player hostAgain = roomManager.joinRoom(code, "Host", "client-host");
        assertEquals(1, room.getPlayers().size());
        assertEquals(room.getPlayers().get(0).getId(), hostAgain.getId());

        // Player 2 tapping link twice does not add Player 2 twice
        Player p2First = roomManager.joinRoom(code, "Player 2", "client-p2");
        Player p2Second = roomManager.joinRoom(code, "Player 2", "client-p2");
        assertEquals(2, room.getPlayers().size());
        assertEquals(p2First.getId(), p2Second.getId());
        assertEquals(p2First.getSessionToken(), p2Second.getSessionToken());
    }

    @Test
    void testHostLeavingRemovesEveryoneAndClosesRoom() {
        GameRoom room = roomManager.createRoom("Host", null, "client-host");
        String code = room.getRoomCode();
        String hostToken = room.getPlayers().get(0).getSessionToken();

        Player p2 = roomManager.joinRoom(code, "Player 2", "client-p2");
        Player p3 = roomManager.joinRoom(code, "Player 3", "client-p3");
        assertEquals(3, room.getPlayers().size());

        assertTrue(roomManager.leaveRoom(code, hostToken));
        assertTrue(room.getPlayers().isEmpty());
        assertFalse(roomManager.isRoomJoinable(code));
        assertThrows(NoSuchElementException.class, () -> roomManager.getRoom(code));
        assertFalse(roomManager.removePlayerBySessionToken(p2.getSessionToken()));
        assertFalse(roomManager.removePlayerBySessionToken(p3.getSessionToken()));
    }

    @Test
    void testPublicRoomsListAndHostKickPlayer() {
        GameRoom priv = roomManager.createRoom("PrivateHost", null, "c1", false);
        GameRoom pub = roomManager.createRoom("PublicHost", null, "c2", true);
        String pubCode = pub.getRoomCode();
        String hostToken = pub.getPlayers().get(0).getSessionToken();

        var publicRooms = roomManager.listPublicRooms();
        assertEquals(1, publicRooms.size());
        assertEquals(pubCode, publicRooms.get(0).getRoomCode());
        assertNotEquals(priv.getRoomCode(), publicRooms.get(0).getRoomCode());

        Player p2 = roomManager.joinRoom(pubCode, "Player 2", "c3");
        assertEquals(2, pub.getPlayers().size());

        roomManager.kickPlayerByHost(pubCode, hostToken, p2.getId());
        assertEquals(1, pub.getPlayers().size());
        assertFalse(pub.findById(p2.getId()).isPresent());
    }
}
