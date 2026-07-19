package com.ervanurtemel.securenotvault

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle

class SecureApp : Application(), Application.ActivityLifecycleCallbacks {

    private var activityReferences = 0
    private var isActivityChangingConfigurations = false

    private val sessionTimeout = 10000L
    private var backgroundStartTime = 0L

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityStarted(activity: Activity) {
        activityReferences++

        if (activityReferences == 1 && !isActivityChangingConfigurations) {

            val currentTime = System.currentTimeMillis()

            if (
                activity !is Login &&
                activity !is RegisterPage &&
                activity !is WelcomePage &&
                backgroundStartTime != 0L &&
                (currentTime - backgroundStartTime) > sessionTimeout
            ) {

                ToastLogger.show(
                    activity,
                    "Your session has expired, please log in again."
                )

                val intent = Intent(activity, Login::class.java)
                intent.putExtra("SESSION_TIMEOUT", true)
                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                activity.startActivity(intent)
            }

            backgroundStartTime = 0L
        }
    }

    override fun onActivityStopped(activity: Activity) {
        isActivityChangingConfigurations =
            activity.isChangingConfigurations

        activityReferences--

        if (activityReferences == 0 && !isActivityChangingConfigurations) {
            backgroundStartTime = System.currentTimeMillis()
        }
    }

    override fun onActivityCreated(
        activity: Activity,
        savedInstanceState: Bundle?
    ) {}

    override fun onActivityResumed(activity: Activity) {}

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivitySaveInstanceState(
        activity: Activity,
        outState: Bundle
    ) {}

    override fun onActivityDestroyed(activity: Activity) {}
}

object ToastLogger {

    fun show(
        activity: Activity,
        message: String
    ) {
        android.widget.Toast.makeText(
            activity,
            message,
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}