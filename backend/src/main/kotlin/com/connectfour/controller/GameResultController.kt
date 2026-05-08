package com.connectfour.controller

import com.connectfour.dto.GameResultRequest
import com.connectfour.dto.GameResultResponse
import com.connectfour.service.GameResultService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/games")
class GameResultController(
    private val service: GameResultService
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun save(@RequestBody request: GameResultRequest): GameResultResponse =
        service.save(request)

    @GetMapping
    fun history(): List<GameResultResponse> =
        service.getHistory()
}
