package dev.benedek.syncthingandroid.ui.main

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.util.Log
import android.widget.Toast
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.ReportDrawn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ChipColors
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.activities.DeviceActivity
import dev.benedek.syncthingandroid.activities.DeviceActivity.Companion.EXTRA_IS_CREATE
import dev.benedek.syncthingandroid.activities.FolderActivity
import dev.benedek.syncthingandroid.model.DeviceSort
import dev.benedek.syncthingandroid.model.FolderSort
import dev.benedek.syncthingandroid.model.Sort
import dev.benedek.syncthingandroid.service.SyncthingService
import dev.benedek.syncthingandroid.ui.icons.ContentCopy
import dev.benedek.syncthingandroid.ui.icons.Share
import dev.benedek.syncthingandroid.ui.reusable.layout.AppScaffold
import dev.benedek.syncthingandroid.ui.reusable.AssistChipTokens
import dev.benedek.syncthingandroid.ui.reusable.cards.NotificationContainer
import dev.benedek.syncthingandroid.ui.reusable.dialogs.CustomDialog
import dev.benedek.syncthingandroid.ui.reusable.layout.ThemedHorizontalDivider
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls
import dev.benedek.syncthingandroid.util.ThemeControls.isBlurEnabled
import dev.benedek.syncthingandroid.viewmodel.FolderViewModel
import dev.benedek.syncthingandroid.viewmodel.MainViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Main(viewModel: MainViewModel, exit: () -> Unit) {
	val context = LocalContext.current
	val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
	val scope = rememberCoroutineScope()

	val density = LocalDensity.current

	val pagerState = rememberPagerState(pageCount = { 2 })
	var pagerScrollEnabled by remember { mutableStateOf(true) }

	val drawerBlurAmount by remember {
		derivedStateOf {

			if (!isBlurEnabled) {
				0.dp
			} else if (drawerState.currentOffset.isNaN()) {
				// Fallback before the drawer's layout has been measured
				if (drawerState.currentValue == DrawerValue.Open) ThemeControls.blurRadius.dp else 0.dp
			} else {
				// ModalDrawerSheet max width: 360.dp, or screen width if screen width < 360.dp
				val actualDrawerWidthPx = with(density) { actualDrawerWidth.toPx() }

				val openFraction =
					1f - (abs(drawerState.currentOffset) / actualDrawerWidthPx).coerceIn(0f, 1f)

				Log.d(
					"DRAWER",
					"actualDrawerWidthPx: $actualDrawerWidthPx, drawerState.currentOffset: ${drawerState.currentOffset}"
				)
				(openFraction * ThemeControls.blurRadius).dp
			}
		}
	}

	var predictiveBackProgress by remember { mutableFloatStateOf(0f) }

	PredictiveBackHandler(drawerState.isOpen) { progress: Flow<BackEventCompat> ->
		try {
			progress.collect { backEvent ->
				predictiveBackProgress = backEvent.progress
			}
			// This block is executed only if the gesture completes successfully.
			scope.launch {
				drawerState.close()
				animate(predictiveBackProgress, 0f) { value, _ ->
					predictiveBackProgress = value
				}
			}
		} catch (_: CancellationException) {
			predictiveBackProgress = 0f
		} finally {

		}
	}


	val dialogBlurAmount by animateFloatAsState(
		targetValue = if (isBlurEnabled &&
			(viewModel.showDeviceIdDialog || viewModel.showExitDialog || viewModel.showRestartDialog)
		) ThemeControls.blurRadius.toFloat() else 0f,
		label = "DialogBlurAnimation"
	)





	ModalNavigationDrawer(
		drawerContent = {
			MainModalDrawerSheet(
				{ predictiveBackProgress },
				{ drawerState },
				viewModel
			)
		},
		drawerState = drawerState
	) {
		Box(
			Modifier
				.fillMaxSize()
				.blur(max(drawerBlurAmount, dialogBlurAmount.dp))
		) {
			val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
			AppScaffold(
				Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
				topBar = {
					MyTopAppBar(viewModel, scrollBehavior, {pagerState.currentPage}) {
						scope.launch {
							drawerState.apply { if (isClosed) open() else close() }
						}
					}
				},
				floatingActionButton = {
					FloatingActionButton({
						when (pagerState.currentPage) {
							0 -> {
								val intent = Intent(context, FolderActivity::class.java)
									.putExtra(EXTRA_IS_CREATE, true)
								context.startActivity(intent)
							}

							1 -> {
								val intent = Intent(context, DeviceActivity::class.java)
									.putExtra(DeviceActivity.EXTRA_IS_CREATE, true)
								context.startActivity(intent)
							}

							else -> {
								Toast.makeText(
									context,
									"Invalid page, this should never happen!",
									Toast.LENGTH_SHORT
								)
									.show()
								Log.wtf("FAB onClick", "Invalid page, this should never happen!")
							}
						}
					}) {
						Icon(Icons.Outlined.Add, "Add")
					}
				},
				bottomBar = {
					NavigationBar {
						NavigationBarItem(
							pagerState.currentPage == 0,
							{ scope.launch { pagerState.animateScrollToPage(0) } },
							{
								Icon(
									Icons.Outlined.Folder,
									stringResource(R.string.folders_fragment_title)
								)
							},
							label = { Text(stringResource(R.string.folders_fragment_title)) }
						)
						NavigationBarItem(
							pagerState.currentPage == 1,
							{ scope.launch { pagerState.animateScrollToPage(1) } },
							{
								Icon(
									Icons.Outlined.Devices,
									stringResource(R.string.devices_fragment_title)
								)
							},
							label = { Text(stringResource(R.string.devices_fragment_title)) }
						)
					}
				}
			) { paddingValues ->

				val folderStatusesMap by viewModel.dbStatuses.collectAsStateWithLifecycle()

				HorizontalPager(
					state = pagerState,
					userScrollEnabled = pagerScrollEnabled,
					modifier = Modifier
						.fillMaxSize()
						.padding(paddingValues)
						.pointerInput(Unit) {
							awaitEachGesture {
								awaitFirstDown(requireUnconsumed = false)

								// HACK: Make the swipe on the first page open the drawer
								do {
									val event = awaitPointerEvent()
									val change = event.changes.firstOrNull()

									if (change != null) {
										val dragX = change.position.x - change.previousPosition.x

										if (!pagerState.canScrollBackward && dragX > 0f && pagerState.currentPageOffsetFraction == 0f) {
											pagerScrollEnabled = false
										}
									}
								} while (event.changes.any { it.pressed })

								pagerScrollEnabled = true
							}
						}
				) { page ->
					when (page) {
						0 -> FolderList(
							viewModel.folders,
							folderStatusesMap,
						)

						1 -> DeviceList(
							viewModel.devices,
							viewModel.systemConnections,
						)
					}
					if (viewModel.devices != null && viewModel.folders != null) ReportDrawn() // Maybe there's a better place to put this.
				}

				// Dialogs
				if (viewModel.showDeviceIdDialog) {
					if (viewModel.systemStatus?.myID != null) {
						QrCodeDialog(
							viewModel.systemStatus!!.myID!!,
							{ viewModel.showDeviceIdDialog = false },
							remember { viewModel.generateQrBitmap(viewModel.systemStatus!!.myID)!! }
						)
					} else {
						viewModel.showDeviceIdDialog = false
						Toast.makeText(
							context,
							R.string.could_not_access_deviceid,
							Toast.LENGTH_SHORT
						)
							.show()
					}
				}

				if (viewModel.showRestartDialog)
					RestartDialog(viewModel, context)
				if (viewModel.showExitDialog)
					ExitDialog(viewModel, context, exit)


			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyTopAppBar(
	viewModel: MainViewModel,
	scrollBehavior: TopAppBarScrollBehavior,
	currentPage: () -> Int,
	onMenuClick: () -> Unit
) {
	val scope = rememberCoroutineScope()

	val barColors = TopAppBarDefaults.topAppBarColors(
		containerColor = MaterialTheme.colorScheme.background,
		titleContentColor = MaterialTheme.colorScheme.onBackground,
		scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
	)

	val isScrolled by remember(scrollBehavior) {
		derivedStateOf { scrollBehavior.state.overlappedFraction > 0.01f }
	}

	val containerColor = animateColorAsState(
		targetValue = if (isScrolled) barColors.scrolledContainerColor else barColors.containerColor,
		//animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
		label = "TopBarContainerColor",
	)

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.drawBehind{ drawRect(containerColor.value) } // Maybe can add blur this way
			.pointerInput(Unit) {}
	) {
		TopAppBar(
			title = { Text(stringResource(R.string.app_name)) },
			navigationIcon = {
				IconButton(
					onClick = onMenuClick,
				) {
					Icon(
						Icons.Outlined.Menu,
						stringResource(R.string.menu)
					)
				}
			},
			actions = {
				SortMenu(viewModel, currentPage())
			},
			colors = barColors.copy(
				containerColor = Color.Transparent,
				scrolledContainerColor = Color.Transparent
			),
			scrollBehavior = scrollBehavior
		)
		ThemedHorizontalDivider()

		CompositionLocalProvider(LocalContentColor provides barColors.titleContentColor) {
			Box(
				modifier = Modifier
					.fillMaxWidth()
					// Match horizontal cutouts/insets without re-applying the top status bar inset
					.windowInsetsPadding(
						TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal)
					)
			) {
				NotificationContainer(listOf(), Modifier.fillMaxWidth())
			}
		}

	}
}

@Composable
fun SortMenu(viewModel: MainViewModel, currentPage: Int) {
	val contentColor = MaterialTheme.colorScheme.onSurface
	val isFolderPage = currentPage == 0

	/**
	 * Size according to https://m3.material.io/components/chips/specs
	 */
	val iconSize = 18.dp
	val scaleY =
		if (if (isFolderPage) viewModel.folderAscending else viewModel.deviceAscending) -1f else 1f

	val currentSortedByResId =
		if (isFolderPage) viewModel.foldersSortedBy.resId
		else viewModel.devicesSortedBy.resId

	var expanded by remember { mutableStateOf(false) }

	Box(Modifier.wrapContentSize(Alignment.TopStart).padding(end = 16.dp)) {
		AssistChip(
			onClick = { expanded = !expanded },
			label = { Text(stringResource(currentSortedByResId)) },
			leadingIcon = {
				Icon(
					Icons.AutoMirrored.Outlined.Sort,
					null,
					Modifier
						.size(iconSize)
						.scale(1f, scaleY),
					tint = contentColor
				)
			},
			colors = ChipColors(
				containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
					alpha = 1 / 3f
				),
				labelColor = MaterialTheme.colorScheme.onSurface,
				leadingIconContentColor = MaterialTheme.colorScheme.primary,
				trailingIconContentColor = MaterialTheme.colorScheme.primary,
				disabledContainerColor = Color.Transparent,
				disabledLabelColor = MaterialTheme.colorScheme.onSurface
					.copy(alpha = AssistChipTokens.DisabledLabelTextOpacity),
				disabledLeadingIconContentColor =
					MaterialTheme.colorScheme.onSurface
						.copy(alpha = AssistChipTokens.DisabledIconOpacity),
				disabledTrailingIconContentColor =
					MaterialTheme.colorScheme.onSurface
						.copy(alpha = AssistChipTokens.DisabledIconOpacity),
			),
			border = null
		)
		DropdownMenu(
			expanded = expanded,
			onDismissRequest = { expanded = false }
		) {
			val isAscending =
				if (isFolderPage) viewModel.folderAscending else viewModel.deviceAscending
			val toggleAscending = {
				if (isFolderPage) viewModel.folderAscending =
					!viewModel.folderAscending
				else viewModel.deviceAscending = !viewModel.deviceAscending
			}
			val sortEntries: List<Sort> =
				if (isFolderPage) FolderSort.entries
				else DeviceSort.entries

			val setSortedBy: (Sort) -> Unit = { sort ->
				if (isFolderPage) viewModel.foldersSortedBy = sort as FolderSort
				else viewModel.devicesSortedBy = sort as DeviceSort
			}
			val sortedBy: Sort =
				if (isFolderPage) viewModel.foldersSortedBy else viewModel.devicesSortedBy

			for (sort in sortEntries)
				DropdownMenuItem(
					text = { Text(stringResource(sort.resId)) },
					onClick = {
						setSortedBy(sort)
						expanded = false
					},
					trailingIcon = {
						RadioButton(
							selected = sort == sortedBy,
							onClick = null
						)
					}
				)

			HorizontalDivider()
			DropdownMenuItem(
				trailingIcon = {
					Checkbox(
						checked = isAscending,
						onCheckedChange = null
					)
				},
				text = { Text("Ascending") },
				onClick = {
					toggleAscending()
					expanded = false
				}
			)
		}
	}
}

// DIALOGS

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun QrCodeDialog(
	deviceId: String,
	onDismissRequest: () -> Unit,
	qrCode: Bitmap
) {
	CustomDialog(
		stringResource(R.string.device_id),
		null,
		onDismissRequest,
		null,
		"",
		stringResource(R.string.finish)
	) {
		val clipboard = LocalClipboard.current
		val scope = rememberCoroutineScope()
		val context = LocalContext.current

		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			Row(Modifier.fillMaxWidth()) {
				Text(
					deviceId,
					Modifier
						.weight(1f)
						.padding(vertical = 6.dp),
					fontSize = MaterialTheme.typography.bodySmall.fontSize,
					fontFamily = FontFamily.Monospace,
					lineHeight = 15.sp,
					letterSpacing = 0.25.sp
				)
				IconButton({
					val clipData =
						ClipData.newPlainText(context.getString(R.string.device_id), deviceId)
					val clipEntry = ClipEntry(clipData)
					scope.launch { clipboard.setClipEntry(clipEntry) }
				}) {
					Icon(
						rememberVectorPainter(ContentCopy),
						stringResource(android.R.string.copy)
					)
				}
				val sendIntent: Intent = Intent().apply {
					action = Intent.ACTION_SEND
					putExtra(Intent.EXTRA_TEXT, deviceId)
					type = "text/plain"
				}
				val shareIntent = Intent.createChooser(sendIntent, null)
				IconButton({ context.startActivity(shareIntent) }) {
					Icon(
						rememberVectorPainter(Share),
						stringResource(R.string.share_title)
					)
				}
			}

			Image(
				qrCode.asImageBitmap(),
				null,
				Modifier
					.padding(vertical = 10.dp)
					.fillMaxWidth(0.8f),
				contentScale = ContentScale.FillWidth
			)
		}
	}
}

