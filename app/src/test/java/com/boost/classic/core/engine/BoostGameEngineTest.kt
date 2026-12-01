package com.boost.classic.core.engine

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class BoostGameEngineTest {

    private lateinit var engine: BoostGameEngine
    private val standardActors = listOf(
        "Ajith", "Vijay", "Rajinikanth", "Kamal",
        "Suriya", "Vikram", "Dhanush", "Karthi",
        "Vijay Sethupathi", "Sivakarthikeyan"
    )

    @Before
    fun setup() {
        // Use seeded random for predictable testing where appropriate
        engine = BoostGameEngine(Random(42))
    }

    @Test
    fun testMatch2_InitialBoostTokenPassesToPlayer2() {
        val playerNames = listOf("Player 1", "Player 2", "Player 3", "Player 4")
        
        // Match 1: initial token starts at index 0 (Player 1)
        val match1State = engine.startNewGame(playerNames, standardActors, initialBoostTokenHolderIndex = 0)
        assertEquals(0, match1State.boostTokenHolderIndex)
        assertEquals("Player 1", match1State.getBoostTokenHolder().name)
        assertEquals(0, match1State.currentTurnPlayerIndex)

        // Match 2: initial token passes to next player: index 1 (Player 2)
        val match2State = engine.startNewGame(playerNames, standardActors, initialBoostTokenHolderIndex = 1)
        assertEquals(1, match2State.boostTokenHolderIndex)
        assertEquals("Player 2", match2State.getBoostTokenHolder().name)
        assertEquals(1, match2State.currentTurnPlayerIndex)

        // Match 3: index 2 (Player 3)
        val match3State = engine.startNewGame(playerNames, standardActors, initialBoostTokenHolderIndex = 2)
        assertEquals(2, match3State.boostTokenHolderIndex)
        assertEquals("Player 3", match3State.getBoostTokenHolder().name)

        // Match 4: index 3 (Player 4)
        val match4State = engine.startNewGame(playerNames, standardActors, initialBoostTokenHolderIndex = 3)
        assertEquals(3, match4State.boostTokenHolderIndex)
        assertEquals("Player 4", match4State.getBoostTokenHolder().name)

        // Match 5: wraps around to index 0 (Player 1)
        val match5State = engine.startNewGame(playerNames, standardActors, initialBoostTokenHolderIndex = 4)
        assertEquals(0, match5State.boostTokenHolderIndex)
        assertEquals("Player 1", match5State.getBoostTokenHolder().name)
    }

    @Test
    fun testInitialization_FourPlayers() {
        val playerNames = listOf("Aravind", "Bala", "Chandru", "Dinesh")
        val state = engine.startNewGame(playerNames, standardActors)

        assertEquals(4, state.totalPlayers)
        assertEquals(1, state.roundNumber)
        assertEquals(0, state.boostTokenHolderIndex)
        assertEquals(0, state.currentTurnPlayerIndex)
        assertEquals(GamePhase.TURN_ACTIVE, state.phase)

        // Verify each player has exactly 3 cards
        state.players.forEach { player ->
            assertEquals("Player ${player.name} should have 3 cards", 3, player.cards.size)
        }

        // Verify all 12 cards have 3 copies per actor
        val allCards = state.players.flatMap { it.cards }
        assertEquals(12, allCards.size)
        val actorCounts = allCards.groupingBy { it.actorName }.eachCount()
        assertEquals(4, actorCounts.size) // 4 actors chosen
        actorCounts.values.forEach { count ->
            assertEquals(3, count) // Exactly 3 copies of each actor
        }
    }

    @Test
    fun testInitialization_TenPlayers() {
        val playerNames = (1..10).map { "Player $it" }
        val state = engine.startNewGame(playerNames, standardActors)

        assertEquals(10, state.totalPlayers)
        val allCards = state.players.flatMap { it.cards }
        assertEquals(30, allCards.size)
        val actorCounts = allCards.groupingBy { it.actorName }.eachCount()
        assertEquals(10, actorCounts.size)
        actorCounts.values.forEach { count ->
            assertEquals(3, count)
        }
    }

    @Test
    fun testInitialization_ThreePlayers() {
        val playerNames = listOf("Aravind", "Bala", "Chandru")
        val state = engine.startNewGame(playerNames, standardActors)

        assertEquals(3, state.totalPlayers)
        assertEquals(1, state.roundNumber)
        assertEquals(0, state.boostTokenHolderIndex)
        assertEquals(3, state.players.size)

        // 3 players * 3 cards = 9 cards, 3 actors chosen, 3 copies each
        val allCards = state.players.flatMap { it.cards }
        assertEquals(9, allCards.size)
        val actorCounts = allCards.groupingBy { it.actorName }.eachCount()
        assertEquals(3, actorCounts.size)
        actorCounts.values.forEach { count ->
            assertEquals(3, count)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInitialization_LessThanThreePlayers_ThrowsException() {
        val playerNames = listOf("P1", "P2") // 2 players is invalid
        engine.startNewGame(playerNames, standardActors)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInitialization_MoreThanTenPlayers_ThrowsException() {
        val playerNames = (1..11).map { "Player $it" }
        engine.startNewGame(playerNames, standardActors)
    }

    @Test
    fun testSequentialPassing_ClockwiseThroughAllPlayers() {
        val playerNames = listOf("P0", "P1", "P2", "P3")
        var state = engine.startNewGame(playerNames, standardActors)

        assertEquals(0, state.currentTurnPlayerIndex)
        assertEquals(0, state.boostTokenHolderIndex)
        assertEquals(1, state.roundNumber)

        // Turn 1: Player 0 passes card (token locked in Round 1)
        val p0Card = state.players[0].cards.first()
        state = engine.passCard(state, state.players[0].id, p0Card.id, passBoostToken = false)

        assertEquals(GamePhase.HANDOFF_PRIVACY, state.phase)
        assertEquals(1, state.currentTurnPlayerIndex)
        assertEquals(0, state.boostTokenHolderIndex) // Retained by Player 0 in Round 1
        assertEquals(1, state.passesCompletedInCurrentRound)
        state = engine.confirmHandoff(state)
        assertEquals(GamePhase.TURN_ACTIVE, state.phase)

        // Turn 2: Player 1 passes card to Player 2
        val p1Card = state.players[1].cards.first()
        state = engine.passCard(state, state.players[1].id, p1Card.id, passBoostToken = false)
        state = engine.confirmHandoff(state)
        assertEquals(2, state.currentTurnPlayerIndex)
        assertEquals(0, state.boostTokenHolderIndex)
        assertEquals(2, state.passesCompletedInCurrentRound)

        // Turn 3: Player 2 passes card to Player 3
        val p2Card = state.players[2].cards.first()
        state = engine.passCard(state, state.players[2].id, p2Card.id)
        state = engine.confirmHandoff(state)
        assertEquals(3, state.currentTurnPlayerIndex)
        assertEquals(0, state.boostTokenHolderIndex)
        assertEquals(3, state.passesCompletedInCurrentRound)

        // Turn 4: Player 3 passes card to Player 0 (Round 1 completes!)
        val p3Card = state.players[3].cards.first()
        state = engine.passCard(state, state.players[3].id, p3Card.id)

        // Round increments to 2, turn proceeds to Player 0, token retained by Player 0
        assertEquals(2, state.roundNumber)
        assertEquals(0, state.boostTokenHolderIndex)
        assertEquals(0, state.currentTurnPlayerIndex)
        assertEquals(0, state.passesCompletedInCurrentRound)
    }

    @Test
    fun testBoostTokenLockedInRound1_UnlocksInRound2() {
        val playerNames = listOf("P0", "P1", "P2", "P3")
        var state = engine.startNewGame(playerNames, standardActors)

        assertEquals(1, state.roundNumber)
        assertEquals(0, state.boostTokenHolderIndex)

        // Attempting to pass BOOST token during Round 1 must be rejected
        val p0Card = state.players[0].cards.first()
        try {
            engine.passCard(state, state.players[0].id, cardId = null, passBoostToken = true)
            fail("Should reject passing BOOST token during Round 1")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("locked for your 1st round") == true)
        }

        // Passing regular actor card in Round 1 succeeds with token locked with Player 0
        state = engine.passCard(state, state.players[0].id, p0Card.id, passBoostToken = false)
        assertEquals(0, state.boostTokenHolderIndex)

        // Complete remaining passes of Round 1
        for (i in 1..3) {
            state = engine.confirmHandoff(state)
            val cur = state.getCurrentPlayer()
            state = engine.passCard(state, cur.id, cur.cards.first().id)
        }

        // Round 2 reached: BOOST token is now UNLOCKED
        assertEquals(2, state.roundNumber)
        assertEquals(0, state.boostTokenHolderIndex)
        state = engine.confirmHandoff(state)

        // In Round 2, Player 0 passes ONLY the BOOST token (1 paper per turn) to Player 1
        // Attempting to pass BOTH card + BOOST token at once must be rejected
        val p0CardRound2 = state.players[0].cards.first()
        try {
            engine.passCard(state, state.players[0].id, p0CardRound2.id, passBoostToken = true)
            fail("Should reject passing both actor card and BOOST token in the same turn")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("ONE paper per turn") == true)
        }

        state = engine.passCard(state, state.players[0].id, cardId = null, passBoostToken = true)
        assertEquals(1, state.boostTokenHolderIndex)
        // Player 0 now has 3 actor cards (no token) = 3 papers; Player 1 has 3 actor cards + 1 token = 4 papers (never 5!)
        assertEquals(3, state.players[0].cards.size)
        assertEquals(3, state.players[1].cards.size)
        state = engine.confirmHandoff(state)

        // For Player 1, Round 2 is their 1st round holding the token -> Attempting to pass must be rejected!
        assertTrue(state.isBoostTokenLocked())
        try {
            engine.passCard(state, state.players[1].id, cardId = null, passBoostToken = true)
            fail("Player 1 should not be able to pass BOOST token on their 1st round holding it")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("locked for your 1st round") == true)
        }

        // Player 1 passes normal card with token locked
        val p1Card = state.players[1].cards.first()
        state = engine.passCard(state, state.players[1].id, p1Card.id, passBoostToken = false)
        assertEquals(1, state.boostTokenHolderIndex)
        assertEquals(2, state.players[1].cards.size) // 2 actor cards + 1 BOOST token = 3 papers in hand!

        // Finish Player 1's full-circle round: P2 -> P3 -> P0 -> back to P1
        // After P3 -> P0, Round 2 is NOT over yet!
        state = engine.confirmHandoff(state) // P2
        state = engine.passCard(state, state.players[2].id, state.players[2].cards.first().id)
        state = engine.confirmHandoff(state) // P3
        state = engine.passCard(state, state.players[3].id, state.players[3].cards.first().id)
        assertEquals(2, state.roundNumber) // Still Round 2 at P0!
        assertTrue(state.isBoostTokenLocked())

        // P0 passes to P1 -> completes full circle back to P1 -> Round 3 & UNLOCKED!
        state = engine.confirmHandoff(state) // P0
        state = engine.passCard(state, state.players[0].id, state.players[0].cards.first().id)
        assertEquals(3, state.roundNumber)
        assertEquals(1, state.currentTurnPlayerIndex)
        state = engine.confirmHandoff(state) // Turn is at Player 1 in Round 3

        assertFalse(state.isBoostTokenLocked())
        state = engine.passCard(state, state.players[1].id, cardId = null, passBoostToken = true)
        assertEquals(2, state.boostTokenHolderIndex) // Successfully passed to Player 2!
        assertEquals(3, state.players[1].cards.size) // Back to 3 papers
        assertEquals(3, state.players[2].cards.size) // 3 actor cards + 1 BOOST token = 4 papers
    }

    @Test
    fun testSevenPlayerCircle_UnlocksOnlyWhenReturningToTokenHolder() {
        val sevenPlayers = (1..7).map { "Player $it" }
        var state = engine.startNewGame(sevenPlayers, standardActors)

        // Complete Round 1 (P1..P7 -> P1)
        for (i in 0 until 7) {
            val cur = state.getCurrentPlayer()
            state = engine.passCard(state, cur.id, cur.cards.first().id)
            state = engine.confirmHandoff(state)
        }
        assertEquals(2, state.roundNumber)
        assertFalse(state.isBoostTokenLocked())

        // P1 passes BOOST token to P2, P2 keeps/plays? Let's pass token from P1 -> P2
        state = engine.passCard(state, state.players[0].id, cardId = null, passBoostToken = true)
        state = engine.confirmHandoff(state)
        assertEquals(1, state.boostTokenHolderIndex) // P2
        assertTrue(state.isBoostTokenLocked())

        // Complete P2's full circle -> unlocks at P2 (Round 3)
        for (i in 0 until 7) {
            val cur = state.getCurrentPlayer()
            state = engine.passCard(state, cur.id, cur.cards.first().id)
            state = engine.confirmHandoff(state)
        }
        assertEquals(3, state.roundNumber)
        assertFalse(state.isBoostTokenLocked())

        // P2 passes BOOST token to P3 (index 2)
        state = engine.passCard(state, state.players[1].id, cardId = null, passBoostToken = true)
        state = engine.confirmHandoff(state)
        assertEquals(2, state.boostTokenHolderIndex) // P3
        assertEquals(2, state.currentTurnPlayerIndex) // P3's turn
        assertTrue(state.isBoostTokenLocked())

        // P3 -> P4 -> P5 -> P6 -> P7 -> P1 (5 passes): MUST STILL BE ROUND 3 & LOCKED!
        for (i in 0 until 5) {
            val cur = state.getCurrentPlayer()
            state = engine.passCard(state, cur.id, cur.cards.first().id)
            state = engine.confirmHandoff(state)
        }
        assertEquals(0, state.currentTurnPlayerIndex) // Now at P1
        assertEquals(3, state.roundNumber) // Still Round 3!
        assertTrue(state.isBoostTokenLocked()) // Still locked!

        // P1 -> P2 (6th pass): STILL LOCKED!
        state = engine.passCard(state, state.players[0].id, state.players[0].cards.first().id)
        state = engine.confirmHandoff(state)
        assertEquals(1, state.currentTurnPlayerIndex) // Now at P2
        assertEquals(3, state.roundNumber)
        assertTrue(state.isBoostTokenLocked())

        // P2 -> P3 (7th pass, returns to P3): NOW ROUND 4 & UNLOCKED!
        state = engine.passCard(state, state.players[1].id, state.players[1].cards.first().id)
        state = engine.confirmHandoff(state)
        assertEquals(2, state.currentTurnPlayerIndex) // Back at P3!
        assertEquals(4, state.roundNumber)
        assertFalse(state.isBoostTokenLocked())
    }

    @Test
    fun testBoostTokenManualPassing_AndRetentionInHandWhenForgotten() {
        val playerNames = listOf("P0", "P1", "P2", "P3")
        var state = engine.startNewGame(playerNames, standardActors)

        // Initial token starts with Player 0
        assertEquals(0, state.boostTokenHolderIndex)

        // Player 0 forgets/chooses NOT to pass token; passes only card
        val p0Card = state.players[0].cards.first()
        state = engine.passCard(state, state.players[0].id, p0Card.id, passBoostToken = false)
        assertEquals(0, state.boostTokenHolderIndex) // Retained in hand!

        // All other players complete Round 1
        for (step in 1 until 4) {
            state = engine.confirmHandoff(state)
            val curPlayer = state.getCurrentPlayer()
            val card = curPlayer.cards.first()
            state = engine.passCard(state, curPlayer.id, card.id, passBoostToken = false)
        }

        // Round 2 reached, but token was NOT automatically moved - still held by Player 0
        assertEquals(2, state.roundNumber)
        assertEquals(0, state.boostTokenHolderIndex)

        // Now Player 0 chooses to pass ONLY the BOOST token
        state = engine.confirmHandoff(state)
        state = engine.passCard(state, state.players[0].id, cardId = null, passBoostToken = true)

        // BOOST token transferred to Player 1
        assertEquals(1, state.boostTokenHolderIndex)
    }

    @Test
    fun testWinnerDetectionAndHandStacking() {
        // Construct a controlled game state where Player 1 collects three "Ajith" cards
        val p0 = Player(id = "p0", name = "P0", cards = listOf(Card("c1", "Ajith"), Card("c2", "Vijay"), Card("c3", "Kamal")))
        val p1 = Player(id = "p1", name = "P1", cards = listOf(Card("c4", "Ajith"), Card("c5", "Ajith"), Card("c6", "Vijay")))
        val p2 = Player(id = "p2", name = "P2", cards = listOf(Card("c7", "Kamal"), Card("c8", "Kamal"), Card("c9", "Vijay")))
        val p3 = Player(id = "p3", name = "P3", cards = listOf(Card("c10", "Rajini"), Card("c11", "Rajini"), Card("c12", "Rajini")))

        var state = GameState(
            players = listOf(p0, p1, p2, p3),
            roundNumber = 2, // Round 2 (BOOST allowed after Round 1 token rotation)
            boostTokenHolderIndex = 1,
            currentTurnPlayerIndex = 0,
            phase = GamePhase.TURN_ACTIVE
        )

        // P0 passes the "Ajith" card (c1) to P1
        state = engine.passCard(state, "p0", "c1")
        state = engine.confirmHandoff(state)

        // P1 now has 4 cards, including 3 "Ajith" cards!
        val p1Updated = state.getPlayer("p1")!!
        assertTrue(p1Updated.hasThreeMatchingCards())
        assertEquals("Ajith", p1Updated.getWinningActorName())

        // P1 shouts BOOST!
        state = engine.declareBoost(state, "p1")

        assertEquals(GamePhase.BOOST_DECLARED, state.phase)
        assertEquals("p1", state.winnerPlayerId)
        assertEquals("Ajith", state.winningActorName)
        assertEquals(listOf("p1"), state.handStackOrder) // Winner is placed first!

        // Normal card passing must now be rejected
        try {
            engine.passCard(state, "p1", "c4")
            fail("Should reject card pass during BOOST_DECLARED")
        } catch (e: IllegalArgumentException) {
            // Expected
        }

        // Next players stack their hands
        state = engine.submitHandStack(state, "p2")
        assertEquals(listOf("p1", "p2"), state.handStackOrder)
        assertEquals(GamePhase.STACKING, state.phase)

        state = engine.submitHandStack(state, "p0")
        assertEquals(listOf("p1", "p2", "p0"), state.handStackOrder)

        // Last player stacks hand
        state = engine.submitHandStack(state, "p3")
        assertEquals(listOf("p1", "p2", "p0", "p3"), state.handStackOrder)
        assertEquals(GamePhase.FINISHED, state.phase)

        // Verify ranked positions
        val ranked = state.getRankedPlayers()
        assertEquals("P1", ranked[0].name) // 1st
        assertEquals("P2", ranked[1].name) // 2nd
        assertEquals("P0", ranked[2].name) // 3rd
        assertEquals("P3", ranked[3].name) // 4th
    }

    @Test
    fun testRound1_BoostDeclarationRejectedUntilTokenTransfers() {
        val p0 = Player(id = "p0", name = "P0", cards = listOf(Card("c1", "Ajith"), Card("c2", "Ajith"), Card("c3", "Ajith")))
        val p1 = Player(id = "p1", name = "P1", cards = listOf(Card("c4", "Vijay"), Card("c5", "Vijay"), Card("c6", "Vijay")))

        val round1State = GameState(
            players = listOf(p0, p1, Player(id = "p2", name = "P2"), Player(id = "p3", name = "P3")),
            roundNumber = 1,
            phase = GamePhase.TURN_ACTIVE
        )

        // Attempting to declare BOOST during Round 1 (token locked) must be rejected
        try {
            engine.declareBoost(round1State, "p0")
            fail("Should reject BOOST while BOOST token is locked")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("locked") == true)
        }

        // In Round 2, if a new player just received the token (boostTokenReceivedRound = 2), token is locked -> still rejected!
        val round2LockedState = round1State.copy(roundNumber = 2, boostTokenHolderIndex = 1, boostTokenReceivedRound = 2)
        try {
            engine.declareBoost(round2LockedState, "p0")
            fail("Should reject BOOST while BOOST token is locked in Round 2")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("locked") == true)
        }

        // Once unlocked (roundNumber > boostTokenReceivedRound), declaration succeeds
        val round2UnlockedState = round1State.copy(roundNumber = 2, boostTokenHolderIndex = 1, boostTokenReceivedRound = 1)
        val victoryState = engine.declareBoost(round2UnlockedState, "p0")
        assertEquals(GamePhase.BOOST_DECLARED, victoryState.phase)
        assertEquals("p0", victoryState.winnerPlayerId)
    }

    @Test
    fun testDuplicateHandStackRejected() {
        val p0 = Player(id = "p0", name = "P0", cards = listOf(Card("c1", "Ajith"), Card("c2", "Ajith"), Card("c3", "Ajith")))
        val p1 = Player(id = "p1", name = "P1", cards = listOf(Card("c4", "Vijay"), Card("c5", "Vijay"), Card("c6", "Kamal")))
        val p2 = Player(id = "p2", name = "P2", cards = listOf(Card("c7", "Kamal"), Card("c8", "Kamal"), Card("c9", "Vijay")))
        val p3 = Player(id = "p3", name = "P3", cards = listOf(Card("c10", "Rajini"), Card("c11", "Rajini"), Card("c12", "Rajini")))

        var state = GameState(
            players = listOf(p0, p1, p2, p3),
            roundNumber = 2,
            phase = GamePhase.TURN_ACTIVE
        )

        state = engine.declareBoost(state, "p0")
        state = engine.submitHandStack(state, "p1")

        // Submitting p1 again must be rejected
        try {
            engine.submitHandStack(state, "p1")
            fail("Should reject duplicate hand stack")
        } catch (e: IllegalArgumentException) {
            // Expected
        }
    }

    @Test
    fun testAuthenticScoringCalculation() {
        // 4 Players: Max 400 (Rank 1: 400, Rank 2: 300, Rank 3: 200, Rank 4: 100)
        assertEquals(400, TournamentState.calculatePointsForRank(1, 4))
        assertEquals(300, TournamentState.calculatePointsForRank(2, 4))
        assertEquals(200, TournamentState.calculatePointsForRank(3, 4))
        assertEquals(100, TournamentState.calculatePointsForRank(4, 4))

        // 5 Players: Max 500 (Rank 1: 500, Rank 2: 400, Rank 3: 300, Rank 4: 200, Rank 5: 100)
        assertEquals(500, TournamentState.calculatePointsForRank(1, 5))
        assertEquals(400, TournamentState.calculatePointsForRank(2, 5))
        assertEquals(300, TournamentState.calculatePointsForRank(3, 5))
        assertEquals(200, TournamentState.calculatePointsForRank(4, 5))
        assertEquals(100, TournamentState.calculatePointsForRank(5, 5))

        // 3 Players: Max 300 (Rank 1: 300, Rank 2: 200, Rank 3: 100)
        assertEquals(300, TournamentState.calculatePointsForRank(1, 3))
        assertEquals(200, TournamentState.calculatePointsForRank(2, 3))
        assertEquals(100, TournamentState.calculatePointsForRank(3, 3))

        // 10 Players: Max 1000
        assertEquals(1000, TournamentState.calculatePointsForRank(1, 10))
        assertEquals(900, TournamentState.calculatePointsForRank(2, 10))
        assertEquals(100, TournamentState.calculatePointsForRank(10, 10))
    }
}
