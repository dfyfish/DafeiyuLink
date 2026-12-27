package com.dafeiyu.link

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuBridge {
    const val REQ = 1001
    private var cb: ((Boolean) -> Unit)? = null

    private val permListener = Shizuku.OnRequestPermissionResultListener { code, res ->
        if (code == REQ) {
            cb?.invoke(res == PackageManager.PERMISSION_GRANTED)
            cb = null
        }
    }

    fun init() {
        Shizuku.addRequestPermissionResultListener(permListener)
    }

    fun isBinderAlive(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Exception) {
            false
        }
    }

    fun hasPerm(): Boolean {
        if (!isBinderAlive()) return false
        return try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    fun request(cb2: (Boolean) -> Unit) {
        if (!isBinderAlive()) {
            cb2(false)
            return
        }
        if (Shizuku.isPreV11() || hasPerm()) {
            cb2(true)
            return
        }
        cb = cb2
        try {
            Shizuku.requestPermission(REQ)
        } catch (e: Exception) {
            cb?.invoke(false)
            cb = null
        }
    }

    fun exec(cmd: String): String? = null

    fun launchTarget(pkg: String): Boolean = false
}
