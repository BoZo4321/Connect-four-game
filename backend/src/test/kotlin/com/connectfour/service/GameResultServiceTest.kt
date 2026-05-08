package com.connectfour.service

import com.connectfour.entity.GameResultEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.BDDMockito.given
import java.time.LocalDateTime

class GameResultServiceTest : ServiceTestBase() {

    private lateinit var service: GameResultService

    @BeforeEach
    fun setUp() {
        service = GameResultService(repository)
    }

    @Test
    fun saveTrimsWhitespaceFromPlayerNames() {
        val captor = ArgumentCaptor.forClass(GameResultEntity::class.java)
        given(repository.save(captor.capture())).willReturn(gameEntity())

        service.save(gameRequest(playerOneName = "  Alice  ", playerTwoName = "  Bob  "))

        assertEquals("Alice", captor.value.playerOneName)
        assertEquals("Bob", captor.value.playerTwoName)
    }

    @Test
    fun saveReturnsMappedResponse() {
        val entity = gameEntity()
        given(repository.save(any(GameResultEntity::class.java))).willReturn(entity)

        val response = service.save(gameRequest())

        assertEquals(entity.playerOneName, response.playerOneName)
        assertEquals(entity.result, response.result)
        assertEquals(entity.movesCount, response.movesCount)
    }

    @Test
    fun getHistoryReturnsSortedByDateDescending() {
        val older = gameEntity(playedAt = LocalDateTime.now().minusDays(1))
        val newer = gameEntity(playedAt = LocalDateTime.now())
        given(repository.findAll()).willReturn(listOf(older, newer))

        val history = service.getHistory()

        assertTrue(history[0].playedAt.isAfter(history[1].playedAt))
    }
}
