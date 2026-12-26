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

    fun init() { Shizuku.addRequestPermissionResultListener(permListener) }
    fun isBinderAlive(): Boolean = Shizuku.pingBinder()
    fun hasPerm(): Boolean =
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

    fun request(cb2: (Boolean) -> Unit) {
        if (!Shizuku.pingBinder()) { cb2(false); return }
        if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            cb2(true); return
        }
        cb = cb2
        Shizuku.requestPermission(REQ)
    }

    fun exec(cmd: String): String? = null

    fun launchTarget(pkg: String): Boolean = false
}
