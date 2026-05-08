package com.connectfour.ui

import androidx.compose.runtime.Composable
import com.connectfour.game.GameConfig
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

private val P1 = "#ff731a"
private val P2 = "#ec00c6"

@Composable
fun MenuView(
    hasSavedGame: Boolean,
    config: GameConfig,
    playerOneName: String,
    playerTwoName: String,
    onPlayerOneNameChange: (String) -> Unit,
    onPlayerTwoNameChange: (String) -> Unit,
    onResume: () -> Unit,
    onStart: () -> Unit,
    onSettings: () -> Unit,
    onLeaderboard: () -> Unit
) {
    Div({
        classes("fade-up")
        style {
            display(DisplayStyle.Flex)
            flexDirection(FlexDirection.Column)
            property("align-items", "center")
            property("gap", "24px")
            width(100.percent)
            property("max-width", "300px")
        }
    }) {
        // Logo, title
        Div({ style { property("text-align", "center") } }) {
            Div({
                style {
                    display(DisplayStyle.Flex)
                    property("gap", "10px")
                    property("justify-content", "center")
                    property("align-items", "center")
                    property("margin-bottom", "18px")
                }
            }) {
                Img(src = "jetbrains-logo.svg", alt = "JetBrains") {
                    style {
                        width(26.px)
                        height(26.px)
                        borderRadius(6.px)
                    }
                }
                listOf(P1, P2, P1, P2).forEach { color ->
                    Div({
                        style {
                            width(26.px)
                            height(26.px)
                            borderRadius(50.percent)
                            backgroundColor(Color(color))
                            property("box-shadow", "0 2px 12px ${color}99")
                        }
                    }) {}
                }
            }

            H1({
                style {
                    fontSize(38.px)
                    property("font-weight", "500")
                    property("letter-spacing", "-1px")
                    property("line-height", "1.1")
                    color(Color("#f1f5f9"))
                }
            }) { Text("Connect Four") }

            P({
                style {
                    color(Color("#94a3b8"))
                    fontSize(14.px)
                    property("margin-top", "6px")
                }
            }) { Text("Two players · Game") }
        }

        // Player name inputs
        Div({
            style {
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Column)
                property("gap", "8px")
                width(100.percent)
            }
        }) {
            Input(InputType.Text) {
                classes("text-input")
                value(playerOneName)
                placeholder("Player 1 name")
                style { property("border-left", "3px solid $P1") }
                onInput { onPlayerOneNameChange(it.value) }
            }
            Input(InputType.Text) {
                classes("text-input")
                value(playerTwoName)
                placeholder("Player 2 name")
                style { property("border-left", "3px solid $P2") }
                onInput { onPlayerTwoNameChange(it.value) }
            }
        }

        // Action buttons
        Div({
            style {
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Column)
                property("gap", "10px")
                width(100.percent)
            }
        }) {
            if (hasSavedGame) {
                Button({
                    classes("btn", "btn-success")
                    style { width(100.percent) }
                    onClick { onResume() }
                }) { Text("▶ Resume game") }
            }

            Button({
                classes("btn", "btn-primary")
                style { width(100.percent) }
                onClick { onStart() }
            }) { Text(if (hasSavedGame) "New game" else "Start game") }

            Button({
                classes("btn")
                style { width(100.percent) }
                onClick { onSettings() }
            }) {
                Text("⚙ Settings (${config.rows}×${config.cols} · Connect ${config.winLength})")
            }

            Button({
                classes("btn")
                style { width(100.percent) }
                onClick { onLeaderboard() }
            }) { Text("🏆 Leaderboard") }
        }
    }
}
