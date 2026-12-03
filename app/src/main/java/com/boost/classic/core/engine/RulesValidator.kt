package com.boost.classic.core.engine

object RulesValidator {
    const val MIN_PLAYERS = 3
    const val MAX_PLAYERS = 10
    const val CARDS_PER_ACTOR = 3
    const val CARDS_PER_PLAYER = 3

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Invalid(val reason: String) : ValidationResult()
    }

    fun validateSetup(playerNames: List<String>, actorNames: List<String>): ValidationResult {
        val cleanPlayers = playerNames.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanPlayers.size < MIN_PLAYERS) {
            return ValidationResult.Invalid("Minimum $MIN_PLAYERS players required.")
        }
        if (cleanPlayers.size > MAX_PLAYERS) {
            return ValidationResult.Invalid("Maximum $MAX_PLAYERS players allowed.")
        }
        val cleanActors = actorNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanActors.size < cleanPlayers.size) {
            return ValidationResult.Invalid("Need at least ${cleanPlayers.size} unique actor names for ${cleanPlayers.size} players.")
        }
        return ValidationResult.Valid
    }

    fun validateCardPass(
        state: GameState,
        playerId: String,
        cardId: String
    ): ValidationResult {
        if (state.phase != GamePhase.TURN_ACTIVE) {
            return ValidationResult.Invalid("Cannot pass card when phase is ${state.phase}.")
        }
        val currentPlayer = state.getCurrentPlayer()
        if (currentPlayer.id != playerId) {
            return ValidationResult.Invalid("It is not player ${playerId}'s turn (current is ${currentPlayer.name}).")
        }
        val card = currentPlayer.cards.find { it.id == cardId }
            ?: return ValidationResult.Invalid("Card $cardId not in player's hand.")

        return ValidationResult.Valid
    }

    fun validateBoostDeclaration(
        state: GameState,
        playerId: String
    ): ValidationResult {
        if (state.phase != GamePhase.TURN_ACTIVE && state.phase != GamePhase.HANDOFF_PRIVACY) {
            return ValidationResult.Invalid("Cannot declare BOOST during ${state.phase}.")
        }

        // Shouting BOOST is locked only during Round 1 of each match.
        // Starting from Round 2, any player with 3 matching cards can shout BOOST
        // even if the BOOST token was just passed to a new holder.
        if (state.isBoostShoutLocked()) {
            return ValidationResult.Invalid("Cannot shout BOOST during Round 1! Complete Round 1 to unlock BOOST.")
        }

        val player = state.getPlayer(playerId)
            ?: return ValidationResult.Invalid("Player not found in game.")

        if (!player.hasThreeMatchingCards()) {
            return ValidationResult.Invalid("${player.name} does not have 3 matching actor cards.")
        }
        return ValidationResult.Valid
    }

    fun validateHandStack(
        state: GameState,
        playerId: String
    ): ValidationResult {
        if (state.phase != GamePhase.BOOST_DECLARED && state.phase != GamePhase.STACKING) {
            return ValidationResult.Invalid("Hand stacking not open in phase ${state.phase}.")
        }
        if (state.handStackOrder.contains(playerId)) {
            return ValidationResult.Invalid("Player $playerId has already stacked their hand.")
        }
        if (state.players.none { it.id == playerId }) {
            return ValidationResult.Invalid("Player $playerId is not part of this room.")
        }
        return ValidationResult.Valid
    }
}
