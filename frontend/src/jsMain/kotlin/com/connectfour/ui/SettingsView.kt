package com.connectfour.ui

import androidx.compose.runtime.*
import com.connectfour.game.GameConfig
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

@Composable
fun SettingsView(
    current: GameConfig,
    onBack: () -> Unit,
    onApply: (GameConfig) -> Unit
) {
    var rows by remember(current) { mutableStateOf(current.rows) }
    var cols by remember(current) { mutableStateOf(current.cols) }
    var winLength by remember(current) { mutableStateOf(current.winLength) }

    val maxWin = minOf(rows, cols, 10)
    if (winLength > maxWin) winLength = maxWin

    Div({ classes("settings-card", "fade-up") }) {
        H2({
            style {
                property("margin-bottom", "24px")
                fontSize(18.px)
                property("font-weight", "500")
            }
        }) { Text("⚙ Game settings") }

        SliderRow(
            label = "Rows",
            value = rows,
            min = 4, max = 20,
            hint = "Height of the board"
        ) { rows = it }

        SliderRow(
            label = "Columns",
            value = cols,
            min = 4, max = 20,
            hint = "Width of the board"
        ) { cols = it }

        SliderRow(
            label = "Win condition",
            value = winLength,
            min = 3, max = maxWin,
            hint = "Connect N in a row to win"
        ) { winLength = it }

        // Preview
        Div({
            style {
                property("background", "rgba(255,255,255,.05)")
                borderRadius(10.px)
                property("padding", "10px 16px")
                property("margin-bottom", "22px")
                display(DisplayStyle.Flex)
                property("justify-content", "space-between")
                property("align-items", "center")
            }
        }) {
            Span({ style { color(Color("#94a3b8")); fontSize(13.px) } }) {
                Text("Preview:")
            }
            Span({ style { property("font-weight", "500") } }) {
                Text("${rows}×${cols} · Connect ${winLength}")
            }
        }

        // Buttons
        Div({ style { display(DisplayStyle.Flex); property("gap", "10px") } }) {
            Button({
                classes("btn")
                style { property("flex", "1") }
                onClick { onBack() }
            }) { Text("← Back") }

            Button({
                classes("btn", "btn-primary")
                style { property("flex", "2") }
                onClick { onApply(GameConfig(rows, cols, winLength)) }
            }) { Text("Apply & new game") }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    hint: String,
    onChange: (Int) -> Unit
) {
    Div({ style { property("margin-bottom", "22px") } }) {
        // Label + current value
        Div({
            style {
                display(DisplayStyle.Flex)
                property("justify-content", "space-between")
                property("margin-bottom", "8px")
                property("align-items", "baseline")
            }
        }) {
            Span({
                style {
                    property("font-weight", "500")
                    fontSize(14.px)
                    color(Color("#f1f5f9"))
                }
            }) { Text(label) }

            Span({
                style {
                    color(Color("#7F77DD"))
                    property("font-weight", "500")
                    fontSize(20.px)
                    property("min-width", "30px")
                    property("text-align", "right")
                }
            }) { Text(value.toString()) }
        }

        // Minus / slider / plus
        Div({
            style {
                display(DisplayStyle.Flex)
                property("align-items", "center")
                property("gap", "10px")
            }
        }) {
            Button({
                classes("btn", "btn-sm")
                style { property("padding", "4px 10px"); fontSize(16.px) }
                if (value <= min) attr("disabled", "")
                onClick { if (value > min) onChange(value - 1) }
            }) { Text("−") }

            Input(InputType.Range) {
                value(value.toDouble())
                attr("min", min.toString())
                attr("max", max.toString())
                attr("step", "1")
                style { property("flex", "1") }
                onInput { event -> event.value?.toDouble()?.toInt()?.let { onChange(it) } }
            }

            Button({
                classes("btn", "btn-sm")
                style { property("padding", "4px 10px"); fontSize(16.px) }
                if (value >= max) attr("disabled", "")
                onClick { if (value < max) onChange(value + 1) }
            }) { Text("+") }
        }

        // Hint
        P({
            style {
                color(Color("#94a3b8"))
                fontSize(12.px)
                property("margin-top", "5px")
            }
        }) { Text(hint) }
    }
}
