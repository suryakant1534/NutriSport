package com.nutrisport.shared.intent

interface Intent {
    fun openWebUrl(
        url: String,
        onNoBrowserFound: (() -> Unit)? = null
    )
}