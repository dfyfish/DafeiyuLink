package com.dafeiyu.link

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoClickService : AccessibilityService() {
    private val keys = listOf("直接安装", "下一步", "安装", "授权", "允许", "确定", "工作中", "开始", "立即安装", "完成")

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        click(root)
    }

    private fun click(node: AccessibilityNodeInfo) {
        val text = node.text?.toString() ?: ""
        val desc = node.contentDescription?.toString() ?: ""
        if (node.isClickable && keys.any { text.contains(it) || desc.contains(it) }) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { click(it) }
        }
    }

    override fun onInterrupt() {}
}
