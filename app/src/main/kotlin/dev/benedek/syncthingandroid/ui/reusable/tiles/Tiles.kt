package dev.benedek.syncthingandroid.ui.reusable.tiles

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.ui.icons.LabelOutline
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls


@Composable
fun OptionTile(
	modifier: Modifier = Modifier.Companion,
	enabled: Boolean = true,
	shape: Shape = RectangleShape,
	interactionSource: MutableInteractionSource? = null,
	title: String? = null,
	description: String? = null,
	leftIconPainter: Painter? = null,
	leftIconContentDescription: String? = null,
	leftIconRotationAmount: Float? = null,
	rightIconPainter: Painter? = null,
	rightIconContentDescription: String? = null,
	rightIconRotationAmount: Float? = null,
	noIconPadding: Boolean = false,
	onClick: (() -> Unit)? = null,
	onCheckedChange: ((Boolean) -> Unit)? = null,
	checked: Boolean? = null,
	tonalElevation: Dp = 0.dp,
	color: Color = Color.Transparent,
	contentColor: Color = MaterialTheme.colorScheme.onSurface,
	titleColor: Color = contentColor,
	descriptionColor: Color = contentColor,
	iconColor: Color = contentColor,
	titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
	descriptionStyle: TextStyle = MaterialTheme.typography.bodyMedium,
	titleWeight: FontWeight? = titleStyle.fontWeight,
	descriptionWeight: FontWeight? = descriptionStyle.fontWeight
) {
	val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
	val isSwitch = checked != null && onCheckedChange != null
	val isButton = onClick != null

	val illegalState = isButton && isSwitch

	val color = if (illegalState) MaterialTheme.colorScheme.errorContainer else color
	val contentColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContentColor else contentColor
	val titleColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContentColor else titleColor
	val descriptionColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContentColor else descriptionColor
	val iconColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContainerColor else iconColor


	val rightIconRotationModifier = if (rightIconRotationAmount != null) {
		val rotationState by animateFloatAsState(
			targetValue = rightIconRotationAmount,
			label = "rightIconRotation"
		)
		Modifier.rotate(rotationState)
	} else {
		Modifier.Companion
	}

	val behaviorModifier = if (illegalState) {
		Modifier.Companion
	} else if (isSwitch) {
		Modifier.toggleable(
			value = checked,
			enabled = enabled,
			role = Role.Switch,
			interactionSource = interactionSource,
			onValueChange = onCheckedChange,
			indication = null
		)
	} else if (isButton) {
		Modifier.clickable(
			enabled = enabled,
			role = Role.Button,
			interactionSource = interactionSource,
			onClick = onClick
		)
	} else {
		Modifier.Companion
	}

	Surface(
		modifier
			.then(behaviorModifier)
			.heightIn(min = 56.dp),
		shape,
		color,
		contentColor,
		tonalElevation
	) {
		Row(Modifier.padding(), verticalAlignment = Alignment.CenterVertically) {
			if (leftIconPainter != null) {
				Icon(
					leftIconPainter,
					leftIconContentDescription,
					Modifier
						.padding(14.dp)
						.size(24.dp),
					iconColor
				)
			} else if (!noIconPadding) {
				Spacer(Modifier.size(52.dp))
			} else {
				Spacer(Modifier.padding(start = 14.dp))
			}
			Column(Modifier.weight(1f)) {
				if (title != null) {
					Text(
						text = title,
						textAlign = TextAlign.Left,
						style = titleStyle,
						fontWeight = titleWeight,
						color = titleColor
					)
				}
				if (description != null || illegalState) {
					if (illegalState) {
						Text(
							"This tile is in illegal state,\n" +
									"please report this to the developer."
						)
					} else {
						Text(
							text = description!!,
							textAlign = TextAlign.Left,
							style = descriptionStyle,
							fontWeight = descriptionWeight,
							color = descriptionColor
						)
					}
				}
			}

			if (checked != null) {
				Switch(
					checked = checked,
					onCheckedChange = null,
					modifier = Modifier.padding(14.dp)
				)
			} else if (rightIconPainter != null) {
				Icon(
					painter = rightIconPainter,
					contentDescription = rightIconContentDescription,
					tint = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier
						.then(rightIconRotationModifier)
						.padding(14.dp)
						.size(24.dp)
				)
			} else if (!noIconPadding) {
				Spacer(Modifier.size(52.dp))
			} else {
				Spacer(Modifier.padding(end = 14.dp))
			}
		}
	}
}


