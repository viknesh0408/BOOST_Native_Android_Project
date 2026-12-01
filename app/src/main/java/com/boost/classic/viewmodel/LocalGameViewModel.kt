package com.boost.classic.viewmodel

import androidx.lifecycle.ViewModel
import com.boost.classic.core.engine.BoostGameEngine
import com.boost.classic.core.engine.Card
import com.boost.classic.core.engine.GamePhase
import com.boost.classic.core.engine.GameState
import com.boost.classic.core.engine.PlayerScore
import com.boost.classic.core.engine.TournamentState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalGameViewModel(
    private val engine: BoostGameEngine = BoostGameEngine()
) : ViewModel() {

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val _tournamentState = MutableStateFlow(TournamentState())
    val tournamentState: StateFlow<TournamentState> = _tournamentState.asStateFlow()

    private val _isTamil = MutableStateFlow(false) // Default to English; user can toggle to Tamil anytime
    val isTamil: StateFlow<Boolean> = _isTamil.asStateFlow()

    private val _selectedCardId = MutableStateFlow<String?>(null)
    val selectedCardId: StateFlow<String?> = _selectedCardId.asStateFlow()

    private val _isBoostTokenSelected = MutableStateFlow(false)
    val isBoostTokenSelected: StateFlow<Boolean> = _isBoostTokenSelected.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var cachedPlayerNames: List<String> = emptyList()
    private var cachedActorNames: List<String> = emptyList()

    val defaultTamilActors = listOf(
        "Ajith", "Vijay", "Rajinikanth", "Kamal",
        "Suriya", "Vikram", "Dhanush", "Karthi",
        "Vijay Sethupathi", "Sivakarthikeyan"
    )

    fun toggleLanguage() {
        _isTamil.value = !_isTamil.value
    }

    fun setLanguage(tamil: Boolean) {
        _isTamil.value = tamil
    }

    fun startTournament(playerNames: List<String>, actorNames: List<String>, totalMatches: Int) {
        try {
            cachedPlayerNames = playerNames
            cachedActorNames = actorNames

            val state = engine.startNewGame(playerNames, actorNames)
            _gameState.value = state
            _selectedCardId.value = null
            _errorMessage.value = null

            // Initialize player scores for tournament
            val initialScores = state.players.associate { player ->
                player.id to PlayerScore(
                    playerId = player.id,
                    playerName = player.name,
                    totalPoints = 0,
                    matchesWon = 0,
                    matchRankings = emptyList()
                )
            }

            _tournamentState.value = TournamentState(
                totalMatches = totalMatches.coerceAtLeast(1),
                currentMatchNumber = 1,
                scores = initialScores,
                isTournamentFinished = false
            )
            _selectedCardId.value = null
            _isBoostTokenSelected.value = false
        } catch (e: Exception) {
            _errorMessage.value = e.message
        }
    }

    fun startMatch(playerNames: List<String>, actorNames: List<String>) {
        startTournament(playerNames, actorNames, 1)
    }

    fun toggleBoostTokenSelection() {
        val state = _gameState.value ?: return
        if (state.isBoostTokenLocked()) return // Locked for 1st round holding token
        val newValue = !_isBoostTokenSelected.value
        _isBoostTokenSelected.value = newValue
        if (newValue) {
            _selectedCardId.value = null // Only 1 paper can be passed per turn
        }
    }

    fun selectCard(cardId: String) {
        if (_selectedCardId.value == cardId) {
            _selectedCardId.value = null
        } else {
            _selectedCardId.value = cardId
            _isBoostTokenSelected.value = false // Only 1 paper can be passed per turn
        }
    }

    fun passSelectedCard() {
        val currentState = _gameState.value ?: return
        val cardId = _selectedCardId.value
        val currentPlayer = currentState.getCurrentPlayer()
        val isHolder = currentState.boostTokenHolderIndex == currentState.currentTurnPlayerIndex
        val passToken = isHolder && _isBoostTokenSelected.value

        if (cardId == null && !passToken) return

        try {
            val updated = engine.passCard(
                currentState = currentState,
                passingPlayerId = currentPlayer.id,
                cardId = cardId,
                passBoostToken = passToken
            )
            _gameState.value = updated
            _selectedCardId.value = null
            _isBoostTokenSelected.value = false
            _errorMessage.value = null
        } catch (e: Exception) {
            _errorMessage.value = e.message
        }
    }

    fun confirmHandoff() {
        val currentState = _gameState.value ?: return
        _gameState.value = engine.confirmHandoff(currentState)
        _selectedCardId.value = null
        _isBoostTokenSelected.value = false
    }

    fun declareBoost(playerId: String) {
        val currentState = _gameState.value ?: return
        try {
            val updated = engine.declareBoost(currentState, playerId)
            _gameState.value = updated
            _errorMessage.value = null
        } catch (e: Exception) {
            _errorMessage.value = e.message
        }
    }

    fun submitHandStack(playerId: String) {
        val currentState = _gameState.value ?: return
        try {
            val updated = engine.submitHandStack(currentState, playerId)
            _gameState.value = updated
            _errorMessage.value = null

            // If match completed, record tournament points
            if (updated.phase == GamePhase.FINISHED) {
                recordMatchResult(updated)
            }
        } catch (e: Exception) {
            _errorMessage.value = e.message
        }
    }

    private fun recordMatchResult(state: GameState) {
        val rankedPlayers = state.getRankedPlayers()
        val currentTournament = _tournamentState.value
        val updatedScores = currentTournament.scores.toMutableMap()

        rankedPlayers.forEachIndexed { index, player ->
            val rank = index + 1
            val pointsEarned = TournamentState.calculatePointsForRank(rank, state.totalPlayers)
            val currentScore = updatedScores[player.id] ?: PlayerScore(player.id, player.name)

            updatedScores[player.id] = currentScore.copy(
                totalPoints = currentScore.totalPoints + pointsEarned,
                matchesWon = if (rank == 1) currentScore.matchesWon + 1 else currentScore.matchesWon,
                matchRankings = currentScore.matchRankings + rank
            )
        }

        val isFinished = currentTournament.currentMatchNumber >= currentTournament.totalMatches
        _tournamentState.value = currentTournament.copy(
            scores = updatedScores,
            isTournamentFinished = isFinished
        )
    }

    fun startNextMatch() {
        val currentTournament = _tournamentState.value
        if (currentTournament.currentMatchNumber < currentTournament.totalMatches) {
            val nextMatchNumber = currentTournament.currentMatchNumber + 1
            _tournamentState.value = currentTournament.copy(
                currentMatchNumber = nextMatchNumber
            )

            // On Match 2, BOOST token starts with Player 2 (index 1)
            // On Match M, BOOST token starts with Player (M - 1) % N
            val numPlayers = cachedPlayerNames.size
            val nextMatchStarterIndex = if (numPlayers > 0) (nextMatchNumber - 1) % numPlayers else 0

            val state = engine.startNewGame(
                playerNames = cachedPlayerNames,
                actorNames = cachedActorNames,
                initialBoostTokenHolderIndex = nextMatchStarterIndex
            )
            _gameState.value = state
            _selectedCardId.value = null
            _errorMessage.value = null
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun returnToMenu() {
        _gameState.value = null
        _tournamentState.value = TournamentState()
        _selectedCardId.value = null
        _errorMessage.value = null
    }
}
