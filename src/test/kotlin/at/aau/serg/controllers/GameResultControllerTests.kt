package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.mockito.Mockito.`when` as whenever

class GameResultControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: GameResultController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = GameResultController(mockedService)
    }

    // Testet ob getGameResult die korrekte ID an den Service weitergibt und das Ergebnis zurückgibt
    @Test
    fun test_getGameResult_existingId_returnsGameResult() {
        val gameResult = GameResult(1, "player1", 17, 15.3)
        whenever(mockedService.getGameResult(1)).thenReturn(gameResult)

        val res = controller.getGameResult(1)

        verify(mockedService).getGameResult(1)
        assertEquals(gameResult, res)
    }

    // Testet ob getGameResult null zurückgibt wenn die ID nicht existiert
    @Test
    fun test_getGameResult_nonexistentId_returnsNull() {
        whenever(mockedService.getGameResult(99)).thenReturn(null)

        val res = controller.getGameResult(99)

        verify(mockedService).getGameResult(99)
        assertNull(res)
    }

    // Testet ob getAllGameResults die gesamte Liste vom Service zurückgibt
    @Test
    fun test_getAllGameResults_returnsList() {
        val gameResults = listOf(
            GameResult(1, "player1", 17, 15.3),
            GameResult(2, "player2", 25, 16.0)
        )
        whenever(mockedService.getGameResults()).thenReturn(gameResults)

        val res = controller.getAllGameResults()

        verify(mockedService).getGameResults()
        assertEquals(2, res.size)
        assertEquals(gameResults[0], res[0])
        assertEquals(gameResults[1], res[1])
    }

    // Testet ob addGameResult den Service korrekt aufruft
    @Test
    fun test_addGameResult_callsService() {
        val gameResult = GameResult(0, "player1", 17, 15.3)
        controller.addGameResult(gameResult)

        verify(mockedService).addGameResult(gameResult)
    }

    // Testet ob deleteGameResult die korrekte ID an den Service weitergibt
    @Test
    fun test_deleteGameResult_callsService() {
        controller.deleteGameResult(1)

        verify(mockedService).deleteGameResult(1)
    }
}