package com.kaaerue.sakura

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class AlarmRingActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 36, 36, 36)
            setBackgroundColor(0xFFFFF2F8.toInt())
        }
        val title = TextView(this).apply {
            text = "🌸 おはよう！"
            textSize = 30f
            setTextColor(0xFF6C80A8.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = intent.getStringExtra("label") ?: "Wake up with Yuki!"
            textSize = 20f
            setTextColor(0xFF8A91B4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 40)
        }
        val stop = Button(this).apply {
            text = "I'm awake ♡  Dismiss"
            textSize = 17f
            setOnClickListener {
                stopService(Intent(this@AlarmRingActivity, AlarmService::class.java))
                finish()
            }
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(stop)
        setContentView(layout)
    }
}
