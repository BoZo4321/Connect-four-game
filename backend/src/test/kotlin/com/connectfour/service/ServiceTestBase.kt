package com.connectfour.service

import com.connectfour.dto.GameResultRequest
import com.connectfour.entity.GameResultEntity
import com.connectfour.model.GameResultType
import com.connectfour.repository.GameResultRepository
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime

@ExtendWith(MockitoExtension::class)
abstract class ServiceTestBase {

    @Mock
    protected lateinit var repository: GameResultRepository

    protected fun gameEntity(
        playerOneName: String = "Alice",
        playerTwoName: String = "Bob",
        result: GameResultType = GameResultType.PLAYER_ONE_WIN,
        winnerName: String? = "Alice",
        playedAt: LocalDateTime = LocalDateTime.now()
    ) = GameResultEntity(
        playerOneName = playerOneName,
        playerTwoName = playerTwoName,
        winnerName = winnerName,
        result = result,
        rows = 6,
        columns = 7,
        winCondition = 4,
        movesCount = 10,
        playedAt = playedAt
    )

    protected fun gameRequest(
        playerOneName: String = "Alice",
        playerTwoName: String = "Bob",
        result: GameResultType = GameResultType.PLAYER_ONE_WIN,
        winnerName: String? = "Alice"
    ) = GameResultRequest(
        playerOneName = playerOneName,
        playerTwoName = playerTwoName,
        winnerName = winnerName,
        result = result,
        rows = 6,
        columns = 7,
        winCondition = 4,
        movesCount = 10
    )
}
