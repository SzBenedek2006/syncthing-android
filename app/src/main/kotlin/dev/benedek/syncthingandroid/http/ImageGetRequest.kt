package dev.benedek.syncthingandroid.http

import android.content.Context
import android.graphics.Bitmap
import java.net.URL

class ImageGetRequest(
	context: Context,
	url: URL,
	path: String?,
	apiKey: String,
	params: MutableMap<String?, String?>?,
	onSuccessListener: ((result: Bitmap?) -> Unit)?,
	onErrorListener: ((error: Throwable?) -> Unit)?
) : ApiRequest(context, url, path, apiKey) {
	init {
		val uri = buildUri(params ?: mutableMapOf())
		makeImageRequest(uri!!, onSuccessListener, onErrorListener)
	}

	companion object {
		const val QR_CODE_GENERATOR: String = "/qr/"
	}
}
