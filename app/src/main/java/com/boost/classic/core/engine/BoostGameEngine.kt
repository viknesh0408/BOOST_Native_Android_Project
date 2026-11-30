package com.boost.classic.core.engine

import kotlin.random.Random

/**
 * Pure Game Engine implementing the authoritative BOOST game rules.
 * Preserves the original Tamil childhood game mechanics:
 * - 3 identical cards per actor
 * - Sequential card passing clockwise
 * - Rotating BOOST token each round
 * - Immediate matching-name winner detection
 * - Hand stacking order and ranking
 */
class BoostGameEngine(
    private val random: Random = Random.Default
) {

    /**
     * Initializes a new match with 4-10 players and deals 3 cards to each player.
     * The BOOST token initially belongs to Player 0.
     */
    fun startNewGame(
        playerNames: List<String>,
        actorNames: List<String>,
        customPlayerIds: List<String>? = null,
        initialBoostTokenHolderIndex: Int = 0
    ): GameState {
        val validation = RulesValidator.validateSetup(playerNames, actorNames)
        if (validation is RulesValidator.ValidationResult.Invalid) {
            throw IllegalArgumentException(validation.reason)
        }

        val cleanPlayers = playerNames.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanActors = actorNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val numPlayers = cleanPlayers.size

        // Select numPlayers actors
        val chosenActors = cleanActors.shuffled(random).take(numPlayers)

        // Create 3 identical cards for each chosen actor
        val fullDeck = mutableListOf<Card>()
        chosenActors.forEachIndexed { actorIdx, actorName ->
            repeat(RulesValidator.CARDS_PER_ACTOR) { copyIdx ->
                fullDeck.add(Card(id = "card_${actorIdx}_${copyIdx}_${System.currentTimeMillis()}_${random.nextInt(10000)}", actorName = actorName))
            }
        }

        fullDeck.shuffle(random)

        // Deal 3 cards to each player
        val players = cleanPlayers.mapIndexed { index, name ->
            val pId = customPlayerIds?.getOrNull(index) ?: "player_$index"
            val dealtCards = mutableListOf<Card>()
            repeat(RulesValidator.CARDS_PER_PLAYER) {
                dealtCards.add(fullDeck.removeAt(0))
            }
            Player(
                id = pId,
                name = name,
                cards = dealtCards,
                seatPosition = index,
                isReady = true,
                isConnected = true
            )
        }

        // Check if anyone was dealt 3 matching cards immediately
        val luckyWinner = players.find { it.hasThreeMatchingCards() }
        val startHolder = (initialBoostTokenHolderIndex % numPlayers + numPlayers) % numPlayers

        return GameState(
            players = players,
            roundNumber = 1,
            boostTokenHolderIndex = startHolder,
            currentTurnPlayerIndex = startHolder,
            startingPlayerIndexForRound = startHolder,
            passesCompletedInCurrentRound = 0,
            pendingTransferCard = null,
            phase = if (luckyWinner != null) GamePhase.TURN_ACTIVE else GamePhase.TURN_ACTIVE,
            winnerPlayerId = null,
            winningActorName = null,
            handStackOrder = emptyList(),
            statusMessage = "Round 1 started. ${players[startHolder].name} holds the BOOST token."
        )
    }

    /**
     * Executes sequential card passing.
     * Player at currentTurnPlayerIndex secretly passes cardId to the next clockwise player.
     */
    fun passCard(
        currentState: GameState,
        passingPlayerId: String,
        cardId: String
    ): GameState {
        val validation = RulesValidator.validateCardPass(currentState, passingPlayerId, cardId)
        if (validation is RulesValidator.ValidationResult.Invalid) {
            throw IllegalArgumentException(validation.reason)
        }

        val numPlayers = currentState.totalPlayers
        val currentIdx = currentState.currentTurnPlayerIndex
        val passingPlayer = currentState.players[currentIdx]
        val nextIdx = (currentIdx + 1) % numPlayers
        val receivingPlayer = currentState.players[nextIdx]

        val cardToPass = passingPlayer.cards.first { it.id == cardId }

        // Transfer card from current to next
        val updatedPassingCards = passingPlayer.cards.filter { it.id != cardId }
        val updatedReceivingCards = receivingPlayer.cards + cardToPass

        val updatedPlayers = currentState.players.mapIndexed { idx, player ->
            when (idx) {
                currentIdx -> player.copy(cards = updatedPassingCards)
                nextIdx -> player.copy(cards = updatedReceivingCards)
                else -> player
            }
        }

        val newPassCount = currentState.passesCompletedInCurrentRound + 1
        val roundFinished = newPassCount >= numPlayers

        return if (roundFinished) {
            // All players in this round have passed a card sequentially!
            // Rotate the BOOST token to the next player
            val nextBoostHolder = (currentState.boostTokenHolderIndex + 1) % numPlayers
            val nextRound = currentState.roundNumber + 1
            val nextRoundStarter = nextBoostHolder // Next round starts at the new token holder

            currentState.copy(
                players = updatedPlayers,
                roundNumber = nextRound,
                boostTokenHolderIndex = nextBoostHolder,
                currentTurnPlayerIndex = nextRoundStarter,
                startingPlayerIndexForRound = nextRoundStarter,
                passesCompletedInCurrentRound = 0,
                pendingTransferCard = cardToPass,
                phase = GamePhase.HANDOFF_PRIVACY,
                statusMessage = "Round ${currentState.roundNumber} complete! BOOST token passed to ${updatedPlayers[nextBoostHolder].name}."
            )
        } else {
            // Next player in sequence takes their turn
            currentState.copy(
                players = updatedPlayers,
                currentTurnPlayerIndex = nextIdx,
                passesCompletedInCurrentRound = newPassCount,
                pendingTransferCard = cardToPass,
                phase = GamePhase.HANDOFF_PRIVACY,
                statusMessage = "${passingPlayer.name} passed a secret card to ${receivingPlayer.name}."
            )
        }
    }

    /**
     * Confirms that the device has been handed to the next player privately.
     */
    fun confirmHandoff(currentState: GameState): GameState {
        if (currentState.phase != GamePhase.HANDOFF_PRIVACY) {
            return currentState
        }
        return currentState.copy(
            phase = GamePhase.TURN_ACTIVE,
            pendingTransferCard = null
        )
    }

    /**
     * Declares BOOST when a player has collected 3 identical cards.
     * Halts all regular gameplay immediately.
     */
    fun declareBoost(
        currentState: GameState,
        playerId: String
    ): GameState {
        val validation = RulesValidator.validateBoostDeclaration(currentState, playerId)
        if (validation is RulesValidator.ValidationResult.Invalid) {
            throw IllegalArgumentException(validation.reason)
        }

        val player = currentState.getPlayer(playerId)!!
        val winningActor = player.getWinningActorName() ?: "Matching Actor"

        return currentState.copy(
            phase = GamePhase.BOOST_DECLARED,
            winnerPlayerId = playerId,
            winningActorName = winningActor,
            handStackOrder = listOf(playerId), // Winner stacks hand first
            statusMessage = "BOOST! ${player.name} collected all three $winningActor cards!"
        )
    }

    /**
     * Records a player's hand stack in order.
     */
    fun submitHandStack(
        currentState: GameState,
        playerId: String
    ): GameState {
        val validation = RulesValidator.validateHandStack(currentState, playerId)
        if (validation is RulesValidator.ValidationResult.Invalid) {
            throw IllegalArgumentException(validation.reason)
        }

        val newStack = currentState.handStackOrder + playerId
        val allStacked = newStack.size >= currentState.totalPlayers

        return currentState.copy(
            handStackOrder = newStack,
            phase = if (allStacked) GamePhase.FINISHED else GamePhase.STACKING,
            statusMessage = if (allStacked) "Match complete!" else "${currentState.getPlayer(playerId)?.name} placed hand (${newStack.size}/${currentState.totalPlayers})."
        )
    }
}
