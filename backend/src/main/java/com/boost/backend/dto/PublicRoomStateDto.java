package com.boost.backend.dto;

import com.boost.backend.model.GameRoom;
import com.boost.backend.model.RoomStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.stream.Collectors;

public class PublicRoomStateDto {
    private String roomCode;
    private String roomName;
    private String hostPlayerId;
    private boolean isQuickMatch;
    private int targetPlayers;
    private int quickMatchSecondsRemaining;
    private RoomStatus status;
    private int matchNumber;
    private int totalMatches;
    private int roundNumber;
    private int boostTokenHolderIndex;
    private int boostTokenReceivedRound;
    private int currentTurnPlayerIndex;
    private int passesCompletedInCurrentRound;
    private int totalPlayers;
    private int turnSecondsRemaining;
    private String winnerPlayerId;
    private String winningActorName;
    private String closeReason;
    private List<String> handStackOrder;
    private List<PublicPlayerDto> players;

    public static class PublicPlayerDto {
        private String id;
        private String displayName;
        private int seatPosition;
        private boolean isReady;
        private boolean isConnected;
        private boolean isBot;
        private int cardCount;
        private int totalScore;

        public PublicPlayerDto(String id, String displayName, int seatPosition, boolean isReady, boolean isConnected, boolean isBot, int cardCount, int totalScore) {
            this.id = id;
            this.displayName = displayName;
            this.seatPosition = seatPosition;
            this.isReady = isReady;
            this.isConnected = isConnected;
            this.isBot = isBot;
            this.cardCount = cardCount;
            this.totalScore = totalScore;
        }

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public int getSeatPosition() { return seatPosition; }
        @JsonProperty("isReady")
        public boolean isReady() { return isReady; }
        @JsonProperty("isConnected")
        public boolean isConnected() { return isConnected; }
        @JsonProperty("isBot")
        public boolean isBot() { return isBot; }
        public int getCardCount() { return cardCount; }
        public int getTotalScore() { return totalScore; }
    }

    public static PublicRoomStateDto fromRoom(GameRoom room) {
        PublicRoomStateDto dto = new PublicRoomStateDto();
        dto.roomCode = room.getRoomCode();
        dto.roomName = room.getRoomName();
        dto.hostPlayerId = room.getHostPlayerId();
        dto.isQuickMatch = room.isQuickMatch();
        dto.targetPlayers = room.getTargetPlayers();
        if (room.isQuickMatch() && room.getQuickMatchDeadlineAt() > 0L
                && (room.getStatus() == RoomStatus.WAITING || room.getStatus() == RoomStatus.READY)) {
            long remMs = Math.max(0L, room.getQuickMatchDeadlineAt() - System.currentTimeMillis());
            dto.quickMatchSecondsRemaining = (int) Math.ceil(remMs / 1000.0);
        } else {
            dto.quickMatchSecondsRemaining = 0;
        }
        dto.status = room.getStatus();
        dto.matchNumber = room.getMatchNumber();
        dto.totalMatches = room.getTotalMatches();
        dto.roundNumber = room.getRoundNumber();
        dto.boostTokenHolderIndex = room.getBoostTokenHolderIndex();
        dto.boostTokenReceivedRound = room.getBoostTokenReceivedRound();
        dto.currentTurnPlayerIndex = room.getCurrentTurnPlayerIndex();
        dto.passesCompletedInCurrentRound = room.getPassesCompletedInCurrentRound();
        dto.totalPlayers = room.getPlayers().size();
        long elapsedSec = Math.max(0L, (System.currentTimeMillis() - room.getTurnStartedAt()) / 1000L);
        dto.turnSecondsRemaining = (room.getStatus() == RoomStatus.PLAYING)
                ? (int) Math.max(0L, 60L - elapsedSec)
                : 60;
        dto.winnerPlayerId = room.getWinnerPlayerId();
        dto.winningActorName = room.getWinningActorName();
        dto.handStackOrder = room.getHandStackOrder();
        dto.players = room.getPlayers().stream()
                .map(p -> new PublicPlayerDto(
                        p.getId(),
                        p.getDisplayName(),
                        p.getSeatPosition(),
                        p.isReady(),
                        p.isConnected(),
                        p.isBot(),
                        p.getCards().size(),
                        p.getTotalScore()
                ))
                .collect(Collectors.toList());
        return dto;
    }

    @JsonProperty("isQuickMatch")
    public boolean isQuickMatch() { return isQuickMatch; }
    public int getTargetPlayers() { return targetPlayers; }
    public int getQuickMatchSecondsRemaining() { return quickMatchSecondsRemaining; }
    public String getRoomCode() { return roomCode; }
    public String getRoomName() { return roomName; }
    public String getHostPlayerId() { return hostPlayerId; }
    public RoomStatus getStatus() { return status; }
    public int getMatchNumber() { return matchNumber; }
    public int getTotalMatches() { return totalMatches; }
    public int getRoundNumber() { return roundNumber; }
    public int getBoostTokenHolderIndex() { return boostTokenHolderIndex; }
    public int getBoostTokenReceivedRound() { return boostTokenReceivedRound; }
    public int getCurrentTurnPlayerIndex() { return currentTurnPlayerIndex; }
    public int getPassesCompletedInCurrentRound() { return passesCompletedInCurrentRound; }
    public int getTotalPlayers() { return totalPlayers; }
    public int getTurnSecondsRemaining() { return turnSecondsRemaining; }
    public String getWinnerPlayerId() { return winnerPlayerId; }
    public String getWinningActorName() { return winningActorName; }
    public String getCloseReason() { return closeReason; }
    public void setCloseReason(String closeReason) { this.closeReason = closeReason; }
    public List<String> getHandStackOrder() { return handStackOrder; }
    public List<PublicPlayerDto> getPlayers() { return players; }
}
