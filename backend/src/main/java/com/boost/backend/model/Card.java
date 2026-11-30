package com.boost.backend.model;

import java.util.Objects;

/**
 * Secret folded paper card with unique ID.
 */
public class Card {
    private final String id;
    private final String actorName;

    public Card(String id, String actorName) {
        this.id = id;
        this.actorName = actorName;
    }

    public String getId() {
        return id;
    }

    public String getActorName() {
        return actorName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return Objects.equals(id, card.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
