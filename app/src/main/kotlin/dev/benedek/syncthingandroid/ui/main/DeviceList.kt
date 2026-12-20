package dev.benedek.syncthingandroid.ui.main

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.activities.DeviceActivity
import dev.benedek.syncthingandroid.activities.DeviceActivity.Companion.EXTRA_IS_CREATE
import dev.benedek.syncthingandroid.http.dto.SystemConnections
import dev.benedek.syncthingandroid.model.Device
import dev.benedek.syncthingandroid.service.SyncthingService.Companion.EXTRA_DEVICE_ID
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.ui.theme.extendedColorScheme
import dev.benedek.syncthingandroid.util.ThemeControls
import dev.benedek.syncthingandroid.util.Util.readableTransferRate

@Composable
fun DeviceList(
	devices: List<Device>?,
	systemConnections: SystemConnections,
) {
	if (devices == null) {
		Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
	} else if (devices.isEmpty()) {
		Box(Modifier.fillMaxSize(), Alignment.Center) {
			Text(text = stringResource(R.string.devices_list_empty))
		}
	} else {
		LazyColumn(Modifier.fillMaxSize()) {
			items(
				devices,
			) { device ->
				DeviceListItem(
					device,
					systemConnections.connections?.get(device.deviceID)
				)
			}
		}
	}
}


@Composable
fun DeviceListItem(
	device: Device,
	deviceStatus: SystemConnections.DeviceStatus?
) {
	val context = LocalContext.current
	val localizedDeviceStatus = getLocalizedDeviceStatus(deviceStatus, context)

	Row(
		Modifier
			.fillMaxWidth()
			.clickable(
				onClickLabel = device.displayName,
				onClick = {
					val intent = Intent(context, DeviceActivity::class.java)
					intent.putExtra(EXTRA_IS_CREATE, false)
					intent.putExtra(EXTRA_DEVICE_ID, device.deviceID)
					context.startActivity(intent)
				}
			)
			.padding(16.dp, 8.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Column(Modifier.fillMaxWidth()) {
			Row(
				Modifier.fillMaxWidth(),
				Arrangement.SpaceBetween,
				Alignment.Bottom
			) {
				Text(
					text = device.displayName,
					modifier = Modifier
						.weight(1f)
						.padding(end = 8.dp),
					color = MaterialTheme.colorScheme.onSurface.copy(if (device.name.isEmpty()) 0.5f else 1f),
					style = MaterialTheme.typography.titleMedium,
					overflow = TextOverflow.Ellipsis,
					maxLines = 1
				)

				Text(
					text = localizedDeviceStatus.status,
					color = localizedDeviceStatus.color,
					style = MaterialTheme.typography.labelMedium
				)
			}

			Row {
				Text(
					text = stringResource(R.string.download_title_colon) + " ",
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					style = MaterialTheme.typography.bodySmall
				)
				Text(
					text = readableTransferRate(context, deviceStatus?.inBits ?: 0L),
					style = MaterialTheme.typography.bodySmall
				)
			}

			Row {
				Text(
					text = stringResource(R.string.upload_title_colon) + " ",
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					style = MaterialTheme.typography.bodySmall
				)
				Text(
					text = readableTransferRate(context, deviceStatus?.outBits ?: 0L),
					style = MaterialTheme.typography.bodySmall
				)
			}
		}
	}
}

data class LocalizedDeviceStatus(
	var download: String = "",
	var upload: String = "",
	var status: String = "",
	var color: Color = Color.Unspecified
)

@Composable
fun getLocalizedDeviceStatus(
	deviceStatus: SystemConnections.DeviceStatus?,
	context: Context
): LocalizedDeviceStatus {
	val onSurface = MaterialTheme.colorScheme.onSurface
	val blue = MaterialTheme.extendedColorScheme.blue.color
	val green = MaterialTheme.extendedColorScheme.green.color
	val red = MaterialTheme.extendedColorScheme.red.color



	return remember(deviceStatus, context) {
		val localizedDeviceStatus = LocalizedDeviceStatus()
		if (deviceStatus == null) {
			localizedDeviceStatus.download = readableTransferRate(context, 0)
			localizedDeviceStatus.upload = readableTransferRate(context, 0)
			localizedDeviceStatus.status = context.getString(R.string.device_state_unknown)
			localizedDeviceStatus.color = red

			localizedDeviceStatus
		} else if (deviceStatus.paused) {
			localizedDeviceStatus.download = readableTransferRate(context, 0)
			localizedDeviceStatus.upload = readableTransferRate(context, 0)
			localizedDeviceStatus.status = context.getString(R.string.device_paused)
			localizedDeviceStatus.color = onSurface

			localizedDeviceStatus
		} else if (deviceStatus.connected) {
			localizedDeviceStatus.download = readableTransferRate(context, deviceStatus.inBits)
			localizedDeviceStatus.upload = readableTransferRate(context, deviceStatus.outBits)
			if (deviceStatus.completion == 100) {
				localizedDeviceStatus.status = context.getString(R.string.device_up_to_date)
				localizedDeviceStatus.color = green
			} else {
				localizedDeviceStatus.status =
					context.getString(R.string.device_syncing, deviceStatus.completion)
				localizedDeviceStatus.color = blue
			}

			localizedDeviceStatus
		} else {
			localizedDeviceStatus.download = readableTransferRate(context, 0)
			localizedDeviceStatus.upload = readableTransferRate(context, 0)
			localizedDeviceStatus.status = context.getString(R.string.device_disconnected)
			localizedDeviceStatus.color = red

			localizedDeviceStatus
		}
	}

}

@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun DeviceListPreview() {
	SyncthingandroidTheme(
		dynamicColor = ThemeControls.isMonetEnabled,
		darkTheme = ThemeControls.PREVIEW_DARK_THEME
	) {
		Surface { DeviceList(emptyList(), SystemConnections()) }
	}
}

@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun DeviceListItemPreview() {
	SyncthingandroidTheme(
		dynamicColor = ThemeControls.isMonetEnabled,
		darkTheme = ThemeControls.PREVIEW_DARK_THEME
	) {
		Surface { DeviceListItem(Device(), SystemConnections.DeviceStatus()) }
	}
}
