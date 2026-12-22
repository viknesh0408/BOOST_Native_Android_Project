package com.boost.backend.engine;

import com.boost.backend.model.Card;
import com.boost.backend.model.GameRoom;
import com.boost.backend.model.Player;
import com.boost.backend.model.RoomStatus;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.*;

@Component
public class AuthoritativeGameEngine {

    private final SecureRandom random = new SecureRandom();

    public static final List<String> DEFAULT_ACTORS = List.of(
            "Ajith", "Vijay", "Rajinikanth", "Kamal",
            "Suriya", "Vikram", "Dhanush", "Karthi",
            "Vijay Sethupathi", "Sivakarthikeyan"
    );

    /**
     * Initializes match, creates cards, and distributes 3 secret cards per player.
     */
    public synchronized void startMatch(GameRoom room, List<String> customActors) {
        if (room.getPlayers().size() < room.getMinPlayers()) {
            throw new IllegalStateException("At least " + room.getMinPlayers() + " players required to start.");
        }
        if (room.getPlayers().size() > room.getMaxPlayers()) {
            throw new IllegalStateException("Exceeds maximum allowed players.");
        }

        List<String> chosenActors;
        List<String> lockedSeriesActors = room.getSeriesActors();
        if (room.getMatchNumber() > 1
                && lockedSeriesActors != null
                && lockedSeriesActors.size() == room.getPlayers().size()) {
            // Keep the exact same actors across all matches in the cumulative series
            chosenActors = new ArrayList<>(lockedSeriesActors);
        } else {
            int numPlayers = room.getPlayers().size();
            List<String> cleanCustom = new ArrayList<>();
            Set<String> seenLower = new HashSet<>();
            if (customActors != null) {
                for (String raw : customActors) {
                    if (raw == null) continue;
                    String trimmed = raw.trim();
                    if (!trimmed.isEmpty() && seenLower.add(trimmed.toLowerCase(Locale.ROOT))) {
                        cleanCustom.add(trimmed);
                    }
                }
            }

            if (cleanCustom.isEmpty()) {
                List<String> pool = new ArrayList<>(DEFAULT_ACTORS);
                Collections.shuffle(pool, random);
                chosenActors = new ArrayList<>(pool.subList(0, numPlayers));
            } else if (cleanCustom.size() >= numPlayers) {
                Collections.shuffle(cleanCustom, random);
                chosenActors = new ArrayList<>(cleanCustom.subList(0, numPlayers));
            } else {
                // Keep all custom names and fill remaining seats from DEFAULT_ACTORS
                chosenActors = new ArrayList<>(cleanCustom);
                List<String> fallback = new ArrayList<>();
                for (String def : DEFAULT_ACTORS) {
                    if (!seenLower.contains(def.toLowerCase(Locale.ROOT))) {
                        fallback.add(def);
                    }
                }
                Collections.shuffle(fallback, random);
                int needed = numPlayers - chosenActors.size();
                for (int i = 0; i < needed && i < fallback.size(); i++) {
                    chosenActors.add(fallback.get(i));
                }
            }
            room.setSeriesActors(new ArrayList<>(chosenActors));
        }

        List<Card> deck = new ArrayList<>();
        for (int a = 0; a < chosenActors.size(); a++) {
            String actor = chosenActors.get(a);
            for (int copy = 0; copy < 3; copy++) {
                String cardId = "card_" + a + "_" + copy + "_" + UUID.randomUUID().toString().substring(0, 8);
                deck.add(new Card(cardId, actor));
            }
        }
        Collections.shuffle(deck, random);

        // Distribute 3 cards to each player
        for (Player p : room.getPlayers()) {
            List<Card> hand = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                hand.add(deck.remove(0));
            }
            p.setCards(hand);
        }

        int numPlayers = room.getPlayers().size();
        int startHolder = (numPlayers > 0) ? ((room.getMatchNumber() - 1) % numPlayers) : 0;

