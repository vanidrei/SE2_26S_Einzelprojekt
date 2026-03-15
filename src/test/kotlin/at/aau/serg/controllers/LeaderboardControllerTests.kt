package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.springframework.http.HttpStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        // rank = null → gesamtes Leaderboard wird erwartet
        val res = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(HttpStatus.OK, res.statusCode)
        assertEquals(3, res.body?.size)
        assertEquals(first, res.body?.get(0))
        assertEquals(second, res.body?.get(1))
        assertEquals(third, res.body?.get(2))
    }

    @Test
    fun test_getLeaderboard_sameScore_CorrectTimeSorting() { // Id zu Time ändern
        val first = GameResult(1, "first", 20, 10.0) // schnellste Zeit
        val second = GameResult(2, "second", 20, 15.0)
        val third = GameResult(3, "third", 20, 20.0) // langsamste Zeit

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        // rank = null → gesamtes Leaderboard wird erwartet
        val res = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(HttpStatus.OK, res.statusCode)
        assertEquals(3, res.body?.size)
        assertEquals(first, res.body?.get(0))
        assertEquals(second, res.body?.get(1))
        assertEquals(third, res.body?.get(2))
    }

    // Testet ob bei rank=4 das korrekte Fenster (± 3 Spieler) zurückgegeben wird
    @Test
    fun test_getLeaderboard_withRank_returnsCorrectWindow() {
        val players = (1..7).map { GameResult(it.toLong(), "player$it", 20 - it, it.toDouble()) }

        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(4)

        assertEquals(HttpStatus.OK, res.statusCode)
        assertEquals(7, res.body?.size) // Platz 4 ± 3 = alle 7 Spieler
    }

    // Testet ob am Rand (Platz 1) nur die verfügbaren Spieler zurückgegeben werden
    @Test
    fun test_getLeaderboard_withRank_atEdge_returnsLimitedWindow() {
        val players = (1..10).map { GameResult(it.toLong(), "player$it", 20 - it, it.toDouble()) }

        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(1)

        assertEquals(HttpStatus.OK, res.statusCode)
        assertEquals(4, res.body?.size) // Platz 1: kein oben, selbst + 3 darunter
    }

    // Testet ob ein negativer rank HTTP 400 zurückgibt
    @Test
    fun test_getLeaderboard_rankNegative_returns400() {
        whenever(mockedService.getGameResults()).thenReturn(emptyList())

        val res = controller.getLeaderboard(-1)

        assertEquals(HttpStatus.BAD_REQUEST, res.statusCode)
    }

    // Testet ob ein zu großer rank HTTP 400 zurückgibt
    @Test
    fun test_getLeaderboard_rankTooLarge_returns400() {
        val players = listOf(GameResult(1, "player1", 10, 5.0))

        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(99)

        assertEquals(HttpStatus.BAD_REQUEST, res.statusCode)
    }
}