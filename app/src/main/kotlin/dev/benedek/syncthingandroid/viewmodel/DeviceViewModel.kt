package dev.benedek.syncthingandroid.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.model.Device
import dev.benedek.syncthingandroid.model.Folder
import dev.benedek.syncthingandroid.service.RestApi
import dev.benedek.syncthingandroid.service.SyncthingService
import java.lang.ref.WeakReference

class DeviceViewModel : ViewModel() {
	private var serviceReference: WeakReference<SyncthingService>? = null
	private val api: RestApi? get() = serviceReference?.get()?.api

	var device by mutableStateOf(Device(), policy = neverEqualPolicy())
		private set

	var isCreateMode by mutableStateOf(false)

	// TODO: Add list of folders to the UI with shared / unshared state
	data class FolderUiState(val folder: Folder, val isSelected: Boolean)

	var folderList = mutableStateListOf<FolderUiState>()
		private set

	var deviceNeedsToUpdate by mutableStateOf(false)
	var isValidDevice by mutableStateOf(false)
	var isInitialized by mutableStateOf(false)

	var addresses by mutableStateOf("")
	var displayName by mutableStateOf("")

	var currentAddress: String? by mutableStateOf(null)
	var deviceVersion: String? by mutableStateOf(null)


	// DIALOGS
	var showDiscardDialog by mutableStateOf(false)
	var showCompressionDialog by mutableStateOf(false)
	var showDeleteDialog by mutableStateOf(false)
	var showAlreadyAddedDialog: Boolean by mutableStateOf(false)

	fun setService(service: SyncthingService) {
		serviceReference = WeakReference(service)
	}

	fun setInitialState(
		context: Context,
		onFinish: () -> Unit,
		isCreate: Boolean,
		deviceId: String?,
		name: String?,
		addresses: MutableList<String?>,
		compression: String?,
		introducer: Boolean,
		paused: Boolean
	) {
		// Prevent resetting state on configuration changes
		if (isInitialized) return
		isInitialized = true

		isCreateMode = isCreate

		if (api != null) {
			if (isCreate) {
				initNewDevice(
					name,
					deviceId,
					addresses,
					compression,
					introducer,
					paused
				)
			} else {
				if (deviceId == null) {
					Toast.makeText(context, "deviceId == null", Toast.LENGTH_LONG).show()
					onFinish()
					return
				}
				loadExistingDevice(deviceId, onFinish, context)
			}

			this.addresses = addresses.joinToString()
			this.displayName = device.displayName
		}

		loadFolderList()
		updateIsValidDevice()
	}

	fun loadExistingDevice(
		deviceId: String,
		onFinish: () -> Unit,
		context: Context
	) {
		isInitialized = true
		isCreateMode = false
		val currentApi = api ?: return
		val devices = currentApi.getDevices(false) ?: emptyList()

		val found = devices.find { it.deviceID == deviceId }
		if (found == null) {
			onDone(context, onFinish)
			return
		}
		device = found

		deviceNeedsToUpdate = false
		updateIsValidDevice()
		// TODO
	}

	private fun initNewDevice(
		name: String?,
		deviceID: String?,
		addresses: List<String?>?,
		compression: String?,
		introducer: Boolean,
		paused: Boolean
	) {
		isInitialized = true
		isCreateMode = true
		device = Device(
			deviceID = deviceID,
			name = name ?: "",
			addresses = addresses,
			compression = compression,
			introducer = introducer,
			paused = paused
		)
		deviceNeedsToUpdate = true
	}

	fun loadFolderList() {
		// FIXME
	}

	fun onDelete(onFinish: () -> Unit) {
		api?.removeDevice(device.deviceID)
		deviceNeedsToUpdate = false
		onFinish()
	}

	fun onCancel(onFinish: () -> Unit) {
		if (deviceNeedsToUpdate) {
			showDiscardDialog = true
		} else {
			onFinish()
		}
	}

	fun onDone(context: Context, onFinish: () -> Unit = {}) {
		if (deviceNeedsToUpdate) {
			onSave(context, onFinish)
		} else {
			onCancel(onFinish)
		}
	}

	fun onSave(context: Context, onFinish: () -> Unit) {
		Log.i(this.toString(), "onSave()")
		if (!deviceNeedsToUpdate) {
			onFinish()
			return
		}

		val currentApi = api

		// This shouldn't happen
		if (device.deviceID.isNullOrEmpty()) {
			Toast.makeText(context, R.string.device_id_required, Toast.LENGTH_LONG)
				.show()
			return
		}

		if (currentApi != null) {
			if (isCreateMode) {
				currentApi.addDevice(device) { error: String? ->
					if (!error.isNullOrEmpty()) {
						Toast.makeText(context, error, Toast.LENGTH_LONG).show()
					}
				}
			} else {
				currentApi.editDevice(device)
			}

			folderList.forEach { folderUiState ->
				val isAlreadyShared = folderUiState.folder.getDevice(device.deviceID) != null
				var needsUpdate = false

				if (folderUiState.isSelected && !isAlreadyShared) { // Add if added
					folderUiState.folder.addDevice(device.deviceID!!)
					needsUpdate = true
				} else if (!folderUiState.isSelected && isAlreadyShared) { // Remove if removed
					folderUiState.folder.removeDevice(device.deviceID)
					needsUpdate = true
				}

				if (needsUpdate) {
					// FIXME: Folders in uistate are empty
					currentApi.updateFolder(folderUiState.folder)
				}
			}

			deviceNeedsToUpdate = false
			onFinish()
		} else {
			Toast.makeText(
				context,
				R.string.syncthing_disabled,
				Toast.LENGTH_SHORT
			).show()
		}
	}

	fun onNameChange(name: String) {
		device = device.copy(name = name)
		deviceNeedsToUpdate = true
		updateIsValidDevice()
	}

	fun onIdChange(id: String?) {
		device = device.copy(deviceID = id)
		deviceNeedsToUpdate = true
		updateIsValidDevice()
	}

	fun onAddressChange(address: String) {
		addresses = address
		val addressList = address.split(",")
			.map { it.trim() }
			.filter { it.isNotEmpty() }
		device = device.copy(addresses = addressList)
		deviceNeedsToUpdate = true
		updateIsValidDevice()
	}

	fun onCompressionChange(compression: String) {
		device = device.copy(compression = compression)
		deviceNeedsToUpdate = true
	}

	fun onIntroducerChange(checked: Boolean) {
		device = device.copy(introducer = checked)
		deviceNeedsToUpdate = true
	}

	fun onPauseChange(checked: Boolean) {
		device = device.copy(paused = checked)
		deviceNeedsToUpdate = true
	}

	fun updateIsValidDevice() {
		// TODO: check other things
		isValidDevice = !device.deviceID.isNullOrEmpty()
	}

	fun updateDeviceId(id: String) {
		showAlreadyAddedDialog = checkIfDeviceAlreadyExists(id)
		device = device.copy(deviceID = id)
		updateIsValidDevice()
		deviceNeedsToUpdate = true
	}

	private fun checkIfDeviceAlreadyExists(id: String): Boolean {
		val currentApi = api ?: return false
		val devices = currentApi.getDevices(false) ?: emptyList()
		return devices.map { it.deviceID }.find { it == id } != null
	}


}
