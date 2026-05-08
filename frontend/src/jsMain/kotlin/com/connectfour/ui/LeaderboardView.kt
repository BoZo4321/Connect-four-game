package com.connectfour.ui

import androidx.compose.runtime.*
import com.connectfour.api.ApiClient
import com.connectfour.api.LeaderboardEntry
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

@Composable
fun LeaderboardView(isActive: Boolean, onBack: () -> Unit) {
    var entries by remember { mutableStateOf<List<LeaderboardEntry>?>(null) }
    var error by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(isActive, refreshKey) {
        if (!isActive) return@LaunchedEffect
        entries = null
        error = false
        ApiClient.getLeaderboard(
            onSuccess = { entries = it },
            onError = { error = true }
        )
    }

    Div({
        classes("fade-up")
        style {
            display(DisplayStyle.Flex)
            flexDirection(FlexDirection.Column)
            property("align-items", "center")
            property("gap", "16px")
            width(100.percent)
            property("max-width", "500px")
        }
    }) {
        // Header
        Div({
            style {
                display(DisplayStyle.Flex)
                property("justify-content", "space-between")
                property("align-items", "center")
                width(100.percent)
            }
        }) {
            Button({ classes("btn", "btn-sm"); onClick { onBack() } }) { Text("← Back") }
            Span({
                style {
                    property("font-weight", "600")
                    fontSize(18.px)
                }
            }) { Text("🏆 Leaderboard") }
            Button({ classes("btn", "btn-sm"); onClick { refreshKey++ } }) { Text("↺") }
        }

        when {
            error -> {
                Div({
                    style {
                        color(Color("#94a3b8"))
                        fontSize(14.px)
                        property("text-align", "center")
                        property("padding", "32px 0")
                    }
                }) { Text("Could not load leaderboard. Is the server running?") }
            }
            entries == null -> {
                Div({
                    style {
                        color(Color("#94a3b8"))
                        fontSize(14.px)
                        property("text-align", "center")
                        property("padding", "32px 0")
                    }
                }) { Text("Loading...") }
            }
            entries!!.isEmpty() -> {
                Div({
                    style {
                        color(Color("#94a3b8"))
                        fontSize(14.px)
                        property("text-align", "center")
                        property("padding", "32px 0")
                    }
                }) { Text("No games recorded yet.") }
            }
            else -> {
                Div({
                    style {
                        width(100.percent)
                        backgroundColor(Color("#1e293b"))
                        borderRadius(12.px)
                        property("overflow", "hidden")
                        property("border", "1px solid rgba(255,255,255,.08)")
                    }
                }) {
                    Table({ classes("lb-table") }) {
                        Thead {
                            Tr {
                                Th({ classes("rank") }) { Text("#") }
                                Th({}) { Text("Player") }
                                Th({}) { Text("W") }
                                Th({}) { Text("L") }
                                Th({}) { Text("D") }
                                Th({}) { Text("Win %") }
                            }
                        }
                        Tbody {
                            entries!!.forEachIndexed { index, entry ->
                                Tr {
                                    Td({ classes("rank") }) { Text("${index + 1}") }
                                    Td({}) { Text(entry.playerName) }
                                    Td({}) { Text("${entry.wins}") }
                                    Td({}) { Text("${entry.losses}") }
                                    Td({}) { Text("${entry.draws}") }
                                    Td({ classes("win-rate") }) {
                                        Text("${entry.winRate.toInt()}%")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
