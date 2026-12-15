package com.boost.backend.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Player {
    private final String id;
    private final String displayName;
    private final String sessionToken;
    private String clientId;
    private int seatPosition;
    private boolean isReady;
    private boolean isConnected;
    private boolean isBot;
    private int totalScore;
    private volatile long lastActiveAt;
    private final List<Card> cards = new ArrayList<>();

    public Player(String id, String displayName, String sessionToken, int seatPosition) {
        this.id = id;
        this.displayName = displayName;
        this.sessionToken = sessionToken;
        this.seatPosition = seatPosition;
        this.isReady = false;
        this.isConnected = true;
        this.lastActiveAt = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSessionToken() {
        return sessionToken;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public int getSeatPosition() {
        return seatPosition;
    }

    public void setSeatPosition(int seatPosition) {
        this.seatPosition = seatPosition;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        isReady = ready;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void setConnected(boolean connected) {
        isConnected = connected;
    }

    public boolean isBot() {
        return isBot;
    }

    public void setBot(boolean bot) {
        isBot = bot;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public void addScore(int points) {
        this.totalScore += points;
    }

    public long getLastActiveAt() {
        return lastActiveAt;
    }

    public void touchActivity() {
        this.lastActiveAt = System.currentTimeMillis();
    }

    public synchronized List<Card> getCards() {
        return Collections.unmodifiableList(new ArrayList<>(cards));
    }

    public synchronized void setCards(List<Card> newCards) {
        this.cards.clear();
        if (newCards != null) {
            this.cards.addAll(newCards);
        }
    }

    public synchronized void addCard(Card card) {
        this.cards.add(card);
    }

    public synchronized boolean removeCardById(String cardId) {
        return this.cards.removeIf(c -> c.getId().equals(cardId));
    }

    public synchronized Card findCardById(String cardId) {
        return this.cards.stream()
                .filter(c -> c.getId().equals(cardId))
                .findFirst()
                .orElse(null);
    }

    public synchronized boolean hasThreeMatchingCards() {
        if (cards.size() < 3) return false;
        Map<String, Long> counts = cards.stream()
                .collect(Collectors.groupingBy(Card::getActorName, Collectors.counting()));
        return counts.values().stream().anyMatch(count -> count >= 3);
    }

    public synchronized String getWinningActorName() {
        Map<String, Long> counts = cards.stream()
                .collect(Collectors.groupingBy(Card::getActorName, Collectors.counting()));
        return counts.entrySet().stream()
                .filter(e -> e.getValue() >= 3)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }
}