@Composable
fun RestartDialog(viewModel: MainViewModel, context: Context) {
	val onDismissRequest = { viewModel.showRestartDialog = false }
	AlertDialog(
		confirmButton = {
			TextButton(
				onClick = {
					val intent = Intent(context, SyncthingService::class.java).apply {
						action = SyncthingService.ACTION_RESTART
					}
					context.startService(intent)
					onDismissRequest()
				}
			) {
				Text(stringResource(android.R.string.ok))
			}
		},
		dismissButton = {
			TextButton(
				onClick = onDismissRequest
			) {
				Text(stringResource(android.R.string.cancel))
			}
		},
		title = {
			Text(
				stringResource(R.string.restart_question),
				fontSize = MaterialTheme.typography.titleLarge.fontSize
			)
		},
		text = {
			Text(
				stringResource(R.string.restart_description),
				fontSize = MaterialTheme.typography.labelLarge.fontSize
			)
		},
		onDismissRequest = onDismissRequest,
		modifier = Modifier,
	)
}

@Composable
fun ExitDialog(viewModel: MainViewModel, context: Context, exit: () -> Unit) {
	val onDismissRequest = { viewModel.showExitDialog = false }
	AlertDialog(
		confirmButton = {
			TextButton(
				onClick = exit
			) {
				Text(stringResource(android.R.string.ok))
			}
		},
		dismissButton = {
			TextButton(
				onClick = onDismissRequest
			) {
				Text(stringResource(android.R.string.cancel))

			}
		},
		title = {
			Text(
				stringResource(R.string.exit_question),
				fontSize = MaterialTheme.typography.titleLarge.fontSize
			)
		},
		text = {
			Text(
				stringResource(R.string.exit_description),
				fontSize = MaterialTheme.typography.labelLarge.fontSize
			)
		},
		onDismissRequest = onDismissRequest,
		modifier = Modifier,
	)
}


// PREVIEWS

@Preview
@Composable
fun MainPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Main(viewModel<MainViewModel>()) {}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showSystemUi = false, showBackground = false, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun TopBarPreview() {
	SyncthingandroidTheme() {
		MyTopAppBar(
			viewModel(),
			TopAppBarDefaults.pinnedScrollBehavior(),
			{1},
			{}
		)
	}
}

@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun QrCodeDialogPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Box(Modifier.fillMaxSize()) {
			QrCodeDialog(
				"SAKD75B-GZGOLNW-G5MFIJU-24GFFJG-SES7W7L-KQKKSFJ-TUT4FVA-GTZMDAE",
				{ },
				remember { MainViewModel().generateQrBitmap("SAKD75B-GZGOLNW-G5MFIJU-24GFFJG-SES7W7L-KQKKSFJ-TUT4FVA-GTZMDAE")!! }
			)
		}
	}
}

@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun RestartDialogPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Box(Modifier.fillMaxSize()) { RestartDialog(viewModel(), LocalContext.current) }
	}
}

@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun ExitDialogPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Box(Modifier.fillMaxSize()) { ExitDialog(viewModel(), LocalContext.current) {} }
	}
}
