package com.connectfour.repository

import com.connectfour.entity.GameResultEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface GameResultRepository : JpaRepository<GameResultEntity, Long>
