package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {

    // wird rank nicht angegeben, ist er null
    @GetMapping
    fun getLeaderboard(@RequestParam(required = false) rank: Int?): ResponseEntity<List<GameResult>> {
        val sorted = gameResultService.getGameResults()
            .sortedWith(compareBy({ -it.score }, { it.timeInSeconds }))  // id zu timeInSeconds ändern

        // Kein rank → gesamtes Leaderboard zurückgeben
        if (rank == null) {
            return ResponseEntity.ok(sorted)
        }

        // Ungültiger rank → HTTP 400
        if (rank < 1 || rank > sorted.size) {
            return ResponseEntity.badRequest().build()
        }

        // Index ist 0-basiert, rank ist 1-basiert
        val index = rank - 1

        // 3 Plätze davor und 3 Plätze danach, begrenzt auf Listengrenzen
        val from = maxOf(0, index - 3)
        val to = minOf(sorted.size, index + 4)

        return ResponseEntity.ok(sorted.subList(from, to))
    }
}