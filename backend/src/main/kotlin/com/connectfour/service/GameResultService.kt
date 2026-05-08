package com.connectfour.service

import com.connectfour.dto.GameResultRequest
import com.connectfour.dto.GameResultResponse
import com.connectfour.entity.GameResultEntity
import com.connectfour.repository.GameResultRepository
import org.springframework.stereotype.Service

@Service
class GameResultService(
    private val repository: GameResultRepository
) {
    fun save(request: GameResultRequest): GameResultResponse {
        val entity = GameResultEntity(
            playerOneName = request.playerOneName.trim(),
            playerTwoName = request.playerTwoName.trim(),
            winnerName = request.winnerName?.trim(),
            result = request.result,
            rows = request.rows,
            columns = request.columns,
            winCondition = request.winCondition,
            movesCount = request.movesCount
        )
        return repository.save(entity).toResponse()
    }

    fun getHistory(): List<GameResultResponse> =
        repository.findAll()
            .sortedByDescending { it.playedAt }
            .map { it.toResponse() }
}

private fun GameResultEntity.toResponse() = GameResultResponse(
    id = id,
    playerOneName = playerOneName,
    playerTwoName = playerTwoName,
    winnerName = winnerName,
    result = result,
    rows = rows,
    columns = columns,
    winCondition = winCondition,
    movesCount = movesCount,
    playedAt = playedAt
)
