package dev.benedek.syncthingandroid.service

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import dev.benedek.syncthingandroid.BuildConfig
import dev.benedek.syncthingandroid.activities.FolderActivity
import dev.benedek.syncthingandroid.activities.ShareActivity
import dev.benedek.syncthingandroid.http.GetRequest
import dev.benedek.syncthingandroid.http.PostConfigRequest
import dev.benedek.syncthingandroid.http.PostRequest
import dev.benedek.syncthingandroid.http.dto.Config
import dev.benedek.syncthingandroid.http.dto.Config.Gui
import dev.benedek.syncthingandroid.http.dto.DbCompletion
import dev.benedek.syncthingandroid.http.dto.DbStatus
import dev.benedek.syncthingandroid.http.dto.PendingDevice
import dev.benedek.syncthingandroid.http.dto.PendingFolder
import dev.benedek.syncthingandroid.http.dto.SystemConnections
import dev.benedek.syncthingandroid.http.dto.SystemStatus
import dev.benedek.syncthingandroid.model.Completion
import dev.benedek.syncthingandroid.model.Device
import dev.benedek.syncthingandroid.http.dto.Event
import dev.benedek.syncthingandroid.model.Folder
import dev.benedek.syncthingandroid.model.IgnoredFolder
import dev.benedek.syncthingandroid.model.Options
import dev.benedek.syncthingandroid.model.RemoteIgnoredDevice
import dev.benedek.syncthingandroid.util.atMostSdk
import java.lang.reflect.Type
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Provides functions to interact with the syncthing REST API.
 */
