package com.boost.backend.dto;

public class QuickReactionDto {
    private String sessionToken;
    private String senderId;
    private String senderName;
    private String emoji;
    private String label;
    private long timestamp;

    public QuickReactionDto() {}

    public QuickReactionDto(String senderId, String senderName, String emoji, String label, long timestamp) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.emoji = emoji;
        this.label = label;
        this.timestamp = timestamp;
    }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
