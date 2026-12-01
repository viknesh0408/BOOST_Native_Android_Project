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
     * Executes sequential card and/or BOOST token passing.
     * Player at currentTurnPlayerIndex can pass a card, the BOOST token, or both to the next clockwise player.
     * The BOOST token does NOT automatically rotate; it only transfers when the holder explicitly passes it.
     */
    fun passCard(
        currentState: GameState,
        passingPlayerId: String,
        cardId: String?,
        passBoostToken: Boolean = false
    ): GameState {
        val currentIdx = currentState.currentTurnPlayerIndex
        val passingPlayer = currentState.players[currentIdx]

        if (currentState.phase != GamePhase.TURN_ACTIVE) {
            throw IllegalArgumentException("Cannot pass when game phase is ${currentState.phase}")
        }
        if (passingPlayer.id != passingPlayerId) {
            throw IllegalArgumentException("It is not ${passingPlayerId}'s turn (current is ${passingPlayer.name}).")
        }
        if (cardId == null && !passBoostToken) {
            throw IllegalArgumentException("Must select either an actor card or the BOOST token to pass.")
        }
        if (cardId != null && passBoostToken) {
            throw IllegalArgumentException("You can only pass ONE paper per turn: either an actor card or the BOOST token!")
        }
        if (passBoostToken && currentState.boostTokenHolderIndex != currentIdx) {
            throw IllegalArgumentException("Only the player holding the BOOST token can pass it.")
        }
        if (passBoostToken && currentState.isBoostTokenLocked()) {
            throw IllegalArgumentException("The BOOST token is locked for your 1st round holding it! You can pass it starting from your next round.")
        }

        val numPlayers = currentState.totalPlayers
        val nextIdx = (currentIdx + 1) % numPlayers
        val receivingPlayer = currentState.players[nextIdx]

        var cardToPass: Card? = null
        var updatedPassingCards = passingPlayer.cards
        var updatedReceivingCards = receivingPlayer.cards

        if (cardId != null) {
            val validation = RulesValidator.validateCardPass(currentState, passingPlayerId, cardId)
            if (validation is RulesValidator.ValidationResult.Invalid) {
                throw IllegalArgumentException(validation.reason)
            }
            cardToPass = passingPlayer.cards.first { it.id == cardId }
            updatedPassingCards = passingPlayer.cards.filter { it.id != cardId }
            updatedReceivingCards = receivingPlayer.cards + cardToPass
        }

        val updatedPlayers = currentState.players.mapIndexed { idx, player ->
            when (idx) {
                currentIdx -> player.copy(cards = updatedPassingCards)
                nextIdx -> player.copy(cards = updatedReceivingCards)
                else -> player
            }
        }

        // BOOST token only transfers if explicitly passed by holder; otherwise retained in hand
        val isTransferringToken = passBoostToken && currentState.boostTokenHolderIndex == currentIdx
        val newBoostHolder = if (isTransferringToken) {
            nextIdx
        } else {
            currentState.boostTokenHolderIndex
        }

        // When the BOOST token transfers to a new player, a fresh full-circle round starts from that new holder (0/N).
        // The token only unlocks once play goes all the way around and returns to that holder (N passes).
        val newPassCount = if (isTransferringToken) 0 else currentState.passesCompletedInCurrentRound + 1
        val roundFinished = !isTransferringToken && newPassCount >= numPlayers
        val nextRound = currentState.roundNumber + 1

        val newBoostTokenReceivedRound = if (isTransferringToken) {
            currentState.roundNumber
        } else {
            currentState.boostTokenReceivedRound
        }

        val statusMsg = when {
            cardToPass != null && passBoostToken ->
                "${passingPlayer.name} passed a card and the ☕ BOOST token to ${receivingPlayer.name}."
            passBoostToken ->
                "${passingPlayer.name} passed the ☕ BOOST token to ${receivingPlayer.name}."
            else ->
                "${passingPlayer.name} passed a secret card to ${receivingPlayer.name}."
        }

        return if (roundFinished) {
            currentState.copy(
                players = updatedPlayers,
                roundNumber = nextRound,
                boostTokenHolderIndex = newBoostHolder,
                boostTokenReceivedRound = newBoostTokenReceivedRound,
                currentTurnPlayerIndex = nextIdx,
                startingPlayerIndexForRound = nextIdx,
                passesCompletedInCurrentRound = 0,
                pendingTransferCard = cardToPass,
                phase = GamePhase.HANDOFF_PRIVACY,
                statusMessage = "Round ${currentState.roundNumber} complete! $statusMsg"
            )
        } else {
            currentState.copy(
                players = updatedPlayers,
                currentTurnPlayerIndex = nextIdx,
                boostTokenHolderIndex = newBoostHolder,
                boostTokenReceivedRound = newBoostTokenReceivedRound,
                passesCompletedInCurrentRound = newPassCount,
                pendingTransferCard = cardToPass,
                phase = GamePhase.HANDOFF_PRIVACY,
                statusMessage = statusMsg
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
