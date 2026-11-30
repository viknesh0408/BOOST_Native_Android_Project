package com.boost.backend.dto;

public class JoinRoomResponse {
    private String roomId;
    private String roomCode;
    private String playerId;
    private String sessionToken;
    private int seatPosition;

    public JoinRoomResponse(String roomId, String roomCode, String playerId, String sessionToken, int seatPosition) {
        this.roomId = roomId;
        this.roomCode = roomCode;
        this.playerId = playerId;
        this.sessionToken = sessionToken;
        this.seatPosition = seatPosition;
    }

    public String getRoomId() { return roomId; }
    public String getRoomCode() { return roomCode; }
    public String getPlayerId() { return playerId; }
    public String getSessionToken() { return sessionToken; }
    public int getSeatPosition() { return seatPosition; }
}
