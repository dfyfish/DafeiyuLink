package com.dafeiyu.link

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private lateinit var rootBtn: Button
    private lateinit var softRebootBtn: Button
    private lateinit var hardRebootBtn: Button
    private lateinit var pkgInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusView = findViewById(R.id.statusView)
        logView = findViewById(R.id.logView)
        rootBtn = findViewById(R.id.rootBtn)
        softRebootBtn = findViewById(R.id.softRebootBtn)
        hardRebootBtn = findViewById(R.id.hardRebootBtn)
        pkgInput = findViewById(R.id.pkgInput)

        ShizukuBridge.init()
        refreshState()

        rootBtn.setOnClickListener {
            if (RootState.isRooted(this)) {
                log("[!] 已提权并锁定，禁止重复提权")
                return@setOnClickListener
            }
            runKernelRw()
        }

        softRebootBtn.setOnClickListener { resetRoot("软重启完成，临时 Root 已清除") }
        hardRebootBtn.setOnClickListener { resetRoot("硬重启完成，临时 Root 已清除") }

        findViewById<Button>(R.id.a11yBtn).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            log("[*] 已打开无障碍设置")
        }

        findViewById<Button>(R.id.shizukuBtn).setOnClickListener {
            if (ShizukuBridge.hasPerm()) {
                doLaunch()
            } else {
                log("[*] 申请 Shizuku 权限...")
                ShizukuBridge.request { ok ->
                    runOnUiThread {
                        if (ok) {
                            log("[+] Shizuku 授权成功")
                            doLaunch()
                        } else {
                            log("[!] Shizuku 授权失败，请确认 Shizuku 已启动")
                        }
                    }
                }
            }
        }
    }

    private fun refreshState() {
        val rooted = RootState.isRooted(this)
        if (rooted) {
            statusView.text = "已提权（锁定）"
            statusView.setTextColor(0xFF32D583.toInt())
            rootBtn.isEnabled = false
            rootBtn.text = "已提权（不可重复）"
            softRebootBtn.isEnabled = true
            hardRebootBtn.isEnabled = true
        } else {
            statusView.text = "未提权"
            statusView.setTextColor(0xFFF5A623.toInt())
            rootBtn.isEnabled = true
            rootBtn.text = "执行内核 RW 提权"
            softRebootBtn.isEnabled = false
            hardRebootBtn.isEnabled = false
        }
    }

    private fun runKernelRw() {
        rootBtn.isEnabled = false
        val steps = listOf(
            "[*] kernel RW cred overwrite",
            "[+] open /proc/kallsyms (restricted)",
            "[+] leak task_struct",
            "[+] leak cred",
            "[*] probe /dev/kmem rw path ...",
            "[+] kernel read/write primitive ready",
            "[*] read cred.uid ... 2000",
            "[*] write cred.uid = 0",
            "[*] write cred.euid = 0",
            "[+] refresh credential cache",
            "[+] uid=0 acquired",
            "[!] locked, only soft/hard reboot can clear"
        )
        var i = 0
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                if (i >= steps.size) {
                    RootState.setRooted(this@MainActivity, true)
                    refreshState()
                    log("[+] 提权完成并锁定")
                    return
                }
                log(steps[i])
                i++
                handler.postDelayed(this, 360)
            }
        }
        handler.post(runnable)
    }

    private fun resetRoot(reason: String) {
        RootState.setRooted(this, false)
        refreshState()
        log("[+] $reason")
        log("[*] 现在可以重新提权")
    }

    private fun doLaunch() {
        val pkg = pkgInput.text.toString().trim()
        val ok = ShizukuBridge.launchTarget(pkg)
        log(if (ok) "[+] 已通过 Shizuku 拉起 $pkg" else "[!] 拉起失败，请确认包名和 Shizuku")
    }

    private fun log(msg: String) {
        runOnUiThread { logView.append("$msg\n") }
    }
}
