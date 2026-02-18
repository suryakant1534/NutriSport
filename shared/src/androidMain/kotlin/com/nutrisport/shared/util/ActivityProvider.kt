package com.nutrisport.shared.util

import android.app.Activity

interface ActivityProvider {
    fun getCurrentActivity(): Activity?
}