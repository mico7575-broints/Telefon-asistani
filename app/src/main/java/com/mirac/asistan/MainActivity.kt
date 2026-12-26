package com.mirac.asistan

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var executor: ActionExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        executor = ActionExecutor(this)

        val status = TextView(this).apply {
            text = "Miço Zeka Hazır"
            textSize = 18f
            setPadding(40, 80, 40, 40)
        }

        val btnFlash = Button(this).apply {
            text = "Test: El Feneri Ac"
            setOnClickListener {
                status.text = executor.executeJson("""{"action":"flashlight","on":true}""")
            }
        }

        val btnSettings = Button(this).apply {
            text = "Test: Wi-Fi Ayarlarini Ac"
            setOnClickListener {
                status.text = executor.executeJson("""{"action":"open_settings","target":"wifi"}""")
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(status)
            addView(btnFlash)
            addView(btnSettings)
        }

        setContentView(layout)
    }
}
