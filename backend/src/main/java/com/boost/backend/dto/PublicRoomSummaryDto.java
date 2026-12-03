package com.boost.backend.dto;

public class PublicRoomSummaryDto {
    private String roomCode;
    private String roomName;
    private String hostName;
    private int playerCount;
    private int maxPlayers;

    public PublicRoomSummaryDto(String roomCode, String roomName, String hostName, int playerCount, int maxPlayers) {
        this.roomCode = roomCode;
        this.roomName = roomName;
        this.hostName = hostName;
        this.playerCount = playerCount;
        this.maxPlayers = maxPlayers;
    }

    public String getRoomCode() { return roomCode; }
    public String getRoomName() { return roomName; }
    public String getHostName() { return hostName; }
    public int getPlayerCount() { return playerCount; }
    public int getMaxPlayers() { return maxPlayers; }
}
