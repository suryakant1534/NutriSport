package com.nutrisport.shared.util

import android.content.res.Resources

actual fun getScreenWidth(): Float {
    return Resources.getSystem().displayMetrics.let { displayMetrics ->
        displayMetrics.widthPixels / displayMetrics.density
    }
}