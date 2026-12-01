package dev.benedek.syncthingandroid.ui.reusable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
	modifier: Modifier = Modifier.Companion,
	//topBar: @Composable () -> Unit = {},
	topAppBarTitle: String = "",
	bottomBar: @Composable () -> Unit = {},
	snackbarHost: @Composable () -> Unit = {},
	floatingActionButton: @Composable () -> Unit = {},
	floatingActionButtonPosition: FabPosition = FabPosition.End,
	containerColor: Color = MaterialTheme.colorScheme.background,
	contentColor: Color = contentColorFor(containerColor),
	contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
	topNavigationOnClick: (() -> Unit)? = null,
	topNavigationActive: Boolean = true,
	topNavigationIcon: ImageVector? = null,
	topActions: @Composable () -> Unit = {},
	content: @Composable (PaddingValues) -> Unit,
) {
	val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

	Scaffold(
		modifier.nestedScroll(scrollBehavior.nestedScrollConnection),

		// Bars
		{
			Column {
				TopAppBar(
					title = { Text(topAppBarTitle) },
					navigationIcon = {
						if (topNavigationOnClick != null) {
							IconButton(
								onClick = topNavigationOnClick,
								enabled = topNavigationActive
							) {
								Icon(
									topNavigationIcon ?: Icons.AutoMirrored.Outlined.ArrowBack,
									stringResource(R.string.menu)
								)
							}
						}
					},
					actions = { topActions() },
					colors = TopAppBarDefaults.topAppBarColors(
						containerColor = MaterialTheme.colorScheme.background,
						titleContentColor = MaterialTheme.colorScheme.onBackground,
						scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
					),
					scrollBehavior = scrollBehavior
				)
				ThemedHorizontalDivider()
			}
		},
		bottomBar,
		snackbarHost,
		floatingActionButton,


		// Passing through
		floatingActionButtonPosition,
		containerColor,
		contentColor,
		contentWindowInsets,
		content
	)
}

@Composable
fun ThemedHorizontalDivider(
	modifier: Modifier = Modifier.Companion,
	thickness: Dp = ThemeControls.dividerThickness.dp,
	color: Color = DividerDefaults.color,
) {
	if (ThemeControls.showDividers) {
		HorizontalDivider(modifier, thickness, color)
	}
}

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


data class Notification(
	val title: String,
	val description: String,
	val actions: List<() -> Unit>
)

// PREVIEWS
@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun AppScaffoldPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		AppScaffold(
			Modifier,
			"Preview",
			{},
			{},
			{},
			topNavigationOnClick = {},
			topNavigationActive = true,
			topNavigationIcon = Icons.AutoMirrored.Outlined.ArrowBack,
			topActions = {
				IconButton(
					onClick = {},
					enabled = true
				) {
					Icon(Icons.Filled.Done, "Localized description")
				}
			},

			) { innerPadding ->
			Box(
				Modifier
					.padding(innerPadding)
					.fillMaxSize(),
				Alignment.Center
			) {
				Text("Content")
			}
		}
	}
}


@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun ThemedHorizontalDividerPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface(Modifier.padding(16.dp)) { ThemedHorizontalDivider() }
	}
}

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
