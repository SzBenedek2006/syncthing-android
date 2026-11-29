package dev.benedek.syncthingandroid.http.dto

data class PendingFolder(
	val offeredBy: Map<String, OfferedFolder>? = null
) {
	data class OfferedFolder(
		val time: String? = null,
		val label: String? = null,
		val receiveEncrypted: Boolean? = null,
		val remoteEncrypted: Boolean? = null
	)
}
