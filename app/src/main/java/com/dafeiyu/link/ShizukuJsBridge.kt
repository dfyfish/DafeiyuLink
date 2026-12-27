package com.dafeiyu.link

import android.webkit.JavascriptInterface
import android.webkit.WebView

class ShizukuJsBridge(private val webView: WebView) {

    @JavascriptInterface
    fun requestPermission() {
        ShizukuBridge.request { ok ->
            webView.post {
                webView.evaluateJavascript(
                    "window.onShizukuResult(${if (ok) "true" else "false"})",
                    null
                )
            }
        }
    }

    @JavascriptInterface
    fun pingBinder(): Boolean = ShizukuBridge.isBinderAlive()

    @JavascriptInterface
    fun hasPerm(): Boolean = ShizukuBridge.hasPerm()
}
