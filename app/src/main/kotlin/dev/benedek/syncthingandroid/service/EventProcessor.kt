package dev.benedek.syncthingandroid.service

import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import dev.benedek.syncthingandroid.BuildConfig
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.activities.DeviceActivity
import dev.benedek.syncthingandroid.activities.DeviceActivity.Companion.EXTRA_IS_CREATE
import dev.benedek.syncthingandroid.activities.FolderActivity
import dev.benedek.syncthingandroid.http.dto.DbCompletion
import dev.benedek.syncthingandroid.http.dto.Event
import dev.benedek.syncthingandroid.service.RestApi.OnReceiveEventListener
import dev.benedek.syncthingandroid.service.SyncthingService.Companion.EXTRA_DEVICE_ID
import dev.benedek.syncthingandroid.service.SyncthingService.Companion.EXTRA_DEVICE_NAME
import dev.benedek.syncthingandroid.service.SyncthingService.Companion.EXTRA_FOLDER_ID
import dev.benedek.syncthingandroid.service.SyncthingService.Companion.EXTRA_FOLDER_LABEL
import dev.benedek.syncthingandroid.service.SyncthingService.Companion.EXTRA_NOTIFICATION_ID
import dev.benedek.syncthingandroid.util.atLeastSdk
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.Volatile
import kotlin.time.Duration.Companion.seconds
import kotlin.to

/**
 * Run by the syncthing service to convert syncthing events into local broadcasts.
 *
 * It uses [RestApi.getEvents] to read the pending events and wait for new events.
 */
