package com.connectfour.entity

import com.connectfour.model.GameResultType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "game_results")
class GameResultEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, length = 100)
    val playerOneName: String,

    @Column(nullable = false, length = 100)
    val playerTwoName: String,

    @Column(length = 100)
    val winnerName: String?,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val result: GameResultType,

    @Column(nullable = false)
    val rows: Int,

    @Column(nullable = false)
    val columns: Int,

    @Column(nullable = false)
    val winCondition: Int,

    @Column(nullable = false)
    val movesCount: Int,

    @Column(nullable = false)
    val playedAt: LocalDateTime = LocalDateTime.now()
)
