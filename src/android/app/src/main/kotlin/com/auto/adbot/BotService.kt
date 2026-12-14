package com.auto.adbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class BotService : AccessibilityService() {
    private val h = Handler(Looper.getMainLooper())
    private var last = 0L
    private var idle = 0
    private val timer = Regex("""\d\d:\d\d""")

    private val loop = object : Runnable {
        override fun run() {
            try { tick() } catch (_: Exception) {}
            h.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() { h.post(loop) }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { h.removeCallbacks(loop); super.onDestroy() }

    private fun tick() {
        val p = getSharedPreferences("cfg2", 0)
        if (!p.getBoolean("on", false)) return
        if (System.currentTimeMillis() - last < 2000) return
        val root = rootInActiveWindow ?: return
        if (root.packageName == packageName) return

        // شاشة الإعلان: انتظر العداد ثم اضغط X (بدون لمس زر "استمر")
        if (find(root) { it.contains("monetag") } != null) {
            if (find(root) { timer.matches(it) } != null) { idle = 0; return }
            if (++idle < 2) return
            idle = 0
            val m = resources.displayMetrics
            tap(m.widthPixels * 0.92f, m.heightPixels * 0.185f)
            last = System.currentTimeMillis()
            return
        }

        // داخل اللعبة: Claim أولًا ثم Open
        for (k in listOf("claim", "open")) {
            val ks = p.getString(k, k)!!.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            val n = find(root) { it in ks } ?: continue
            click(n)
            last = System.currentTimeMillis()
            return
        }
    }

    private fun find(n: AccessibilityNodeInfo?, f: (String) -> Boolean): AccessibilityNodeInfo? {
        if (n == null) return null
        if (n.isVisibleToUser) {
            val t = listOfNotNull(n.text?.toString(), n.contentDescription?.toString()).map { it.lowercase().trim() }
            if (t.any(f)) return n
        }
        for (i in 0 until n.childCount) find(n.getChild(i), f)?.let { return it }
        return null
    }

    private fun click(n: AccessibilityNodeInfo) {
        if (n.isClickable && n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
        val r = Rect()
        n.getBoundsInScreen(r)
        tap(r.exactCenterX(), r.exactCenterY())
    }

    private fun tap(x: Float, y: Float) {
        if (Build.VERSION.SDK_INT >= 24) {
            val path = Path().apply { moveTo(x, y) }
            dispatchGesture(
                GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 50)).build(),
                null, null
            )
        }
    }
}
