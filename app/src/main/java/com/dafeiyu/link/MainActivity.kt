package com.dafeiyu.link

import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.domStorageEnabled = true

        ShizukuBridge.init()
        webView.addJavascriptInterface(ShizukuJsBridge(webView), "Shizuku")
        webView.addJavascriptInterface(NativeJsBridge(this), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")
    }
}
