package com.nutrisport.shared.component

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout

@Composable
fun FlowRowWithConditionalScroll(
    modifier: Modifier = Modifier,
    scrollThreshold: Int = 2,
    content: @Composable () -> Unit,
) {
    var rows by remember { mutableStateOf(1) }
    val scrollState = rememberScrollState()

    SubcomposeLayout(
        modifier = modifier
            .then(
                if (rows >= scrollThreshold) Modifier.verticalScroll(scrollState)
                else Modifier,
            ),
    ) { constraints ->
        val placeables = subcompose(null, content).map {
            it.measure(constraints)
        }

        var rowWidth = 0
        rows = 1

        placeables.forEach { placeable ->
            if (rowWidth + placeable.width > constraints.maxWidth) {
                rows++
                rowWidth = 0
            }
            rowWidth += placeable.width
        }

        val height = placeables.sumOf { it.height }
        layout(constraints.maxWidth, height) {
            var x = 0
            var y = 0
            var rowHeight = 0

            placeables.forEach { placeable ->
                if (x + placeable.width > constraints.maxWidth) {
                    x = 0
                    y += rowHeight
                    rowHeight = 0
                }
                placeable.placeRelative(x, y)
                x += placeable.width
                rowHeight = maxOf(rowHeight, placeable.height)
            }
        }
    }
}