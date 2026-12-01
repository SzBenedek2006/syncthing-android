package dev.benedek.syncthingandroid.ui.reusable.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
	modifier: Modifier = Modifier,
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

	AppScaffold(
		modifier = modifier,
		topBar = {
			Column() {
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
		bottomBar = bottomBar,
		snackbarHost = snackbarHost,
		floatingActionButton = floatingActionButton,
		floatingActionButtonPosition = floatingActionButtonPosition,
		containerColor = containerColor,
		contentColor = contentColor,
		contentWindowInsets = contentWindowInsets,
		content = content
	)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
	modifier: Modifier = Modifier,
	topBar: @Composable () -> Unit = {},
	bottomBar: @Composable () -> Unit = {},
	snackbarHost: @Composable () -> Unit = {},
	floatingActionButton: @Composable () -> Unit = {},
	floatingActionButtonPosition: FabPosition = FabPosition.End,
	containerColor: Color = MaterialTheme.colorScheme.background,
	contentColor: Color = contentColorFor(containerColor),
	contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
	content: @Composable (PaddingValues) -> Unit,
) {
	val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

	Scaffold(
		modifier.nestedScroll(scrollBehavior.nestedScrollConnection),

		// Bars
		topBar,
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

// PREVIEWS
@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun AppScaffoldPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		AppScaffold(
			modifier = Modifier,
			topAppBarTitle = "Preview",
			bottomBar = {},
			snackbarHost = {},
			floatingActionButton = {},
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
