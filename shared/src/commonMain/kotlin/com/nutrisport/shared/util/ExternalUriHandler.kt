package com.nutrisport.shared.util

object ExternalUriHandler {
    private var cached: String? = null
    var listener: ((uri: String) -> Unit)? = null
        set(listener) {
            field = listener
            if (listener != null) {
                cached?.let { uri ->
                    cached = null
                    listener(uri)
                }
            }
        }

    fun onNewUri(uri: String) {
        cached = uri
        listener?.let { listener ->
            cached = null
            listener(uri)
        }
    }
}