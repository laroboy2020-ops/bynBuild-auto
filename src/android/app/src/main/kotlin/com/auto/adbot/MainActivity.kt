package com.auto.adbot

import android.content.Intent
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "bot").setMethodCallHandler { c, r ->
            val p = getSharedPreferences("cfg2", 0)
            when (c.method) {
                "set" -> { p.edit().putString(c.argument<String>("k"), c.argument<String>("v")).apply(); r.success(null) }
                "get" -> r.success(p.getString(c.argument<String>("k"), c.argument<String>("d")))
                "on" -> { p.edit().putBoolean("on", c.arguments as Boolean).apply(); r.success(null) }
                "isOn" -> r.success(p.getBoolean("on", false))
                "settings" -> { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); r.success(null) }
                else -> r.notImplemented()
            }
        }
    }
}
