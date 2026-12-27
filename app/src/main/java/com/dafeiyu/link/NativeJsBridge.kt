package com.dafeiyu.link

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import android.webkit.JavascriptInterface

class NativeJsBridge(private val activity: Activity) {

    @JavascriptInterface
    fun openAccessibility() {
        activity.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    @JavascriptInterface
    fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            activity.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains("com.dafeiyu.link", true) &&
               enabled.contains("AutoClickService", true)
    }

    @JavascriptInterface
    fun launchApp(pkg: String): Boolean {
        return try {
            val intent = activity.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    @JavascriptInterface
    fun isAppForeground(pkg: String): Boolean {
        return try {
            val am = activity.getSystemService(Activity.ACTIVITY_SERVICE) as android.app.ActivityManager
            val tasks = am.appTasks
            if (tasks != null && tasks.isNotEmpty()) {
                val info = tasks[0].taskInfo
                if (info != null && info.topActivity != null) {
                    return info.topActivity?.packageName == pkg
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }
}
