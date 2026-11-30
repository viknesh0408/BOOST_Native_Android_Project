package com.boost.backend.dto;

import com.boost.backend.model.GameRoom;
import com.boost.backend.model.RoomStatus;

import java.util.List;
import java.util.stream.Collectors;

public class PublicRoomStateDto {
    private String roomCode;
    private String hostPlayerId;
    private RoomStatus status;
    private int roundNumber;
    private int boostTokenHolderIndex;
    private int boostTokenReceivedRound;
    private int currentTurnPlayerIndex;
    private int passesCompletedInCurrentRound;
    private int totalPlayers;
    private String winnerPlayerId;
    private String winningActorName;
    private List<String> handStackOrder;
    private List<PublicPlayerDto> players;

    public static class PublicPlayerDto {
        private String id;
        private String displayName;
        private int seatPosition;
        private boolean isReady;
        private boolean isConnected;
        private int cardCount;

        public PublicPlayerDto(String id, String displayName, int seatPosition, boolean isReady, boolean isConnected, int cardCount) {
            this.id = id;
            this.displayName = displayName;
            this.seatPosition = seatPosition;
            this.isReady = isReady;
            this.isConnected = isConnected;
            this.cardCount = cardCount;
        }

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public int getSeatPosition() { return seatPosition; }
        public boolean isReady() { return isReady; }
        public boolean isConnected() { return isConnected; }
        public int getCardCount() { return cardCount; }
    }

    public static PublicRoomStateDto fromRoom(GameRoom room) {
        PublicRoomStateDto dto = new PublicRoomStateDto();
        dto.roomCode = room.getRoomCode();
        dto.hostPlayerId = room.getHostPlayerId();
        dto.status = room.getStatus();
        dto.roundNumber = room.getRoundNumber();
        dto.boostTokenHolderIndex = room.getBoostTokenHolderIndex();
        dto.boostTokenReceivedRound = room.getBoostTokenReceivedRound();
        dto.currentTurnPlayerIndex = room.getCurrentTurnPlayerIndex();
        dto.passesCompletedInCurrentRound = room.getPassesCompletedInCurrentRound();
        dto.totalPlayers = room.getPlayers().size();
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
                        p.getCards().size()
                ))
                .collect(Collectors.toList());
        return dto;
    }

    public String getRoomCode() { return roomCode; }
    public String getHostPlayerId() { return hostPlayerId; }
    public RoomStatus getStatus() { return status; }
    public int getRoundNumber() { return roundNumber; }
    public int getBoostTokenHolderIndex() { return boostTokenHolderIndex; }
    public int getBoostTokenReceivedRound() { return boostTokenReceivedRound; }
    public int getCurrentTurnPlayerIndex() { return currentTurnPlayerIndex; }
    public int getPassesCompletedInCurrentRound() { return passesCompletedInCurrentRound; }
    public int getTotalPlayers() { return totalPlayers; }
    public String getWinnerPlayerId() { return winnerPlayerId; }
    public String getWinningActorName() { return winningActorName; }
    public List<String> getHandStackOrder() { return handStackOrder; }
    public List<PublicPlayerDto> getPlayers() { return players; }
}