class EventProcessor(
	private val context: Context,
	private val api: RestApi?
) : Runnable, OnReceiveEventListener {
	/**
	 * Use the MainThread for all callbacks and message handling,
	 * or we have to track down nasty threading problems.
	 */
	private val mainThreadHandler = Handler(Looper.getMainLooper())

	@Volatile
	private var lastEventId: Long = 0

	@Volatile
	private var shutdown = true


	private val preferences: SharedPreferences by lazy {
		PreferenceManager.getDefaultSharedPreferences(context)
	}
	val notificationHandler: NotificationHandler by lazy { NotificationHandler(context) }


	private val notifiedDevices = ConcurrentHashMap<String, Int>()
	private val notifiedFolders = ConcurrentHashMap<String, Int>()
	private fun Any?.asStringMapList(): List<Map<String, String>>? =
		(this as? List<*>)?.mapNotNull { item ->
			val map = item as? Map<*, *> ?: return@mapNotNull null
			buildMap(map.size) {
				for ([k, v] in map) {
					if (k is String && v is String) put(k, v)
				}
			}
		}

	override fun run() {
		// Restore the last event id if the event processor may have been restarted.
		if (lastEventId == 0L) {
			lastEventId = preferences.getLong(PREF_LAST_SYNC_ID, 0)
		}

		// First check if the event number ran backwards.
		// If that's the case we've to start at zero because syncthing was restarted.
		api?.getEvents(0, 1, object : OnReceiveEventListener {
			override fun onEvent(event: Event?) {
			}

			override fun onDone(lastId: Long) {
				if (lastId < lastEventId) lastEventId = 0

				Log.d(TAG, "Reading events starting with id $lastEventId")

				api.getEvents(lastEventId, 0, this@EventProcessor)
			}
		})
	}

	/**
	 * Performs the actual event handling.
	 */
	@RequiresPermission(POST_NOTIFICATIONS)
	override fun onEvent(event: Event?) {
		if (event == null) return
		val mapData = event.data as? Map<*, *>
		val type = event.type ?: return

		when (type) {
			"ConfigSaved" -> if (api != null) {
				Log.v(TAG, "Forwarding ConfigSaved event to RestApi to get the updated config.")
				api.reloadConfig()
			}

			// https://docs.syncthing.net/events/pendingdeviceschanged.html
			"PendingDevicesChanged" -> {
				mapData?.get("added").asStringMapList()?.forEach {
					onPendingDevicesChanged(added = it)
				}
				mapData?.get("removed").asStringMapList()?.forEach {
					onPendingDevicesChanged(removed = it)
				}
			}

			// https://docs.syncthing.net/events/pendingfolderschanged.html
			"PendingFoldersChanged" -> {
				mapData?.get("added").asStringMapList()?.forEach {
					onPendingFoldersChanged(added = it)
				}
				mapData?.get("removed").asStringMapList()?.forEach {
					onPendingFoldersChanged(removed = it)
				}
			}

			"FolderCompletion" -> {
				if (mapData != null) {
					val dbCompletion = DbCompletion().apply {
						completion = mapData["completion"] as? Double ?: 0.0
					}
					api?.setCompletionInfo(
						mapData["device"] as String?,  // deviceId
						mapData["folder"] as String?,  // folderId
						dbCompletion
					)
				}
			}



			"ItemFinished" -> {
				if (mapData == null) return
				val folder = mapData["folder"] as String?
				val folderPath = api?.folders?.firstOrNull { it?.id == folder }?.path
				val item = mapData["item"] as? String ?: return

				val updatedFile = File(folderPath, item)
				if (mapData["action"] != "delete") { // FIXME
					Log.i(TAG, "Rescanned file via MediaScanner: $updatedFile")
					MediaScannerConnection.scanFile(
						context,
						arrayOf(updatedFile.path),
						null,
						null
					)
				} else { // TODO: handle delete better
					/*
					Starting with Android 10/Q and targeting API level 29/removing legacy storage flag,
					reports of files being spuriously deleted came up.
					Best guess is that Syncthing directly interacted with the filesystem before,
					and there's a virtualization layer there now. Also, there's reports this API
					changed behaviour with scoped storage. In any case it now does not only
					update the media db, but actually delete the file on disk. Which is bad,
					as it can race with the creation of the same file and thus delete it. See:
					https://github.com/syncthing/syncthing-android/issues/1801
					https://github.com/syncthing/syncthing/issues/7974
					*/
					atLeastSdk(Build.VERSION_CODES.Q) {
						return
					}
					// https://stackoverflow.com/a/29881556/1837158
					Log.i(TAG, "Deleted file from MediaStore: $updatedFile")
					val contentUri = MediaStore.Files.getContentUri("external")
					val resolver = context.contentResolver
					resolver.delete(
						contentUri, "${MediaStore.Images.ImageColumns.DATA} = ?",
						arrayOf(updatedFile.path)
					)
				}
			}

			"Ping" -> {}
			"DeviceConnected", "DeviceDisconnected", "DeviceDiscovered", "DownloadProgress", "FolderPaused", "FolderScanProgress", "FolderSummary", "ItemStarted", "LocalIndexUpdated", "LoginAttempt", "RemoteDownloadProgress", "RemoteIndexUpdated", "Starting", "StartupComplete", "StateChanged" -> if (BuildConfig.DEBUG) {
				Log.v(TAG, "Ignored event $type, data ${event.data}")
			}

			else -> Log.v(TAG, "Unhandled event $type")
		}
	}

	override fun onDone(lastId: Long) {
		if (lastEventId < lastId) {
			lastEventId = lastId

			// Store the last EventId in case we get killed
			preferences.edit { putLong(PREF_LAST_SYNC_ID, lastEventId) }
		}

		synchronized(mainThreadHandler) {
			if (!shutdown) {
				mainThreadHandler.removeCallbacks(this)
				mainThreadHandler.postDelayed(this, EVENT_UPDATE_INTERVAL)
			}
		}
	}

	@RequiresPermission(POST_NOTIFICATIONS)
	fun start() {
		Log.d(TAG, "Starting event processor.")

		// Remove all pending callbacks and add a new one. This makes sure that only one
		// event poller is running at any given time.
		synchronized(mainThreadHandler) {
			shutdown = false
			mainThreadHandler.removeCallbacks(this)
			mainThreadHandler.postDelayed(this, EVENT_UPDATE_INTERVAL)
		}

		syncPendingRequests()
	}

	fun stop() {
		Log.d(TAG, "Stopping event processor.")
		synchronized(mainThreadHandler) {
			shutdown = true
			mainThreadHandler.removeCallbacks(this)
		}
	}

	/**
	 * Syncs pending device and folder requests with api to [EventProcessor]'s current state
	 */
	@RequiresPermission(POST_NOTIFICATIONS)
	private fun syncPendingRequests() {
		api?.getPendingDevices { devices ->
			devices ?: return@getPendingDevices
			(notifiedDevices.keys - devices.keys).forEach { key ->
				notifiedDevices.remove(key)?.let {
					notificationHandler.cancelConsentNotification(it)
				}
			}
			devices.forEach { [id, device] ->
				onPendingDevicesChanged(
					added = mapOf(
						"deviceID" to id,
						"name" to device.name.orEmpty(),
						"address" to device.address.orEmpty()
					)
				)
			}
		}

		api?.getPendingFolders { folders ->
			folders ?: return@getPendingFolders
			val keys = folders.flatMap { [folderId, folder] ->
				folder.offeredBy?.keys?.map { "$it/$folderId" }.orEmpty()
			}.toSet()
			(notifiedFolders.keys - keys).forEach { key ->
				notifiedFolders.remove(key)?.let { notificationHandler.cancelConsentNotification(it) }
			}
			folders.forEach { [folderId, folder] ->
				folder.offeredBy?.forEach { [deviceId, offered] ->
					onPendingFoldersChanged(
						mapOf(
							"deviceID" to deviceId,
							"folderID" to folderId,
							"folderLabel" to offered.label.orEmpty()
						)
					)
				}
			}
		}
	}

	/**
	 * Displays a consent notification for a newly pending folder share request, allowing the user
	 * to either accept it in [FolderActivity] (creating or updating the folder depending on whether
	 * it already exists locally) or ignore it via [SyncthingService.ACTION_IGNORE_FOLDER].
	 *
	 * Returns early without showing a notification if `"deviceID"` or `"folderID"` is missing from [added].
	 *
	 * @param added Map of pending folder fields from a `PendingFoldersChanged` event or
	 * [RestApi.getPendingFolders], expecting `"deviceID"` and `"folderID"`, and optionally `"folderLabel"`.
	 */
	@RequiresPermission(POST_NOTIFICATIONS)
	private fun onPendingFoldersChanged(
		added: Map<String, String>? = null,
		removed: Map<String, String>? = null
	) {
		if (removed != null) {
			val folderId = removed["folderID"] ?: return
			val deviceId = removed["deviceID"]
			Log.d(TAG, "REMOVED: Pending folder $folderId for device $deviceId")
			if (deviceId == null) {
				notifiedFolders.keys
					.filter { it.endsWith("/$folderId") }
					.forEach { key ->
						notifiedFolders.remove(key)?.let {
							notificationHandler.cancelConsentNotification(it)
						}
					}
			} else {
				notifiedFolders.remove("$deviceId/$folderId")?.let {
					notificationHandler.cancelConsentNotification(it)
				}
			}
			return
		}
		if (added == null) return

		val deviceId = added["deviceID"] ?: return
		val folderId = added["folderID"] ?: return
		val folderLabel = added["folderLabel"]

		Log.d(TAG, "Device $deviceId wants to share folder $folderLabel ($folderId)")

		// Find the deviceName corresponding to the deviceId
		val deviceName =
			api?.getDevices(false)?.firstOrNull { it.deviceID == deviceId }?.displayName

		val folderDisplayName =
			if (folderLabel.isNullOrEmpty()) folderId else "$folderLabel ($folderId)"
		val title = context.getString(R.string.folder_rejected, deviceName, folderDisplayName)
		val notificationId = notificationHandler.getNotificationIdFromText(title)

		if (notifiedFolders.putIfAbsent("$deviceId/$folderId", notificationId) != null) return

		val commonExtras = Bundle().apply {
			putInt(EXTRA_NOTIFICATION_ID, notificationId)
			putString(EXTRA_DEVICE_ID, deviceId)
			putString(EXTRA_FOLDER_ID, folderId)
			putString(EXTRA_FOLDER_LABEL, folderLabel)
		}

		// Prepare "accept" action.
		val isNewFolder = api?.folders?.none { it?.id == folderId } ?: true
		val piAccept = PendingIntent.getActivity(
			context,
			notificationId,
			Intent(context, FolderActivity::class.java).apply {
				putExtras(commonExtras)
				putExtra(EXTRA_IS_CREATE, isNewFolder)
			},
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)

		// Prepare "ignore" action.
		val piIgnore = PendingIntent.getService(
			context,
			0,
			Intent(context, SyncthingService::class.java).apply {
				putExtras(commonExtras)
				action = SyncthingService.ACTION_IGNORE_FOLDER
			},
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)

		// Show notification.
		notificationHandler.showConsentNotification(notificationId, title, piAccept, piIgnore)
	}

	/**
	 * Displays a consent notification for a newly pending device connection request, allowing the
	 * user to either accept it in [DeviceActivity] or ignore it via [SyncthingService.ACTION_IGNORE_DEVICE].
	 *
	 * Returns early without showing a notification if `"deviceID"` is missing from [added].
	 *
	 * @param added Map of pending device fields from a `PendingDevicesChanged` event or
	 * [RestApi.getPendingDevices], expecting `"deviceID"` and optionally `"name"` and `"address"`.
	 */
	@RequiresPermission(POST_NOTIFICATIONS)
	private fun onPendingDevicesChanged(
		added: Map<String, String>? = null,
		removed: Map<String, String>? = null
	) {
		if (removed != null) {
			val deviceId = removed["deviceID"] ?: return
			Log.d(TAG, "REMOVED: Pending device $deviceId")
			notifiedDevices.remove(deviceId)?.let {
				notificationHandler.cancelConsentNotification(it)
			}
			return
		}
		if (added == null) return

		val deviceId = added["deviceID"] ?: return
		val deviceName = added["name"]
		val deviceAddress = added["address"]

		Log.d(TAG, "Unknown device $deviceName($deviceId) wants to connect")

		val shortName = if (deviceName.isNullOrEmpty()) deviceId.take(7) else deviceName
		val title = context.getString(R.string.device_rejected, shortName)
		val notificationId = notificationHandler.getNotificationIdFromText(title)

		if (notifiedDevices.putIfAbsent(deviceId, notificationId) != null) return

		val commonExtras = Bundle(3).apply {
			putInt(EXTRA_NOTIFICATION_ID, notificationId)
			putString(EXTRA_DEVICE_ID, deviceId)
			putString(EXTRA_DEVICE_NAME, deviceName)
		}

		// Prepare "accept" action.
		val piAccept = PendingIntent.getActivity(
			context,
			notificationId,
			Intent(context, DeviceActivity::class.java).apply {
				putExtras(commonExtras)
				putExtra(DeviceActivity.EXTRA_IS_CREATE, true)
			},
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)

		// Prepare "ignore" action.
		val piIgnore = PendingIntent.getService(
			context,
			0,
			Intent(context, SyncthingService::class.java).apply {
				putExtras(commonExtras)
				putExtra(SyncthingService.EXTRA_DEVICE_ADDRESS, deviceAddress)
				action = SyncthingService.ACTION_IGNORE_DEVICE
			},
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)

		// Show notification.
		notificationHandler.showConsentNotification(notificationId, title, piAccept, piIgnore)
	}

	companion object {
		private const val TAG = "EventProcessor"
		private const val PREF_LAST_SYNC_ID = "last_sync_id"

		/**
		 * Minimum interval in seconds at which the events are polled from syncthing and processed.
		 * This interval will not wake up the device to save battery power.
		 */
		private val EVENT_UPDATE_INTERVAL = 15.seconds.inWholeMilliseconds
	}
}
