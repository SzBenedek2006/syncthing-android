package dev.benedek.syncthingandroid.ui.reusable

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

fun Modifier.preventClicksWhenExiting(): Modifier = composed {
	val lifecycleOwner = LocalLifecycleOwner.current
	val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

	this.pointerInput(Unit) {
		awaitPointerEventScope {
			while (true) {
				val event = awaitPointerEvent(PointerEventPass.Initial)
				// https://developer.android.com/guide/components/activities/activity-lifecycle#onresume
				if (!lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
					event.changes.forEach { it.consume() }
				}
			}
		}
	}
}

/**
 * For the ModalNavigationDrawer()
 * */
fun Modifier.topBorderWithCorners(
	strokeWidth: Dp,
	color: Color,
	cornerRadius: Dp
) = this.drawWithContent {
	drawContent() // Draw the Surface background first

	val strokePx = strokeWidth.toPx()
	val radiusPx = cornerRadius.toPx()

	val path = Path().apply {
		// Start at the top-left
		moveTo(0f, strokePx / 2)

		// Stop short of the right edge by the amount of the radius
		lineTo(size.width - radiusPx, strokePx / 2)

		// Draw the arc for the top-right rounded corner
		arcTo(
			rect = Rect(
				left = size.width - (radiusPx * 2),
				top = strokePx / 2,
				right = size.width,
				bottom = (radiusPx * 2)
			),
			startAngleDegrees = 270f,
			sweepAngleDegrees = 90f,
			forceMoveTo = false
		)
	}

	drawPath(
		path = path,
		color = color,
		style = Stroke(width = strokePx, cap = StrokeCap.Round)
	)
}
