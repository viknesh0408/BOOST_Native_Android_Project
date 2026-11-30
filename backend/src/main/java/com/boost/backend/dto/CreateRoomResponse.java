package com.boost.backend.dto;

public class CreateRoomResponse {
    private String roomId;
    private String roomCode;
    private String playerId;
    private String sessionToken;

    public CreateRoomResponse(String roomId, String roomCode, String playerId, String sessionToken) {
        this.roomId = roomId;
        this.roomCode = roomCode;
        this.playerId = playerId;
        this.sessionToken = sessionToken;
    }

    public String getRoomId() { return roomId; }
    public String getRoomCode() { return roomCode; }
    public String getPlayerId() { return playerId; }
    public String getSessionToken() { return sessionToken; }
}
