package dev.benedek.syncthingandroid.ui.reusable

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDropDownMenu(
	label: String? = null,
	options: List<String>,
	initialIndex: Int,
	onSelectedIndexChange: (Int) -> Unit,
	focusManager: FocusManager = LocalFocusManager.current
) {
	var expanded by remember { mutableStateOf(false) }
	val textFieldState = rememberTextFieldState(options[initialIndex])

	ExposedDropdownMenuBox(expanded, { expanded = it }) {
		OutlinedTextField(
			state = textFieldState,
			modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
			readOnly = true,
			label = { if (label != null) Text(label) },
			trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
			lineLimits = TextFieldLineLimits.SingleLine
		)
		ExposedDropdownMenu(
			expanded = expanded,
			onDismissRequest = { expanded = false },
			containerColor = MenuDefaults.containerColor,
			shape = MenuDefaults.shape,
		) {
			options.forEachIndexed { index, option ->
				DropdownMenuItem(
					text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
					onClick = {
						textFieldState.setTextAndPlaceCursorAtEnd(option)
						onSelectedIndexChange(index)
						focusManager.clearFocus()
						expanded = false
					},
					contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
				)
			}
		}
	}
}

data class NotificationAction(
	val title: String,
	val onClick: () -> Unit,
)

data class Notification(
	val id: Int,
	val icon: ImageVector?,
	val title: String,
	val description: String,
	val actions: List<NotificationAction>
)


@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun AppDropDownMenuPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface(Modifier.padding(16.dp)) {
			AppDropDownMenu(
				"Select Option",
				listOf("Option 1", "Option 2", "Option 3"),
				0,
				{}
			)
		}
	}
}