        room.setRoundNumber(1);
        room.setBoostTokenHolderIndex(startHolder);
        room.setBoostTokenReceivedRound(1);
        room.setCurrentTurnPlayerIndex(startHolder);
        room.setPassesCompletedInCurrentRound(0);
        room.setWinnerPlayerId(null);
        room.setWinningActorName(null);
        room.clearHandStack();
        room.setStatus(RoomStatus.PLAYING);
    }

    /**
     * Executes sequential card and/or BOOST token pass with server-authoritative validation.
     * The BOOST token only moves if passBoostToken is true; otherwise it stays in the player's hand.
     */
    public synchronized Card passCard(GameRoom room, String playerId, String cardId) {
        return passCard(room, playerId, cardId, false);
    }

    public synchronized Card passCard(GameRoom room, String playerId, String cardId, boolean passBoostToken) {
        if (room.getStatus() != RoomStatus.PLAYING) {
            throw new IllegalStateException("Cannot pass card when room status is " + room.getStatus());
        }

        List<Player> players = room.getPlayers();
        int totalPlayers = players.size();
        int curTurnIdx = room.getCurrentTurnPlayerIndex();
        Player curPlayer = players.get(curTurnIdx);

        if (!curPlayer.getId().equals(playerId)) {
            throw new SecurityException("Unauthorized: It is not " + playerId + "'s turn. Current turn: " + curPlayer.getDisplayName());
        }

        if (cardId == null && !passBoostToken) {
            throw new IllegalArgumentException("Must pass either an actor card or the BOOST token.");
        }
        if (cardId != null && passBoostToken) {
            throw new IllegalArgumentException("You can only pass ONE paper per turn: either an actor card or the BOOST token!");
        }

        if (passBoostToken && room.isBoostTokenLocked()) {
            throw new IllegalArgumentException("The BOOST token is locked for your 1st round holding it! You can pass it starting from your next round.");
        }

        int nextIdx = (curTurnIdx + 1) % totalPlayers;
        Player receivingPlayer = players.get(nextIdx);
        Card cardToPass = null;

        if (cardId != null) {
            cardToPass = curPlayer.findCardById(cardId);
            if (cardToPass == null) {
                throw new IllegalArgumentException("Card " + cardId + " not found in player's secret hand.");
            }
            curPlayer.removeCardById(cardId);
            receivingPlayer.addCard(cardToPass);
        }

        boolean isTransferringToken = passBoostToken && room.getBoostTokenHolderIndex() == curTurnIdx;

        if (isTransferringToken) {
            // New holder starts their 1st full-circle round with the token (0/N passes, locked until play returns to them)
            room.setBoostTokenHolderIndex(nextIdx);
            room.setBoostTokenReceivedRound(room.getRoundNumber());
            room.setCurrentTurnPlayerIndex(nextIdx);
            room.setPassesCompletedInCurrentRound(0);
        } else {
            int passes = room.getPassesCompletedInCurrentRound() + 1;
            boolean roundFinished = passes >= totalPlayers;
            if (roundFinished) {
                room.setRoundNumber(room.getRoundNumber() + 1);
                room.setCurrentTurnPlayerIndex(nextIdx);
                room.setPassesCompletedInCurrentRound(0);
            } else {
                room.setCurrentTurnPlayerIndex(nextIdx);
                room.setPassesCompletedInCurrentRound(passes);
            }
        }

        return cardToPass;
    }

    /**
     * Declares BOOST with server-authoritative validation.
     */
    public synchronized void declareBoost(GameRoom room, String playerId) {
        if (room.getStatus() != RoomStatus.PLAYING) {
            throw new IllegalStateException("Cannot declare BOOST during status " + room.getStatus());
        }

        // Shouting BOOST is locked only during Round 1 of each match.
        // Starting from Round 2, any player with 3 matching cards can shout BOOST
        // even if the BOOST token was passed to a new holder (who still cannot pass the token in their 1st round).
        if (room.isBoostShoutLocked()) {
            throw new IllegalStateException("Cannot shout BOOST during Round 1! Complete Round 1 to unlock BOOST.");
        }

        Player player = room.findById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        if (player.getSeatPosition() != room.getCurrentTurnPlayerIndex()) {
            throw new IllegalStateException("Wait for your turn to shout BOOST!");
        }

        if (!player.hasThreeMatchingCards()) {
            throw new SecurityException("Cheat prevention: Player " + player.getDisplayName() + " does not hold 3 matching cards!");
        }

        String winningActor = player.getWinningActorName();
        room.setStatus(RoomStatus.BOOST_DECLARED);
        room.setWinnerPlayerId(playerId);
        room.setWinningActorName(winningActor);
        room.setBoostDeclaredAt(System.currentTimeMillis());
        room.clearHandStack();
        room.addHandStack(playerId); // Winner placed first
    }

    /**
     * Records hand stacking in exact order of arrival.
     */
    public synchronized void submitHandStack(GameRoom room, String playerId) {
        if (room.getStatus() != RoomStatus.BOOST_DECLARED && room.getStatus() != RoomStatus.STACKING) {
            throw new IllegalStateException("Hand stacking not open in status " + room.getStatus());
        }

        if (room.getHandStackOrder().contains(playerId)) {
            throw new IllegalArgumentException("Player has already stacked hand.");
        }

        if (room.findById(playerId).isEmpty()) {
            throw new IllegalArgumentException("Player not in room.");
        }

        room.addHandStack(playerId);
        if (room.getHandStackOrder().size() >= room.getPlayers().size()) {
            room.setStatus(RoomStatus.COMPLETED);
            int totalPlayers = room.getPlayers().size();
            List<String> order = room.getHandStackOrder();
            for (int rank = 1; rank <= order.size(); rank++) {
                String pId = order.get(rank - 1);
                int pts = Math.max(100, (totalPlayers - rank + 1) * 100);
                room.findById(pId).ifPresent(p -> p.addScore(pts));
            }
        } else {
            room.setStatus(RoomStatus.STACKING);
        }
    }
}
