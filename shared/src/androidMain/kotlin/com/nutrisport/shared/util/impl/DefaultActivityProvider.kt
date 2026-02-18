package com.nutrisport.shared.util.impl

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.nutrisport.shared.util.ActivityProvider

class DefaultActivityProvider(
    application: Application
) : ActivityProvider {
    private var currentActivity: Activity? = null

    init {
        application.registerActivityLifecycleCallbacks(
            object : Application.ActivityLifecycleCallbacks {
                override fun onActivityPaused(activity: Activity) {
                    if (currentActivity == activity) currentActivity = null
                }

                override fun onActivityResumed(activity: Activity) {
                    currentActivity = activity
                }

                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
                override fun onActivityDestroyed(activity: Activity) {}
                override fun onActivityStarted(activity: Activity) {}
                override fun onActivityStopped(activity: Activity) {}
            }
        )
    }

    override fun getCurrentActivity() = currentActivity
}