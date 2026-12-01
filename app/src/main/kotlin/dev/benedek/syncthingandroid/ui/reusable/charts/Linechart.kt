package dev.benedek.syncthingandroid.ui.reusable.charts

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls
import kotlinx.coroutines.runBlocking


// CHARTS
@Composable
fun ComposeBasicLineChart(
	values: List<Number>,
	modifier: Modifier = Modifier.Companion,
	maxValue: Number = values.maxOf { it.toDouble() },
	render: Boolean = false
) {
	val modelProducer = remember { CartesianChartModelProducer() }
	LaunchedEffect(values, maxValue) {
		modelProducer.runTransaction {
			// Learn more: https://patrykandpatrick.com/z5ah6v.
			lineSeries { series(values) }
		}
	}
	if (render) {
		ComposeBasicLineChart(modelProducer, maxValue, modifier)
	}
}

@Composable
private fun ComposeBasicLineChart(
	modelProducer: CartesianChartModelProducer,
	maxValue: Number,
	modifier: Modifier = Modifier.Companion,
) {
	val color = MaterialTheme.colorScheme.primary

	CartesianChartHost(
		chart =
			rememberCartesianChart(
				rememberLineCartesianLayer(
					rangeProvider = CartesianLayerRangeProvider.fixed(
						minY = 0.0,
						maxY = if (maxValue.toDouble() == 0.0) 1.0 else maxValue.toDouble()
					),
					lineProvider = LineCartesianLayer.LineProvider.series(
						LineCartesianLayer.rememberLine(
							fill = LineCartesianLayer.LineFill.single(
								Fill(color)
							),
							stroke = LineCartesianLayer.LineStroke.Continuous(3.dp),
							areaFill = LineCartesianLayer.AreaFill.single(
								Fill(
									Brush.verticalGradient(
										listOf(
											color.copy(alpha = 0.4f),
											Color.Transparent
										)
									)
								)
							),
							interpolator = LineCartesianLayer.Interpolator.cubic(0.7f)
						)
					)
				),
				startAxis = null, // VerticalAxis.rememberStart(guideline = null, tick = null, line = null, itemPlacer = VerticalAxis.ItemPlacer.count({ 3 })),
				bottomAxis = null,
			),
		modelProducer = modelProducer,
		scrollState = rememberVicoScrollState(scrollEnabled = false),
		animationSpec = null,
		modifier = modifier,
	)
}

@Composable
@Preview(uiMode = ThemeControls.UI_MODE)
private fun ComposeBasicLineChartPreview() {
	val modelProducer = remember { CartesianChartModelProducer() }
	// Use `runBlocking` only for previews, which don’t support asynchronous execution.
	runBlocking {
		modelProducer.runTransaction {
			// Learn more: https://patrykandpatrick.com/z5ah6v.
			lineSeries { series(13, 8, 7, 12, 1, 15, 14, 0, 11, 6, 12, 0, 11, 12, 11) }
		}
	}
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface { ComposeBasicLineChart(modelProducer, 25) }
	}
}
