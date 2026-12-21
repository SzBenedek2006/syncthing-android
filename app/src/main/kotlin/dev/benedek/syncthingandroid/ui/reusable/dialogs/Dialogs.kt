package dev.benedek.syncthingandroid.ui.reusable.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.benedek.syncthingandroid.ui.reusable.layout.ThemedHorizontalDivider
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls

val dialogTonalElevation = 6.dp

@Composable
fun <K> SingleSelectDialog(
	title: String?,
	text: String?,
	items: Map<K, String>?,
	initialSelectedKey: K?,
	onSelect: (K) -> Unit,
	onDismiss: () -> Unit
) {
	val entryList: List<Map.Entry<K, String>>? =
		remember(items) { items?.entries?.toList() } // Convert to list efficiently
	val initialIndex: Int? = remember(entryList, initialSelectedKey) {
		entryList?.indexOfFirst { it.key == initialSelectedKey }?.takeIf { it >= 0 }
	}


	SingleSelectDialog(
		title,
		text,
		entryList?.map { it.value },
		initialIndex,
		{ index -> entryList?.let { onSelect(it[index].key) } },
		onDismiss
	)
}


@Composable
fun SingleSelectDialog(
	title: String?,
	text: String?,
	items: List<String>?,
	initialSelectedIndex: Int?,
	onSelect: (Int) -> Unit,
	onDismiss: () -> Unit
) {
	var selectedIndex by remember { mutableStateOf(initialSelectedIndex) }

	Dialog(onDismissRequest = onDismiss) {
		Surface(
			Modifier.Companion,
			MaterialTheme.shapes.extraLarge,
			tonalElevation = dialogTonalElevation
		) {
			Column(Modifier.widthIn(280.dp, 560.dp)) {
				Column(Modifier.padding(24.dp, 24.dp, 24.dp, 12.dp)) {
					if (title != null) {
						Text(title, style = MaterialTheme.typography.titleLarge)
					}
					if (title != null && text != null) {
						Spacer(Modifier.padding(2.dp))
					}
					if (text != null) {
						Text(text, style = MaterialTheme.typography.bodyMedium)
					}
				}

				ThemedHorizontalDivider(thickness = 1.dp)

				// Scrollable column instead of LazyColumn to avoid overload issues
				Column(
					Modifier
						.fillMaxWidth()
						.heightIn(max = 320.dp)
						.verticalScroll(rememberScrollState())
				) {
					items?.forEachIndexed { index, label ->
						Row(
							Modifier
								.clickable(
									role = Role.RadioButton,
									onClick = {
										selectedIndex = index
										onSelect(index)
										onDismiss()
									}
								)
								.padding(),
							verticalAlignment = Alignment.CenterVertically
						) {
							RadioButton(
								index == selectedIndex,
								null,
								Modifier.padding(24.dp, 8.dp)
							)
							Text(
								text = label,
								modifier = Modifier.weight(1f),
								style = MaterialTheme.typography.bodyLarge
							)
						}
					}
				}

				ThemedHorizontalDivider(thickness = 1.dp)

				Row(Modifier.fillMaxWidth(), Arrangement.End) {
					TextButton(
						onDismiss,
						Modifier.padding(end = 24.dp, top = 12.dp, bottom = 12.dp)
					) {
						Text("Cancel")
					}
				}
			}
		}
	}
}


@Composable
fun CustomDialog(
	title: String? = null,
	description: String? = null,
	onDismissRequest: () -> Unit,
	onOk: (() -> Unit)?,

	okText: String = stringResource(android.R.string.ok),
	cancelText: String = stringResource(android.R.string.cancel),
	content: @Composable (() -> Unit)? = null
) {

	val properties = DialogProperties()


	Dialog(onDismissRequest, properties) {
		val focusManager = LocalFocusManager.current
		Surface(
			Modifier
				.fillMaxWidth()
				.pointerInput(Unit) {
					detectTapGestures(onPress = { focusManager.clearFocus() })
				},
			MaterialTheme.shapes.extraLarge,
			tonalElevation = dialogTonalElevation
		) {
			Column(Modifier.padding(24.dp)) {
				if (title != null) {
					Text(title, style = MaterialTheme.typography.titleLarge)
				}
				if (description != null) {
					Text(description, style = MaterialTheme.typography.bodyMedium)
				}
				if (content != null) Spacer(Modifier.padding(4.dp))
				ThemedHorizontalDivider()
				if (content != null) {
					Surface(
						Modifier
							.weight(1f, false)
							.verticalScroll(rememberScrollState())
					) {
						content()
					}
					ThemedHorizontalDivider()
					Spacer(Modifier.padding(4.dp))
				}
				Row(Modifier.fillMaxWidth(), Arrangement.End) {
					TextButton(onDismissRequest) { Text(cancelText) }
					if (onOk != null) {
						TextButton(onOk) { Text(okText) }
					}
				}
			}
		}
	}
}

@Composable
fun DeleteDialog(
	onOk: () -> Unit,
	onCancel: (() -> Unit)? = null,
	title: String? = null,
	text: String? = null,
	onDismissRequest: (() -> Unit)? = null,
) {
	AlertDialog(
		onDismissRequest = onDismissRequest ?: onCancel ?: { },
		confirmButton = {
			TextButton(
				onClick = onOk
			) {
				Text(stringResource(android.R.string.ok))
			}
		},
		dismissButton = {
			TextButton(
				onClick = onCancel ?: onDismissRequest ?: {}
			) {
				Text(stringResource(android.R.string.cancel))
			}
		},
		title = title?.let { { Text(it) } },
		text = text?.let { { Text(it) } }
	)
}


@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun SingleSelectDialogPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Box(Modifier.fillMaxSize()) {
			SingleSelectDialog(
				"Title",
				"Description 1 2 3!",
				listOf("1", "2", "3", "Lorem ipsum dolor sit amet"),
				null,
				{},
				{}
			)
		}
	}
}

@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun CustomDialogPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		CustomDialog("Title", "Description", {}, {}) {
			Text("Content")
		}
	}
}
