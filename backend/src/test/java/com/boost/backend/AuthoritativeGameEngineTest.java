package com.boost.backend;

import com.boost.backend.engine.AuthoritativeGameEngine;
import com.boost.backend.model.Card;
import com.boost.backend.model.GameRoom;
import com.boost.backend.model.Player;
import com.boost.backend.model.RoomStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthoritativeGameEngineTest {

    private AuthoritativeGameEngine engine;
    private GameRoom room;

    @BeforeEach
    void setUp() {
        engine = new AuthoritativeGameEngine();
        room = new GameRoom("r1", "ROOM01", "p1");
        room.addPlayer(new Player("p1", "Player 1", "tok1", 0));
        room.addPlayer(new Player("p2", "Player 2", "tok2", 1));
        room.addPlayer(new Player("p3", "Player 3", "tok3", 2));
        room.addPlayer(new Player("p4", "Player 4", "tok4", 3));
    }

    @Test
    void testStartMatch_DistributesCardsCorrectly() {
        engine.startMatch(room, null);

        assertEquals(RoomStatus.PLAYING, room.getStatus());
        assertEquals(1, room.getRoundNumber());
        assertEquals(0, room.getBoostTokenHolderIndex());
        assertEquals(0, room.getCurrentTurnPlayerIndex());

        // Each player must have exactly 3 secret cards
        for (Player p : room.getPlayers()) {
            assertEquals(3, p.getCards().size());
        }

        // Total 12 cards, 4 actors, 3 copies each
        long totalCards = room.getPlayers().stream().mapToLong(p -> p.getCards().size()).sum();
        assertEquals(12, totalCards);
    }

    @Test
    void testAntiCheat_PassingOutOfTurnRejected() {
        engine.startMatch(room, null);

        // Turn is at player 0 (p1). Player 1 (p2) tries to pass out of turn!
        Player p2 = room.getPlayers().get(1);
        String cardId = p2.getCards().get(0).getId();

        assertThrows(SecurityException.class, () -> engine.passCard(room, p2.getId(), cardId));
    }

    @Test
    void testAntiCheat_PassingCardNotOwnedRejected() {
        engine.startMatch(room, null);

        // Turn is at p1, but p1 tries to pass a card belonging to someone else
        Player p2 = room.getPlayers().get(1);
        String p2CardId = p2.getCards().get(0).getId();

        assertThrows(IllegalArgumentException.class, () -> engine.passCard(room, "p1", p2CardId));
    }

    @Test
    void testSequentialPassingAndTokenRotation() {
        engine.startMatch(room, null);

        // Turn 1: P1 tries to pass BOOST token in Round 1 -> Rejected (locked)
        Player p1 = room.getPlayers().get(0);
        String c1 = p1.getCards().get(0).getId();
        assertThrows(IllegalArgumentException.class, () -> engine.passCard(room, "p1", c1, true));

        // P1 passes regular card with token locked
        engine.passCard(room, "p1", c1, false);

        assertEquals(1, room.getCurrentTurnPlayerIndex());
        assertEquals(1, room.getPassesCompletedInCurrentRound());
        assertEquals(0, room.getBoostTokenHolderIndex());

        // Turn 2: P2 passes to P3
        Player p2 = room.getPlayers().get(1);
        String c2 = p2.getCards().get(0).getId();
        engine.passCard(room, "p2", c2);

        assertEquals(2, room.getCurrentTurnPlayerIndex());

        // Turn 3: P3 passes to P4
        Player p3 = room.getPlayers().get(2);
        String c3 = p3.getCards().get(0).getId();
        engine.passCard(room, "p3", c3);

        assertEquals(3, room.getCurrentTurnPlayerIndex());

        // Turn 4: P4 passes to P1 (Round 1 completes!)
        Player p4 = room.getPlayers().get(3);
        String c4 = p4.getCards().get(0).getId();
        engine.passCard(room, "p4", c4);

        // Round should now be 2; token unlocked and still with P1 (index 0)
        assertEquals(2, room.getRoundNumber());
        assertEquals(0, room.getBoostTokenHolderIndex());
        assertEquals(0, room.getCurrentTurnPlayerIndex());
        assertEquals(0, room.getPassesCompletedInCurrentRound());

        // In Round 2, passing BOTH card + BOOST token at once is rejected
        String c1Round2 = p1.getCards().get(0).getId();
        assertThrows(IllegalArgumentException.class, () -> engine.passCard(room, "p1", c1Round2, true));

        // Passing ONLY the BOOST token succeeds and keeps everyone at 3-4 papers
        engine.passCard(room, "p1", null, true);
        assertEquals(1, room.getBoostTokenHolderIndex());
        assertEquals(3, p1.getCards().size());
        assertEquals(3, p2.getCards().size());

        // P2 received token in Round 2; on P2's first turn in Round 2, attempting to pass token is rejected (locked for 1st round)
        assertThrows(IllegalArgumentException.class, () -> engine.passCard(room, "p2", null, true));
    }

    @Test
    void testAntiCheat_FakeBoostDeclarationRejected() {
        engine.startMatch(room, null);
        room.setRoundNumber(2);

        Player p1 = room.getPlayers().get(0);
        // Force p1 to have non-matching cards
        p1.setCards(List.of(new Card("c1", "Ajith"), new Card("c2", "Vijay"), new Card("c3", "Kamal")));

        assertThrows(SecurityException.class, () -> engine.declareBoost(room, "p1"));
    }

    @Test
    void testRound1_BoostDeclarationRejected() {
        engine.startMatch(room, null);
        assertEquals(1, room.getRoundNumber());

        Player p1 = room.getPlayers().get(0);
        p1.setCards(List.of(new Card("c1", "Ajith"), new Card("c2", "Ajith"), new Card("c3", "Ajith")));

        // Attempting to declare BOOST in round 1 must throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> engine.declareBoost(room, "p1"));

        // In Round 2+, even if the token was just passed to a new holder (isBoostTokenLocked() == true),
        // the current turn player with 3 matching cards CAN shout BOOST!
        room.setRoundNumber(2);
        room.setBoostTokenHolderIndex(1);
        room.setBoostTokenReceivedRound(2);
        assertTrue(room.isBoostTokenLocked());
        assertFalse(room.isBoostShoutLocked());
        engine.declareBoost(room, "p1");
        assertEquals(RoomStatus.BOOST_DECLARED, room.getStatus());
    }

    @Test
    void testOutOfTurn_BoostDeclarationRejected() {
        engine.startMatch(room, null);
        room.setRoundNumber(2);
        room.setCurrentTurnPlayerIndex(0); // p1's turn

        Player p2 = room.getPlayers().get(1);
        p2.setCards(List.of(new Card("c1", "Vijay"), new Card("c2", "Vijay"), new Card("c3", "Vijay")));

        // p2 cannot shout BOOST when it is p1's turn
        assertThrows(IllegalStateException.class, () -> engine.declareBoost(room, "p2"));
    }

    @Test
    void testLegitimateBoostAndHandStacking() {
        engine.startMatch(room, null);
        room.setRoundNumber(2); // Round 2: token has rotated to next player

        Player p1 = room.getPlayers().get(0);
        p1.setCards(List.of(new Card("c1", "Ajith"), new Card("c2", "Ajith"), new Card("c3", "Ajith")));

        engine.declareBoost(room, "p1");

        assertEquals(RoomStatus.BOOST_DECLARED, room.getStatus());
        assertEquals("p1", room.getWinnerPlayerId());
        assertEquals("Ajith", room.getWinningActorName());
        assertEquals(List.of("p1"), room.getHandStackOrder()); // Winner is 1st!

        // Normal card passing must now be rejected
        assertThrows(IllegalStateException.class, () -> engine.passCard(room, "p1", "c1"));

        // Remaining players stack their hands
        engine.submitHandStack(room, "p3");
        assertEquals(List.of("p1", "p3"), room.getHandStackOrder());

        engine.submitHandStack(room, "p2");
        assertEquals(List.of("p1", "p3", "p2"), room.getHandStackOrder());

        // Duplicate stack rejected
        assertThrows(IllegalArgumentException.class, () -> engine.submitHandStack(room, "p2"));

        // Last player stacks
        engine.submitHandStack(room, "p4");
        assertEquals(List.of("p1", "p3", "p2", "p4"), room.getHandStackOrder());
        assertEquals(RoomStatus.COMPLETED, room.getStatus());
    }

    @Test
    void testBoostTokenRotatesClockwiseAcrossMatches() {
        room.setMatchNumber(1);
        engine.startMatch(room, null);
        assertEquals(0, room.getBoostTokenHolderIndex());
        assertEquals(0, room.getCurrentTurnPlayerIndex());

        room.setMatchNumber(2);
        engine.startMatch(room, null);
        assertEquals(1, room.getBoostTokenHolderIndex());
        assertEquals(1, room.getCurrentTurnPlayerIndex());
        assertTrue(room.isBoostTokenLocked());

        room.setMatchNumber(3);
        engine.startMatch(room, null);
        assertEquals(2, room.getBoostTokenHolderIndex());
        assertEquals(2, room.getCurrentTurnPlayerIndex());
    }

    @Test
    void testSeries_SameActorsAcrossMatches() {
        room.setTotalMatches(5);
        room.setMatchNumber(1);
        engine.startMatch(room, null);

        java.util.Set<String> match1Actors = new java.util.HashSet<>();
        for (Player p : room.getPlayers()) {
            for (Card c : p.getCards()) {
                match1Actors.add(c.getActorName());
            }
        }
        assertEquals(4, match1Actors.size());

        // Start Match 2 in the same room -> must use the exact same 4 actors
        room.setMatchNumber(2);
        engine.startMatch(room, null);

        java.util.Set<String> match2Actors = new java.util.HashSet<>();
        for (Player p : room.getPlayers()) {
            for (Card c : p.getCards()) {
                match2Actors.add(c.getActorName());
            }
        }
        assertEquals(match1Actors, match2Actors);
    }
}
