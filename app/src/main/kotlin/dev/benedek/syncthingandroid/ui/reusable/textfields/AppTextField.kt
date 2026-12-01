package dev.benedek.syncthingandroid.ui.reusable.textfields

import android.annotation.SuppressLint
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls

@Composable
fun AppTextField(
	@SuppressLint("ModifierParameter")
	modifier: Modifier = Modifier.fillMaxWidth(),
	value: String = "",
	onValueChange: ((String) -> Unit)? = null,
	readOnly: Boolean = false,
	enabled: Boolean = true,
	colors: TextFieldColors = TextFieldDefaults.colors(
		focusedContainerColor = Color.Transparent,
		unfocusedContainerColor = Color.Transparent,
		focusedIndicatorColor = Color.Transparent,
		unfocusedIndicatorColor = Color.Transparent,
		errorIndicatorColor = Color.Transparent
	),
	label: String? = null,
	placeholder: String? = null,
	leadingIconPainter: Painter? = null,
	keyboardOptions: KeyboardOptions = KeyboardOptions(
		capitalization = KeyboardCapitalization.Words,
		keyboardType = KeyboardType.Text
	),
) {

	TextField(
		value = value,
		onValueChange = onValueChange ?: {},
		modifier = modifier,
		enabled = enabled,
		readOnly = readOnly,
		label = { if (label != null) Text(label) },
		placeholder = { if (placeholder != null) Text(placeholder) },
		leadingIcon = {
			if (leadingIconPainter != null) Icon(leadingIconPainter, null)
		},
		keyboardOptions = keyboardOptions,
		colors = colors
	)
}

@Composable
fun AppTextField(
	@SuppressLint("ModifierParameter")
	modifier: Modifier = Modifier.fillMaxWidth(),
	value: String = "",
	onValueChange: ((String) -> Unit)? = null,
	readOnly: Boolean = false,
	enabled: Boolean = true,
	colors: TextFieldColors = TextFieldDefaults.colors(
		focusedContainerColor = Color.Transparent,
		unfocusedContainerColor = Color.Transparent,
		focusedIndicatorColor = Color.Transparent,
		unfocusedIndicatorColor = Color.Transparent,
		errorIndicatorColor = Color.Transparent
	),
	@StringRes label: Int? = null,
	@StringRes placeholder: Int? = null,
	@DrawableRes leadingIconPainter: Int? = null,
	keyboardOptions: KeyboardOptions = KeyboardOptions(
		capitalization = KeyboardCapitalization.Words,
		keyboardType = KeyboardType.Text
	)
) {
	val label = if (label != null) stringResource(label) else null
	val placeholder = if (placeholder != null) stringResource(placeholder) else null
	val leadingIconPainter =
		if (leadingIconPainter != null) painterResource(leadingIconPainter) else null


	AppTextField(
		modifier,
		value,
		onValueChange,
		readOnly,
		enabled,
		colors,
		label,
		placeholder,
		leadingIconPainter,
		keyboardOptions
	)
}

@Composable
fun AppTextField(
	@SuppressLint("ModifierParameter")
	modifier: Modifier = Modifier.fillMaxWidth(),
	state: TextFieldState,
	readOnly: Boolean = false,
	enabled: Boolean = true,
	colors: TextFieldColors = TextFieldDefaults.colors(
		focusedContainerColor = Color.Transparent,
		unfocusedContainerColor = Color.Transparent,
		focusedIndicatorColor = Color.Transparent,
		unfocusedIndicatorColor = Color.Transparent,
		errorIndicatorColor = Color.Transparent
	),
	label: String? = null,
	placeholder: String? = null,
	leadingIconPainter: Painter? = null,
	inputTransformation: InputTransformation? = null,
	outputTransformation: OutputTransformation? = null,
	keyboardOptions: KeyboardOptions = KeyboardOptions(
		capitalization = KeyboardCapitalization.Words,
		keyboardType = KeyboardType.Text
	)
) {
	TextField(
		state = state,
		modifier = modifier,
		enabled = enabled,
		readOnly = readOnly,
		label = { if (label != null) Text(label) },
		placeholder = { if (placeholder != null) Text(placeholder) },
		leadingIcon = {
			if (leadingIconPainter != null) Icon(leadingIconPainter, null)
		},
		inputTransformation = inputTransformation,
		outputTransformation = outputTransformation,
		keyboardOptions = keyboardOptions,
		colors = colors
	)
}

@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun AppTextFieldPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface {
			AppTextField(
				Modifier.padding(16.dp),
				"Test Value",
				label = "Label",
				placeholder = "Placeholder"
			)
		}
	}
}
