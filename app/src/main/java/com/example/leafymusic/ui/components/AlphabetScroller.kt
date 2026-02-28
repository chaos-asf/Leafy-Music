package com.example.leafymusic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp

/**
 * Minimal vertical fast scroller — thin bar without letter labels.
 *
 * Dragging vertically scrolls the song list proportionally.
 * Glass-style background with subtle rounded corners.
 *
 * @param onPositionSelected Callback with a fraction (0..1) of the drag position.
 *        The caller maps this to a scroll index.
 * @param modifier External modifier
 */
@Composable
fun FastScroller(
    onPositionSelected: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var height by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
            )
            .onGloballyPositioned { coordinates ->
                height = coordinates.size.height.toFloat()
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    if (height > 0f) {
                        val fraction = (change.position.y / height).coerceIn(0f, 1f)
                        onPositionSelected(fraction)
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (height > 0f) {
                        val fraction = (offset.y / height).coerceIn(0f, 1f)
                        onPositionSelected(fraction)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Thin scroll indicator line
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight(0.3f)
                .clip(RoundedCornerShape(1.5.dp))
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                ),
        )
    }
}
