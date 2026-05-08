package com.connectfour.controller

import com.connectfour.dto.LeaderboardEntryResponse
import com.connectfour.service.LeaderboardService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/leaderboard")
class LeaderboardController(
    private val service: LeaderboardService
) {
    @GetMapping
    fun getLeaderboard(): List<LeaderboardEntryResponse> =
        service.getLeaderboard()
}
