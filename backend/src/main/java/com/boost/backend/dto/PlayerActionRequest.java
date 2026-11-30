package com.boost.backend.dto;

public class PlayerActionRequest {
    private String sessionToken;
    private String cardId;

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }
    public String getCardId() { return cardId; }
    public void setCardId(String cardId) { this.cardId = cardId; }
}
