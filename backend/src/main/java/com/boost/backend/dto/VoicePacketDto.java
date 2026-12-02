package com.boost.backend.dto;

public class VoicePacketDto {
    private String sessionToken;
    private String senderPlayerId;
    private String senderName;
    private String audioBase64;
    private long timestamp;

    public VoicePacketDto() {}

    public VoicePacketDto(String senderPlayerId, String senderName, String audioBase64, long timestamp) {
        this.senderPlayerId = senderPlayerId;
        this.senderName = senderName;
        this.audioBase64 = audioBase64;
        this.timestamp = timestamp;
    }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }

    public String getSenderPlayerId() { return senderPlayerId; }
    public void setSenderPlayerId(String senderPlayerId) { this.senderPlayerId = senderPlayerId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getAudioBase64() { return audioBase64; }
    public void setAudioBase64(String audioBase64) { this.audioBase64 = audioBase64; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
