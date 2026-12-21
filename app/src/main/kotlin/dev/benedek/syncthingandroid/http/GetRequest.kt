package dev.benedek.syncthingandroid.http

import android.content.Context
import io.ktor.http.HttpMethod.Companion.Get
import java.net.URL

/**
 * Performs a GET request to the Syncthing API
 */
@Suppress("unused")
class GetRequest(
	context: Context,
	url: URL,
	path: String?,
	apiKey: String,
	params: MutableMap<String?, String?>?,
	onSuccessListener: ((result: String?) -> Unit)?
) : ApiRequest(context, url, path, apiKey) {
	init {
		val uri = buildUri(params ?: mutableMapOf())
		connect(Get, uri!!, null, onSuccessListener, null)
	}

	companion object {
		const val URI_CONFIG: String = "/rest/config"
		const val URI_DEBUG: String = "/rest/debug"
		const val URI_VERSION: String = "/rest/system/version"
		const val URI_SYSTEM: String = "/rest/system/status"
		const val URI_CONNECTIONS: String = "/rest/system/connections"
		const val URI_STATUS: String = "/rest/db/status"
		const val URI_DEVICEID: String = "/rest/svc/deviceid"
		const val URI_REPORT: String = "/rest/svc/report"
		const val URI_EVENTS: String = "/rest/events"
		const val URI_PENDING_DEVICES = "/rest/cluster/pending/devices"
		const val URI_PENDING_FOLDERS = "/rest/cluster/pending/folders"
	}
}
