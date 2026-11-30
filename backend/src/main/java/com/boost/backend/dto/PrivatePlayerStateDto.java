package com.boost.backend.dto;

import com.boost.backend.model.Card;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Secret cards sent strictly to the authenticated player.
 */
public class PrivatePlayerStateDto {
    private String playerId;
    private List<CardDto> secretCards;
    private boolean hasThreeMatchingCards;
    private String winningActorName;

    public static class CardDto {
        private String id;
        private String actorName;

        public CardDto(String id, String actorName) {
            this.id = id;
            this.actorName = actorName;
        }

        public String getId() { return id; }
        public String getActorName() { return actorName; }
    }

    public static PrivatePlayerStateDto fromCards(String playerId, List<Card> cards, boolean hasMatch, String winningActor) {
        PrivatePlayerStateDto dto = new PrivatePlayerStateDto();
        dto.playerId = playerId;
        dto.secretCards = cards.stream()
                .map(c -> new CardDto(c.getId(), c.getActorName()))
                .collect(Collectors.toList());
        dto.hasThreeMatchingCards = hasMatch;
        dto.winningActorName = winningActor;
        return dto;
    }

    public String getPlayerId() { return playerId; }
    public List<CardDto> getSecretCards() { return secretCards; }
    public boolean isHasThreeMatchingCards() { return hasThreeMatchingCards; }
    public String getWinningActorName() { return winningActorName; }
}
