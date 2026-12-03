package com.boost.classic.core.engine

import java.util.UUID

/**
 * Represents a folded paper card with a unique ID and secret actor name.
 * Even though 3 cards share the same actor name, their IDs are unique.
 */
data class Card(
    val id: String = UUID.randomUUID().toString(),
    val actorName: String
)

/**
 * Represents a player in the match.
 */
data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val cards: List<Card> = emptyList(),
    val seatPosition: Int = 0,
    val isReady: Boolean = false,
    val isConnected: Boolean = true
) {
    /**
     * Checks if this player has collected three identical actor names.
     */
    fun hasThreeMatchingCards(): Boolean {
        if (cards.size < 3) return false
        val counts = cards.groupingBy { it.actorName }.eachCount()
        return counts.values.any { it >= 3 }
    }

    /**
     * Returns the actor name that has 3 matching cards, or null.
     */
    fun getWinningActorName(): String? {
        val counts = cards.groupingBy { it.actorName }.eachCount()
        return counts.entries.firstOrNull { it.value >= 3 }?.key
    }
}

/**
 * State transitions for the game.
 */
enum class GamePhase {
    SETUP,
    DEALING,
    TURN_ACTIVE,         // Current turn player is inspecting their hand & picking card to pass
    HANDOFF_PRIVACY,     // Local pass-the-phone privacy shield before next player takes phone
    BOOST_DECLARED,      // Someone declared BOOST! Gameplay is paused
    STACKING,            // Hand stacking phase
    FINISHED,            // Match over, results available
    CANCELLED
}

/**
 * Full immutable snapshot of the game.
 */
data class GameState(
    val players: List<Player> = emptyList(),
    val roundNumber: Int = 1,
    val boostTokenHolderIndex: Int = 0,
    val boostTokenReceivedRound: Int = 1,
    val currentTurnPlayerIndex: Int = 0,
    val startingPlayerIndexForRound: Int = 0,
    val passesCompletedInCurrentRound: Int = 0,
    val pendingTransferCard: Card? = null,
    val phase: GamePhase = GamePhase.SETUP,
    val winnerPlayerId: String? = null,
    val winningActorName: String? = null,
    val handStackOrder: List<String> = emptyList(), // Player IDs in order of hand placement
    val statusMessage: String = ""
) {
    val totalPlayers: Int get() = players.size

    fun getPlayer(playerId: String): Player? = players.find { it.id == playerId }
    
    fun getCurrentPlayer(): Player = players[currentTurnPlayerIndex]

    fun getBoostTokenHolder(): Player = players[boostTokenHolderIndex]

    /**
     * The BOOST token is locked for any player's first round holding it.
     * It unlocks starting from their subsequent round.
     */
    fun isBoostTokenLocked(): Boolean = roundNumber <= boostTokenReceivedRound

    /**
     * Shouting BOOST is locked only during Round 1 of each match.
     * Starting from Round 2, any player with 3 matching cards can shout BOOST
     * even if the BOOST token was passed to a new holder.
     */
    fun isBoostShoutLocked(): Boolean = roundNumber <= 1

    fun getWinner(): Player? = winnerPlayerId?.let { id -> players.find { it.id == id } }

    fun getRankedPlayers(): List<Player> {
        val rankedList = handStackOrder.mapNotNull { id -> players.find { it.id == id } }
        val unranked = players.filter { it.id !in handStackOrder }
        return rankedList + unranked
    }
}

/**
 * Player tournament score tracking across multiple matches.
 */
data class PlayerScore(
    val playerId: String,
    val playerName: String,
    val totalPoints: Int = 0,
    val matchesWon: Int = 0,
    val matchRankings: List<Int> = emptyList()
)

/**
 * Multi-match tournament state and scoring.
 */
data class TournamentState(
    val totalMatches: Int = 1,
    val currentMatchNumber: Int = 1,
    val scores: Map<String, PlayerScore> = emptyMap(),
    val isTournamentFinished: Boolean = false
) {
    fun getLeaderboard(): List<PlayerScore> {
        return scores.values.sortedWith(
            compareByDescending<PlayerScore> { it.totalPoints }
                .thenByDescending { it.matchesWon }
        )
    }

    companion object {
        /**
         * Calculates points based on authentic BOOST game scoring:
         * Highest score is N * 100 for N players (e.g. 400 for 4 players, 500 for 5 players).
         * - 1st place (BOOST shouter): N * 100
         * - 2nd place (first to stack): (N - 1) * 100
         * - 3rd place: (N - 2) * 100
         * - Last place (placed hand on top): 100 points
         */
        fun calculatePointsForRank(rank: Int, totalPlayers: Int = 4): Int {
            val pts = (totalPlayers - rank + 1) * 100
            return if (pts >= 100) pts else 100
        }
    }
}