@Composable
fun StatTile(
	modifier: Modifier = Modifier.Companion,
	title: String? = null,
	description: String? = null,
	chart: @Composable (() -> Unit)? = null,
	enabled: Boolean = true,
	shape: Shape = RectangleShape,
	interactionSource: MutableInteractionSource? = null,
	leftIcon: @Composable (() -> Unit)? = null,
	rightIcon: @Composable (() -> Unit)? = null,
	noIconPadding: Boolean = false,
	onClick: (() -> Unit)? = null,
	onCheckedChange: ((Boolean) -> Unit)? = null,
	checked: Boolean? = null,
	tonalElevation: Dp = 0.dp,
	color: Color = Color.Transparent,
	contentColor: Color = MaterialTheme.colorScheme.onSurface,
	titleColor: Color = contentColor,
	descriptionColor: Color = contentColor,
	titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
	descriptionStyle: TextStyle = MaterialTheme.typography.bodyMedium,
	titleWeight: FontWeight? = titleStyle.fontWeight,
	descriptionWeight: FontWeight? = descriptionStyle.fontWeight
) {
	val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
	val isSwitch = checked != null && onCheckedChange != null
	val isButton = onClick != null

	val illegalState = isButton && isSwitch

	val color = if (illegalState) MaterialTheme.colorScheme.errorContainer else color
	val contentColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContentColor else contentColor
	val titleColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContentColor else titleColor
	val descriptionColor =
		if (!enabled) ButtonDefaults.buttonColors().disabledContentColor else descriptionColor


	val behaviorModifier = if (illegalState) {
		Modifier.Companion
	} else if (isSwitch) {
		Modifier.toggleable(
			value = checked,
			enabled = enabled,
			role = Role.Switch,
			interactionSource = interactionSource,
			onValueChange = onCheckedChange
		)
	} else if (isButton) {
		Modifier.clickable(
			enabled = enabled,
			role = Role.Button,
			interactionSource = interactionSource,
			onClick = onClick
		)
	} else {
		Modifier.Companion
	}

	Surface(
		modifier
			.then(behaviorModifier)
			.heightIn(min = 56.dp),
		shape,
		color,
		contentColor,
		tonalElevation
	) {
		Box {
			if (chart != null) {
				Box(
					Modifier
						.matchParentSize()
						.graphicsLayer {
							compositingStrategy = CompositingStrategy.Offscreen
						}
						.drawWithContent {
							drawContent()
							drawRect(
								brush = Brush.horizontalGradient(
									0.0f to Color.Transparent,
									0.3f to Color.Black.copy(0.2f),
									1.0f to Color.Black // fully opaque
								),
								blendMode = BlendMode.DstIn
							)
						}
				) {
					chart()
				}
			}
			Row(Modifier.padding(), verticalAlignment = Alignment.CenterVertically) {
				if (leftIcon != null) {
					leftIcon()
				} else if (!noIconPadding) {
					Box(
						Modifier
							.padding(14.dp)
							.size(24.dp)
					)
				} else {
					Box(Modifier.padding(start = 14.dp))
				}
				Column(
					Modifier
						.weight(1f)
						.padding(4.dp)
				) {
					if (title != null) {
						Text(
							text = title,
							textAlign = TextAlign.Left,
							style = titleStyle,
							fontWeight = titleWeight,
							color = titleColor
						)
					}
					if (description != null || illegalState) {
						if (illegalState) {
							Text(
								"This tile is in illegal state,\n" +
										"please report this to the developer."
							)
						} else {
							Text(
								text = description!!,
								textAlign = TextAlign.Left,
								style = descriptionStyle,
								fontWeight = descriptionWeight,
								color = descriptionColor
							)
						}
					}
				}

				if (checked != null) {
					Switch(
						checked = checked,
						onCheckedChange = null,
						modifier = Modifier.padding(14.dp)
					)
				} else {
					rightIcon?.invoke()
				}
			}
		}
	}
}

@Preview
@Composable
fun OptionTilePreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface {
			OptionTile(
				title = "Content",
				description = "Long content named description with" +
						"\nmulti line text.",
				leftIconPainter = rememberVectorPainter(LabelOutline),
			)
		}
	}
}


@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun SwitchOptionTilePreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface {
			var checked by remember { mutableStateOf(true) }
			OptionTile(
				title = "Content",
				leftIconPainter = rememberVectorPainter(LabelOutline),
				checked = checked,
				onCheckedChange = { checked = !checked }
			)
		}
	}
}

@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun StatTilePreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface {
			var checked by remember { mutableStateOf(true) }
			StatTile(
				title = "Content",
				leftIcon = {
					Icon(
						rememberVectorPainter(LabelOutline),
						null,
						Modifier.padding(14.dp)
					)
				},
				checked = checked,
				onCheckedChange = { checked = !checked }
			)
		}
	}
}
