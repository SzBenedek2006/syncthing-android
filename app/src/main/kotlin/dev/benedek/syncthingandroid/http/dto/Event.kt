@file:Suppress("UnusedImport")

package dev.benedek.syncthingandroid.http.dto

import dev.benedek.syncthingandroid.http.GetRequest.Companion.URI_EVENTS

/**
 * This contains the data returned by GET [URI_EVENTS] (`/rest/events`)
 * This is up to date as of Syncthing version 2.1
 *
 * [Online docs](https://docs.syncthing.net/dev/events.html)
 */
@Suppress("unused")
class Event {
	var id: Int = 0
	var globalID: Int = 0
	var type: String? = null
	var time: String? = null
	var data: Any? = null
}
