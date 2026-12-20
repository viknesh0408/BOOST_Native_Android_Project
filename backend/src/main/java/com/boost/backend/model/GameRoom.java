package com.boost.backend.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class GameRoom {
    private final String id;
    private final String roomCode;
    private String hostPlayerId;
    private boolean isPublic;
    private boolean quickMatch;
    private int targetPlayers = 10;
    private volatile long quickMatchDeadlineAt = 0L;
    private String roomName;
    private RoomStatus status;
    private final int maxPlayers = 10;
    private final int minPlayers = 3;
    private final List<Player> players = new ArrayList<>();
    private final Instant createdAt;

    // Active Game State
    private int matchNumber = 1;
    private int totalMatches = 5;
    private List<String> customActors;
    private List<String> seriesActors;
    private int roundNumber = 1;
    private int boostTokenHolderIndex = 0;
    private int boostTokenReceivedRound = 1;
    private int currentTurnPlayerIndex = 0;
    private int passesCompletedInCurrentRound = 0;
    private String winnerPlayerId = null;
    private String winningActorName = null;
    private final List<String> handStackOrder = new ArrayList<>();
    private volatile long turnStartedAt = System.currentTimeMillis();
    private volatile long boostDeclaredAt = 0L;
    private volatile long lastBotStackAt = 0L;

    public GameRoom(String id, String roomCode, String hostPlayerId) {
        this.id = id;
        this.roomCode = roomCode;
        this.hostPlayerId = hostPlayerId;
        this.status = RoomStatus.WAITING;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getHostPlayerId() {
        return hostPlayerId;
    }

    public synchronized void setHostPlayerId(String hostPlayerId) {
        this.hostPlayerId = hostPlayerId;
    }

    public synchronized boolean isPublic() {
        return isPublic;
    }

    public synchronized void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public synchronized boolean isQuickMatch() {
        return quickMatch;
    }

    public synchronized void setQuickMatch(boolean quickMatch) {
        this.quickMatch = quickMatch;
    }

    public synchronized int getTargetPlayers() {
        return targetPlayers;
    }

    public synchronized void setTargetPlayers(int targetPlayers) {
        this.targetPlayers = targetPlayers;
    }

    public long getQuickMatchDeadlineAt() {
        return quickMatchDeadlineAt;
    }

    public void setQuickMatchDeadlineAt(long quickMatchDeadlineAt) {
        this.quickMatchDeadlineAt = quickMatchDeadlineAt;
    }

    public synchronized String getRoomName() {
        return roomName;
    }

    public synchronized void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public synchronized RoomStatus getStatus() {
        return status;
    }

    public synchronized void setStatus(RoomStatus status) {
        this.status = status;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public synchronized List<Player> getPlayers() {
        return Collections.unmodifiableList(new ArrayList<>(players));
    }

    public synchronized boolean addPlayer(Player player) {
        int cap = Math.min(maxPlayers, targetPlayers);
        if (players.size() >= cap) return false;
        player.setSeatPosition(players.size());
        players.add(player);
        return true;
    }

    public synchronized boolean removePlayer(String playerId) {
        boolean removed = players.removeIf(p -> p.getId().equals(playerId));
        if (!removed) return false;
        handStackOrder.remove(playerId);
        // Re-index seats
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setSeatPosition(i);
        }
        if (playerId.equals(hostPlayerId) && !players.isEmpty()) {
            hostPlayerId = players.get(0).getId(); // Safely transfer host
            players.get(0).setReady(true);
        }
        if (!players.isEmpty()) {
            currentTurnPlayerIndex = currentTurnPlayerIndex % players.size();
            boostTokenHolderIndex = boostTokenHolderIndex % players.size();
        } else {
            currentTurnPlayerIndex = 0;
            boostTokenHolderIndex = 0;
        }
        if (status != RoomStatus.WAITING && status != RoomStatus.READY && players.size() < minPlayers) {
            resetToLobby();
        }
        return true;
    }

    public synchronized void resetToLobby() {
        this.status = RoomStatus.WAITING;
        this.roundNumber = 1;
        this.boostTokenHolderIndex = 0;
        this.boostTokenReceivedRound = 1;
        this.currentTurnPlayerIndex = 0;
        this.passesCompletedInCurrentRound = 0;
        this.winnerPlayerId = null;
        this.winningActorName = null;
        this.handStackOrder.clear();
        this.turnStartedAt = System.currentTimeMillis();
        for (Player p : players) {
            p.setCards(Collections.emptyList());
            p.setReady(p.getId().equals(hostPlayerId));
        }
    }

    public synchronized Optional<Player> findBySessionToken(String token) {
        return players.stream().filter(p -> p.getSessionToken().equals(token)).findFirst();
    }

    public synchronized Optional<Player> findById(String playerId) {
        return players.stream().filter(p -> p.getId().equals(playerId)).findFirst();
    }

    public synchronized Optional<Player> findByClientId(String clientId) {
        if (clientId == null || clientId.isBlank()) return Optional.empty();
        return players.stream().filter(p -> clientId.equals(p.getClientId())).findFirst();
    }

    public synchronized int getMatchNumber() {
        return matchNumber;
    }

    public synchronized void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
    }

    public synchronized int getTotalMatches() {
        return totalMatches;
    }

    public synchronized void setTotalMatches(int totalMatches) {
        this.totalMatches = Math.max(1, totalMatches);
    }

    public synchronized List<String> getCustomActors() {
        return customActors;
    }

    public synchronized void setCustomActors(List<String> customActors) {
        this.customActors = customActors;
    }

    public synchronized List<String> getSeriesActors() {
        return seriesActors;
    }

    public synchronized void setSeriesActors(List<String> seriesActors) {
        this.seriesActors = seriesActors;
    }

    public synchronized int getRoundNumber() {
        return roundNumber;
    }

    public synchronized void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public synchronized int getBoostTokenHolderIndex() {
        return boostTokenHolderIndex;
    }

    public synchronized void setBoostTokenHolderIndex(int boostTokenHolderIndex) {
        this.boostTokenHolderIndex = boostTokenHolderIndex;
    }

    public synchronized int getBoostTokenReceivedRound() {
        return boostTokenReceivedRound;
    }

    public synchronized void setBoostTokenReceivedRound(int boostTokenReceivedRound) {
        this.boostTokenReceivedRound = boostTokenReceivedRound;
    }

    public synchronized boolean isBoostTokenLocked() {
        return roundNumber <= boostTokenReceivedRound;
    }

    /**
     * Shouting BOOST is locked only during Round 1 of each match.
     * Starting from Round 2, any player with 3 matching cards can shout BOOST
     * even if the BOOST token was just passed and is locked from being re-passed.
     */
    public synchronized boolean isBoostShoutLocked() {
        return roundNumber <= 1;
    }

    public synchronized int getCurrentTurnPlayerIndex() {
        return currentTurnPlayerIndex;
    }

    public synchronized void setCurrentTurnPlayerIndex(int currentTurnPlayerIndex) {
        this.currentTurnPlayerIndex = currentTurnPlayerIndex;
        this.turnStartedAt = System.currentTimeMillis();
    }

    public long getTurnStartedAt() {
        return turnStartedAt;
    }

    public long getBoostDeclaredAt() {
        return boostDeclaredAt;
    }

    public void setBoostDeclaredAt(long boostDeclaredAt) {
        this.boostDeclaredAt = boostDeclaredAt;
    }

    public long getLastBotStackAt() {
        return lastBotStackAt;
    }

    public void setLastBotStackAt(long lastBotStackAt) {
        this.lastBotStackAt = lastBotStackAt;
    }

    public synchronized int getPassesCompletedInCurrentRound() {
        return passesCompletedInCurrentRound;
    }

    public synchronized void setPassesCompletedInCurrentRound(int passesCompletedInCurrentRound) {
        this.passesCompletedInCurrentRound = passesCompletedInCurrentRound;
    }

    public synchronized String getWinnerPlayerId() {
        return winnerPlayerId;
    }

    public synchronized void setWinnerPlayerId(String winnerPlayerId) {
        this.winnerPlayerId = winnerPlayerId;
    }

    public synchronized String getWinningActorName() {
        return winningActorName;
    }

    public synchronized void setWinningActorName(String winningActorName) {
        this.winningActorName = winningActorName;
    }

    public synchronized List<String> getHandStackOrder() {
        return Collections.unmodifiableList(new ArrayList<>(handStackOrder));
    }

    public synchronized void addHandStack(String playerId) {
        if (!handStackOrder.contains(playerId)) {
            handStackOrder.add(playerId);
        }
    }

    public synchronized void clearHandStack() {
        handStackOrder.clear();
        lastBotStackAt = 0L;
    }

    public synchronized boolean areAllPlayersReady() {
        if (players.size() < minPlayers) return false;
        return players.stream().allMatch(Player::isReady);
    }
}
