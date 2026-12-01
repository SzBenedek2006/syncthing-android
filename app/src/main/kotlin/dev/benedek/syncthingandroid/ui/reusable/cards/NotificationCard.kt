package dev.benedek.syncthingandroid.ui.reusable.cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.ui.reusable.Notification
import dev.benedek.syncthingandroid.ui.reusable.NotificationAction
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme

@Composable
fun NotificationContainer(notificationCards: List<@Composable () -> Unit>, modifier: Modifier = Modifier) {
	Row(
		modifier,
		Arrangement.SpaceEvenly
	) {
		Text("First")
		Text("Second")
		Text("Third")
	}
}

@Composable
fun NotificationCard(notification: Notification, modifier: Modifier = Modifier) {
	Surface(modifier) {
		Column(Modifier.fillMaxWidth().padding(16.dp)) {
			Row(
				Modifier,
				Arrangement.SpaceEvenly,
				Alignment.CenterVertically
			) {
				Column(Modifier.weight(1f)) { // Content and buttons
					Row() {
						Text(notification.title, style = MaterialTheme.typography.titleMedium)
					}
					Row() {
						Text(notification.description, style = MaterialTheme.typography.bodyMedium)
					}
				}
				IconButton({}) {
					Icon(Icons.Outlined.KeyboardArrowDown, null) // FIXME: Expand / collapse
				}
			}
			Row(
				Modifier.fillMaxWidth(),
				Arrangement.SpaceBetween
			) {
				for ((title, onClick) in notification.actions) {
					Button(onClick) {
						Text(title)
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
					"New folder request.",
					"Device XYXDDLOL wants to share folder 'abcdjfdklé'.",
					listOf(NotificationAction("Click", {}), NotificationAction("Click me too", {}))
				)
			)
	}
}
