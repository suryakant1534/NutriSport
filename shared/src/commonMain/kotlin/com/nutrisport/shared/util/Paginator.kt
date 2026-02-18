package com.nutrisport.shared.util

class Paginator<Key, Item>(
    private val initialKey: Key,
    private val onLoadUpdated: (Boolean) -> Unit,
    private val onRequest: suspend (nextKey: Key) -> kotlin.Result<Item>,
    private val getNextKey: suspend (currentKey: Key, item: Item) -> Key,
    private val onError: suspend (Throwable?) -> Unit,
    private val onSuccess: suspend (item: Item, newKey: Key) -> Unit,
    private val endReached: (currentKey: Key, result: Item) -> Boolean,
    private val onReset: () -> Unit
) {
    private var currentKey = initialKey
    private var isMakingRequest = false
    private var isEndReached = false

    suspend fun loadNextItems() {
        if (isMakingRequest || isEndReached) return

        loadUpdated(true)
        val result = onRequest(currentKey)
        loadUpdated(false)

        val item = result.getOrElse { throwable ->
            return onError(throwable)
        }

        currentKey = getNextKey(currentKey, item)
        onSuccess(item, currentKey)
        isEndReached = endReached(currentKey, item)
    }

    private fun loadUpdated(value: Boolean) {
        isMakingRequest = value
        onLoadUpdated(value)
    }

    fun reset() {
        currentKey = initialKey
        isEndReached = false
        onReset()
    }
}