class RestApi(
	private val context: Context,
	val url: URL,
	private val apiKey: String,
	private val onApiAvailableListener: () -> Unit,
	private val onConfigChangedListener: () -> Unit
) {
	var version: String? = null
		private set
	private var config: Config? = null
	private var localDeviceId: String? = null
	private var urVersionMax: Int = 0
	private var previousSystemConnections: SystemConnections? = null

	/**
	 * Stores the timestamp of the last successful request to [GetRequest.URI_CONNECTIONS].
	 */
	private var previousConnectionTime: Long = 0

	/**
	 * Object that must be locked upon accessing the following variables:
	 * asyncQueryConfigComplete, asyncQueryVersionComplete, asyncQuerySystemInfoComplete
	 */
	private val asyncQueryCompleteLock = Any()

	/**
	 * Object that must be locked upon accessing config
	 */
	private val configLock = Any()

	/**
	 * Stores the latest result of device and folder completion events.
	 */
	private val completion = Completion()
	val notificationHandler: NotificationHandler by lazy { NotificationHandler(context) }

	/**
	 * Gets local device ID, syncthing version and config, then calls all OnApiAvailableListeners.
	 */
	fun readConfigFromRestApi() {
		var asyncQueryConfigComplete = false
		var asyncQueryVersionComplete = false
		var asyncQuerySystemInfoComplete = false

		/**
		 * In the last-finishing [readConfigFromRestApi] callback call [onApiAvailableListener]
		 */
		fun checkReadConfigFromRestApiCompleted() {
			if (asyncQueryVersionComplete && asyncQueryConfigComplete && asyncQuerySystemInfoComplete) {
				Log.v(TAG, "Reading config from REST completed.")
				onApiAvailableListener()
			}
		}

		Log.v(TAG, "Reading config from REST ...")
		synchronized(asyncQueryCompleteLock) {
			asyncQueryVersionComplete = false
			asyncQueryConfigComplete = false
			asyncQuerySystemInfoComplete = false
		}
		GetRequest(context, this.url, GetRequest.URI_VERSION, apiKey, null) { result ->
			val json = JsonParser.parseString(result).getAsJsonObject()
			this.version = json.get("version").asString
			Log.i(TAG, "Syncthing version is " + this.version)

			//updateDebugFacilitiesCache();
			synchronized(asyncQueryCompleteLock) {
				asyncQueryVersionComplete = true
				checkReadConfigFromRestApiCompleted()
			}
		}

		GetRequest(context, this.url, GetRequest.URI_CONFIG, apiKey, null) { result ->
			onReloadConfigComplete(result)
			synchronized(asyncQueryCompleteLock) {
				asyncQueryConfigComplete = true
				checkReadConfigFromRestApiCompleted()
			}
		}

		getSystemInfo { systemStatus: SystemStatus? ->
			localDeviceId = systemStatus?.myID
			urVersionMax = systemStatus?.urVersionMax ?: Constants.UR_VERSION_MAX
			if (systemStatus == null) Log.i(TAG, "systemStatus is null")

			synchronized(asyncQueryCompleteLock) {
				asyncQuerySystemInfoComplete = true
				checkReadConfigFromRestApiCompleted()
			}
		}
	}


	fun reloadConfig() {
		GetRequest(
			context,
			this.url,
			GetRequest.URI_CONFIG,
			apiKey,
			null
		) { result: String? -> this.onReloadConfigComplete(result) }
	}

	private fun onReloadConfigComplete(result: String?) {
		val configParseSuccess: Boolean
		synchronized(configLock) {
			config = Gson().fromJson(result, Config::class.java)
			configParseSuccess = config != null
		}
		if (!configParseSuccess) {
			throw RuntimeException("config is null: $result")
		}
		Log.v(TAG, "onReloadConfigComplete: Successfully parsed configuration.")
		if (BuildConfig.DEBUG) {
			Log.v(
				TAG,
				"config.remoteIgnoredDevices = " + Gson().toJson(config?.remoteIgnoredDevices)
			)
		}

		// Update cached device and folder information stored in the completion model.
		completion.updateFromConfig(getDevices(true), this.folders)
	}


	/**
	 * Permanently ignore a device when it tries to connect.
	 * Ignored devices will not trigger the "DeviceRejected" event
	 * in [EventProcessor.onEvent].
	 */
	fun ignoreDevice(deviceId: String?, deviceName: String?, deviceAddress: String?) {
		deviceId ?: return
		synchronized(configLock) {
			// Check if the device has already been ignored.

			val devices = config?.remoteIgnoredDevices ?: return

			if (devices.any { it?.deviceID == deviceId }) {
				// Device already ignored.
				Log.d(TAG, "Device already ignored [$deviceId]")
				return
			}


			val remoteIgnoredDevice = RemoteIgnoredDevice()
			remoteIgnoredDevice.deviceID = deviceId
			remoteIgnoredDevice.address = deviceAddress.toString()
			remoteIgnoredDevice.name = deviceName.toString()
			remoteIgnoredDevice.time = dateFormat.format(Date())
			config?.remoteIgnoredDevices?.add(remoteIgnoredDevice)
			sendConfig()
			Log.d(TAG, "Ignored device [$deviceId]")
		}
	}

	/**
	 * Permanently ignore a folder share request.
	 * Ignored folders will not trigger the "FolderRejected" event
	 * in [EventProcessor.onEvent].
	 */
	fun ignoreFolder(deviceId: String?, folderId: String, folderLabel: String?) {
		deviceId ?: return
		synchronized(configLock) {
			val device = config?.devices?.find { it?.deviceID == deviceId } ?: return

			//Check if the folder has already been ignored.
			if (device.ignoredFolders?.any { it?.id == folderId } == true) {
				// Folder already ignored.
				Log.d(TAG, "Folder [$folderId] already ignored on device [$deviceId]")
				return
			}

			/**
			  Ignore folder by moving its corresponding "pendingFolder" entry to
			  a newly created "ignoredFolder" entry.
			 */
			device.ignoredFolders?.add(IgnoredFolder().apply {
				this.id = folderId
				this.label = folderLabel.toString()
				this.time = dateFormat.format(Date())
			})

			if (BuildConfig.DEBUG) {
				Log.v(TAG, "device.ignoredFolders = ${Gson().toJson(device.ignoredFolders)}")
			}
			sendConfig()
			Log.d(TAG, "Ignored folder [$folderId] announced by device [$deviceId]")


		}
	}

	/**
	 * Undo ignoring devices and folders.
	 */
	fun undoIgnoredDevicesAndFolders() {
		Log.d(TAG, "Undo ignoring devices and folders ...")
		synchronized(configLock) {
			config?.let { config ->
				config.remoteIgnoredDevices?.clear()
				config.devices?.forEach { device -> device?.ignoredFolders?.clear() }
			}
		}
	}

	/**
	 * Override folder changes. This is the same as hitting
	 * the "override changes" button from the web UI.
	 */
	fun overrideChanges(folderId: String?) {
		Log.d(TAG, "overrideChanges '$folderId'")
		folderId ?: return
		PostRequest(
			context,
			this.url,
			PostRequest.URI_DB_OVERRIDE,
			apiKey,
			mutableMapOf("folder" to folderId), null
		)
	}

	/**
	 * Sends current config to Syncthing.
	 * Will result in a "ConfigSaved" event.
	 * EventProcessor will trigger this.reloadConfig().
	 */
	private fun sendConfig() {
		val jsonConfig: String?
		synchronized(configLock) {
			jsonConfig = Gson().toJson(config)
		}
		PostConfigRequest(context, this.url, apiKey, jsonConfig, null)
		onConfigChangedListener()
	}

	/**
	 * Sends current config and restarts Syncthing.
	 */
	fun saveConfigAndRestart() {
		val jsonConfig: String? = synchronized(configLock) {
			Gson().toJson(config)
		}
		PostConfigRequest(
			context,
			this.url,
			apiKey,
			jsonConfig
		) { _: String? ->
			val intent = Intent(context, SyncthingService::class.java)
				.setAction(SyncthingService.ACTION_RESTART)
			context.startService(intent)
		}
		onConfigChangedListener()
	}

	fun shutdown() {
		notificationHandler.cancelRestartNotification()
	}

	val folders: MutableList<Folder?>?
		get() {
			synchronized(configLock) {
				val folders = config?.folders ?: return null

				// FIXME: Is sorting necessary here? So is returning a mutableList?
				return folders.map { it?.deepCopy() }.toMutableList()
					.apply { sortWith(FOLDERS_COMPARATOR) }

			}
		}

	/**
	 * This is only used for new folder creation, see [FolderActivity].
	 */
	fun createFolder(folder: Folder?) {
		synchronized(configLock) {
			// Add the new folder to the model.
			config?.folders?.add(folder)
			// Send model changes to syncthing, does not require a restart.
			sendConfig()
		}
	}

	fun updateFolder(newFolder: Folder) {
		synchronized(configLock) {
			removeFolderInternal(newFolder.id)
			config?.folders?.add(newFolder)
			sendConfig()
		}
	}

	fun removeFolder(id: String?) {
		synchronized(configLock) {
			removeFolderInternal(id)
			// completion will be updated after the ConfigSaved event.
			sendConfig()
		}
		PreferenceManager.getDefaultSharedPreferences(context).edit {
			remove(ShareActivity.PREF_FOLDER_SAVED_SUBDIRECTORY + id)
		}
	}

	private fun removeFolderInternal(id: String?) {
		synchronized(configLock) {
			config?.folders?.removeAll { it?.id == id }
		}
	}

	/**
	 * Returns a list of all existing devices.
	 *
	 * @param includeLocal True if the local device should be included in the result.
	 */
	fun getDevices(includeLocal: Boolean): MutableList<Device>? {
		val devices: MutableList<Device> = synchronized(configLock) {
			val currentDevices: MutableList<Device?> = config?.devices ?: return null

			currentDevices.mapNotNull { it?.deepCopy() }.toMutableList()
		}

		if (!includeLocal) {
			devices.removeAll { it.deviceID == localDeviceId }
		}
		return devices
	}

	val localDevice: Device?
		get() {
			val devices = getDevices(true)

			Log.v(TAG, "getLocalDevice: Looking for local device ID $localDeviceId")

			val device = devices?.firstOrNull { it.deviceID == localDeviceId }
			Log.e("RestApi.getLocalDevice", "Failed to get the local device crucial to continuing execution.")
			return device

		}

	fun addDevice(device: Device, errorListener: (String?) -> Unit) {
		if (device.deviceID != null) {
			normalizeDeviceId(
				device.deviceID!!,
				{ _: String? ->
					synchronized(configLock) {
						config!!.devices?.add(device)
						sendConfig()
					}
				},
				errorListener
			)
		}
	}

	fun editDevice(newDevice: Device) {
		synchronized(configLock) {
			removeDeviceInternal(newDevice.deviceID)
			config?.devices?.add(newDevice)
			sendConfig()
		}
	}

	fun removeDevice(deviceId: String?) {
		synchronized(configLock) {
			removeDeviceInternal(deviceId)
			// completion will be updated after the ConfigSaved event.
			sendConfig()
		}
	}

	private fun removeDeviceInternal(deviceId: String?) {
		synchronized(configLock) {
			config?.devices?.removeAll { it?.deviceID == deviceId }
		}
	}

	val options: Options?
		get() {
			synchronized(configLock) {
				return config?.options?.deepCopy()
			}
		}

	val gui: Gui?
		get() {
			synchronized(configLock) {
				/*return deepCopy<Gui?>(config?.gui, Gui::class.java)*/
				return config?.gui?.copy()
			}
		}

	fun editSettings(newGui: Gui?, newOptions: Options?) {
		synchronized(configLock) {
			config?.gui = newGui
			config?.options = newOptions
		}
	}

	/**
	 * Returns a deep copy of object.
	 *
	 *
	 * This method uses Gson and only works with objects that can be converted with Gson.
	 */
	private fun <T> deepCopy(source: T?, type: Type): T? {
		val gson = Gson()
		return gson.fromJson<T?>(gson.toJson(source, type), type)
	}

	/**
	 * Requests and parses information about current system status and resource usage.
	 */
	fun getSystemInfo(listener: (SystemStatus?) -> Unit) {
		GetRequest(
			context,
			this.url, GetRequest.URI_SYSTEM, apiKey, null
		) { result: String? ->
			listener(
				Gson().fromJson(result, SystemStatus::class.java)
			)
		}
	}


	/**
	 * Returns connection info for the local device and all connected devices.
	 */
	fun getConnections(listener: (SystemConnections?) -> Unit) {
		GetRequest(context, this.url, GetRequest.URI_CONNECTIONS, apiKey, null) { result: String? ->
			val now = System.currentTimeMillis()
			val msElapsed = now - previousConnectionTime

			if (msElapsed < Constants.GUI_UPDATE_INTERVAL && previousSystemConnections != null) {
				listener(
					previousSystemConnections?.deepCopy()
				)
				return@GetRequest
			}

			previousConnectionTime = now
			val systemConnections = Gson().fromJson(result, SystemConnections::class.java)


			systemConnections.connections?.forEach { (key, value) ->
				value?.completion = completion.getDeviceCompletion(key)
				val prev = previousSystemConnections?.connections?.get(key)
					?: SystemConnections.DeviceStatus()
				value?.setTransferRate(prev, msElapsed)
			}

			val prevTotal = previousSystemConnections?.total ?: SystemConnections.TotalStatus()
			systemConnections.total?.setTransferRate(prevTotal, msElapsed)
			previousSystemConnections = systemConnections

			listener(
				systemConnections.deepCopy()
			)
		}
	}

	/**
	 * Returns status information about the folder with the given id.
	 */
	fun getFolderStatus(folderId: String, listener: (String?, DbStatus?) -> Unit) {
		GetRequest(
			context,
			this.url,
			GetRequest.URI_STATUS,
			apiKey,
			mutableMapOf("folder" to folderId)
		) { result: String? ->
			val dbStatus: DbStatus? = Gson().fromJson(result, DbStatus::class.java)
			listener(folderId, dbStatus)
		}
	}

	/**
	 * Listener for [.getEvents].
	 */
	interface OnReceiveEventListener {
		/**
		 * Called for each event.
		 */
		fun onEvent(event: Event?)

		/**
		 * Called after all available events have been processed.
		 * @param lastId The id of the last event processed. Should be used as a starting point for
		 * the next round of event processing.
		 */
		fun onDone(lastId: Long)
	}

	/**
	 * Retrieves the events that have accumulated since the given event id.
	 *
	 *
	 * The OnReceiveEventListeners onEvent method is called for each event.
	 */
	fun getEvents(sinceId: Long, limit: Long, listener: OnReceiveEventListener) {
		val params = mutableMapOf<String?, String?>(
			"since" to sinceId.toString(),
			"limit" to limit.toString(),
			"timeout" to "0"
		)
		GetRequest(
			context,
			this.url,
			GetRequest.URI_EVENTS,
			apiKey,
			params
		) { result: String? ->
			val jsonEvents = JsonParser.parseString(result).getAsJsonArray()
			var lastId: Long = 0

			for (json in jsonEvents) {
				val event = Gson().fromJson(json, Event::class.java)

				if (lastId < event.id) lastId = event.id.toLong()

				listener.onEvent(event)
			}
			listener.onDone(lastId)
		}
	}

	fun getPendingDevices(listener: (Map<String, PendingDevice>?) -> Unit) {
		GetRequest(
			context,
			url,
			"/rest/cluster/pending/devices",
			apiKey,
			null
		) { result ->
			listener(
				result?.let {
					Gson().fromJson(
						it,
						object : TypeToken<Map<String, PendingDevice>>() {}.type
					)
				}
			)
		}
	}

	fun getPendingFolders(listener: (Map<String, PendingFolder>?) -> Unit) {
		GetRequest(
			context,
			url,
			"/rest/cluster/pending/folders",
			apiKey,
			null
		) { result ->
			listener(
				result?.let {
					Gson().fromJson(
						it,
						object : TypeToken<Map<String, PendingFolder>>() {}.type
					)
				}
			)
		}
	}


	/**
	 * Normalizes a given device ID.
	 */
	private fun normalizeDeviceId(
		id: String, listener: (String?) -> Unit,
		errorListener: (String?) -> Unit
	) {
		GetRequest(
			context,
			this.url, GetRequest.URI_DEVICEID, apiKey,
			mutableMapOf("id" to id)
		) { result: String? ->
			val json = JsonParser.parseString(result).getAsJsonObject()
			val normalizedId = json.get("id")
			val error = json.get("error")
			if (normalizedId != null) listener(normalizedId.asString)
			if (error != null) errorListener(error.asString)
		}
	}


	/**
	 * Updates cached folder and device completion info according to event data.
	 */
	fun setCompletionInfo(deviceId: String?, folderId: String?, dbCompletion: DbCompletion?) {
		completion.setCompletionInfo(deviceId, folderId, dbCompletion)
	}

	/**
	 * Returns prettified usage report.
	 */
	fun getUsageReport(listener: (String?) -> Unit) {
		GetRequest(
			context,
			this.url,
			GetRequest.URI_REPORT,
			apiKey,
			null
		) { result: String? ->
			val json = JsonParser.parseString(result)
			val gson = GsonBuilder().setPrettyPrinting().create()
			listener(gson.toJson(json))
		}
	}

	// FIXME
	val isUsageReportingDecided: Boolean
		get() {
			val options = this.options
			if (options == null) {
				Log.e(
					TAG,
					"isUsageReportingDecided called while options == null"
				)
				return true
			}
			return options.isUsageReportingDecided(urVersionMax)
		}

	fun setUsageReporting(acceptUsageReporting: Boolean) {
		options?.let {
			it.urAccepted =
				if (acceptUsageReporting) urVersionMax else Options.USAGE_REPORTING_DENIED
			synchronized(configLock) {
				config?.options = it
			}
			return
		}
		Log.e(TAG, "setUsageReporting called while options == null")
	}

	companion object {
		private const val TAG = "RestApi"

		private val dateFormat: SimpleDateFormat = atMostSdk(
			23,
			{
				SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
			},
			{
				SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
			}
		)

		/**
		 * Compares folders by labels, uses the folder ID as fallback if the label is empty
		 */
		private val FOLDERS_COMPARATOR = Comparator<Folder?> { lhs, rhs ->
			val lhsLabel =
				if (!lhs?.label.isNullOrEmpty()) lhs.label!! else lhs?.id ?: ""
			val rhsLabel =
				if (!rhs?.label.isNullOrEmpty()) rhs.label!! else rhs?.id ?: ""

			lhsLabel.compareTo(rhsLabel)
		}
	}
}
