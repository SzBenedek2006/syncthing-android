package dev.benedek.syncthingandroid.http.dto

/**
 * This contains the data returned by GET /rest/system/version
 * This is up to date as of Syncthing version 2.1
 */
@Suppress("unused")
class SystemVersion {
	var arch: String? = null
	var longVersion: String? = null
	var os: String? = null
	var version: String? = null
}