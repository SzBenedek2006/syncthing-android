package dev.benedek.syncthingandroid.ui.reusable.buttons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import dev.benedek.syncthingandroid.ui.reusable.ButtonSmallTokens
import dev.benedek.syncthingandroid.ui.reusable.OutlinedButtonTokens
import dev.benedek.syncthingandroid.ui.reusable.fromToken
import dev.benedek.syncthingandroid.ui.reusable.value

@Composable
fun DenyButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier.Companion,
	enabled: Boolean = true,
	shape: Shape = ButtonDefaults.outlinedShape,
	colors: ButtonColors? = null,
	elevation: ButtonElevation? = null,
	border: BorderStroke? = null,
	contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
	interactionSource: MutableInteractionSource? = null,
	content: @Composable RowScope.() -> Unit,
) {
	OutlinedButton(
		onClick = onClick,
		modifier = modifier,
		enabled = enabled,
		shape = shape,
		colors = colors ?: ButtonDefaults.outlinedButtonColors(
			contentColor = MaterialTheme.colorScheme.error,
			disabledContentColor = MaterialTheme.colorScheme.fromToken(OutlinedButtonTokens.DisabledLabelTextColor)
				.copy(alpha = OutlinedButtonTokens.DisabledLabelTextOpacity)
		),
		elevation = elevation,
		border = border ?: BorderStroke(
			width = ButtonSmallTokens.OutlinedOutlineWidth,
			color =
				if (enabled) {
					MaterialTheme.colorScheme.error
				} else {
					OutlinedButtonTokens.OutlineColor.value.copy(
						alpha = OutlinedButtonTokens.DisabledContainerOpacity
					)
				},
		),
		contentPadding = contentPadding,
		interactionSource = interactionSource,
		content = content

	)
}
