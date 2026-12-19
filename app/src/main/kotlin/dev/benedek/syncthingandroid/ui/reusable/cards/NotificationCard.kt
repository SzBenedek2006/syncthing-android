package dev.benedek.syncthingandroid.ui.reusable.cards

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.ui.reusable.Notification
import dev.benedek.syncthingandroid.ui.reusable.NotificationAction
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme

// TODO: Multilang support
@Composable
fun NotificationContainer(
	notificationCard: @Composable (notification: Notification) -> Unit,
	notifications: List<Notification>,
	modifier: Modifier = Modifier,
	expandedByDefault: Boolean = true,
	onExpansionChanged: ((expand: Boolean) -> Unit)? = null
) {
	var expanded by rememberSaveable { mutableStateOf(expandedByDefault) }
	val roundness = 16.dp

	if (notifications.isEmpty()) {
		expanded = false
	}

	Surface(
		modifier,
		RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = roundness, bottomEnd = roundness),
		MaterialTheme.colorScheme.surfaceContainer
	) {
		Column(
			Modifier
				.fillMaxWidth()
				.animateContentSize(),
			horizontalAlignment = Alignment.End
		) {
			if (expanded) {
				LazyColumn(
					Modifier
						.padding(vertical = 16.dp, horizontal = 8.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp)
				) {
					items(notifications) {
						Box(Modifier.animateItem()) {
							notificationCard(it)
						}
					}
				}
			}

			Row(
				Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.End
			) {
				if (!expanded) {
					Column(
						Modifier.weight(1f).padding(horizontal = 16.dp),
						verticalArrangement = Arrangement.Center,
					) {
						AnimatedContent(
							targetState = notifications.firstOrNull(),
							transitionSpec = {
								(fadeIn() togetherWith fadeOut()).using(null)
							}
						) { notification ->
							notification?.let { notification ->
								Row(verticalAlignment = Alignment.CenterVertically) {
									notification.icon?.let {
										Icon(it, null, Modifier.padding(end = 8.dp))
									}
									Text(notification.title)
								}
							}
						}

						AnimatedVisibility(
							notifications.size > 1,
							enter = fadeIn() + expandVertically(),
							exit = fadeOut() + shrinkVertically()
						) {
							Row(verticalAlignment = Alignment.CenterVertically) {
								Icon(
									Icons.Outlined.Notifications,
									null,
									Modifier.padding(4.dp).requiredSize(16.dp),
									tint = LocalContentColor.current.copy(0.5f)
								)
								Text(
									"${notifications.size - 1} more.",
									color = LocalContentColor.current.copy(0.5f),
									style = MaterialTheme.typography.bodyMedium
								)
							}
						}
					}
				}
				AnimatedVisibility(notifications.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
					CompositionLocalProvider(
						LocalMinimumInteractiveComponentSize provides 0.dp
					) {
						IconButton(
							onClick = {
								expanded = !expanded
								onExpansionChanged?.invoke(expanded)
							},
							modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
						) {
							Icon(
								Icons.Outlined.KeyboardArrowDown,
								null,
								Modifier.rotate(if (expanded) 180f else 0f)
							)
						}
					}
				}
			}
		}
	}
}

@Composable
fun NotificationCard(
	notification: Notification,
	modifier: Modifier = Modifier,
	onExpansionChanged: ((expand: Boolean) -> Unit)? = null
) {
	var expanded by rememberSaveable { mutableStateOf(false) }

	Surface(
		modifier,
		MaterialTheme.shapes.extraLarge,
		MaterialTheme.colorScheme.secondaryContainer
	) {
		Column(Modifier.fillMaxWidth().padding(16.dp)) {
			Row(
				Modifier,
				Arrangement.SpaceEvenly,
				Alignment.CenterVertically
			) {
				Column(Modifier.weight(1f)) { // Content and buttons
					Row(verticalAlignment = Alignment.CenterVertically) {
						notification.icon?.let {
							Icon(it, null, Modifier.padding(end = 8.dp))
						}
						Text(
							notification.title,
							Modifier.animateContentSize(),
							overflow = if (!expanded) TextOverflow.Ellipsis else TextOverflow.Clip,
							maxLines = if (!expanded) 1 else Int.MAX_VALUE,
							style = MaterialTheme.typography.titleMedium
						)
					}
					Text(
						notification.description,
						Modifier.animateContentSize(),
						overflow = if (!expanded) TextOverflow.Ellipsis else TextOverflow.Clip,
						maxLines = if (!expanded) 1 else Int.MAX_VALUE,
						style = MaterialTheme.typography.bodyMedium
					)
				}
				IconButton({ expanded = !expanded; onExpansionChanged?.invoke(expanded) }) {
					Icon(Icons.Outlined.KeyboardArrowDown, null, Modifier.rotate(if (expanded) 180f else 0f))
				}
			}
			Row(
				Modifier.fillMaxWidth(),
				Arrangement.SpaceBetween
			) {
				for ((title, onClick) in notification.actions) {
					AnimatedVisibility(
						visible = expanded,
						enter = fadeIn() + expandVertically(),
						exit = fadeOut() + shrinkVertically(),
					) {
						Button(onClick) {
							Text(title)
						}
					}
				}
			}
		}
	}
}

@Preview(showSystemUi = false, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun NotificationCardPreview() {
	SyncthingandroidTheme() {
		NotificationCard(
			Notification(
				id = 0,
				icon = Icons.Outlined.Folder,
				title = "New folder request.",
				description = "Device XYXDDLOL wants to share folder 'abcdjfdklé'.",
				actions = listOf(NotificationAction("Click", {}), NotificationAction("Click me too", {}))
			)
		)
	}
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun NotificationContainerPreview() {
	SyncthingandroidTheme() {
		Column() {
			NotificationContainer(
				notificationCard = { NotificationCard(it) },
				notifications = List(1) {
					Notification(
						id = 0,
						icon = Icons.Outlined.Folder,
						title = "New folder request.",
						description = "Device XYXDDLOL wants to share folder 'abcdjfdklé'.",
						actions = listOf(
							NotificationAction("Click", {}),
							NotificationAction("Click me too", {})
						)
					)
				},
				modifier = Modifier.padding(16.dp)
			)
			NotificationContainer(
				notificationCard = { NotificationCard(it) },
				notifications = List(2) {
					Notification(
						id = 0,
						icon = Icons.Outlined.Folder,
						title = "New folder request.",
						description = "Device XYXDDLOL wants to share folder 'abcdjfdklé'.",
						actions = listOf(
							NotificationAction("Click", {}),
							NotificationAction("Click me too", {})
						)
					)
				},
				modifier = Modifier.padding(16.dp),
				expandedByDefault = false
			)
		}
	}
}
