package com.mirac.asistan

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.provider.AlarmClock
import android.provider.Settings
import org.json.JSONObject

class ActionExecutor(private val context: Context) {

    fun executeJson(jsonText: String): String {
        return try {
            val obj = JSONObject(jsonText)
            val action = obj.optString("action")
            when (action) {
                "open_app" -> openApp(obj.optString("target"))
                "set_alarm" -> setAlarm(
                    obj.optInt("hour", 7),
                    obj.optInt("minute", 30),
                    obj.optString("label", "Miço Alarm")
                )
                "open_settings" -> openSettings(obj.optString("target"))
                "flashlight" -> toggleFlashlight(obj.optBoolean("on", true))
                else -> "Bilinmeyen komut: $action"
            }
        } catch (e: Exception) {
            "Komut calistirilamadi: ${e.message}"
        }
    }

    private fun openApp(appName: String): String {
        val pm = context.packageManager
        val packages = pm.getInstalledApplications(0)
        val match = packages.firstOrNull {
            pm.getApplicationLabel(it).toString().contains(appName, ignoreCase = true)
        }
        return if (match != null) {
            val intent = pm.getLaunchIntentForPackage(match.packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                "$appName aciliyor."
            } else "$appName baslatilamadi."
        } else "$appName telefonda bulunamadi."
    }

    private fun setAlarm(hour: Int, minute: Int, label: String): String {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Alarm kuruldu: %02d:%02d".format(hour, minute)
    }

    private fun openSettings(target: String): String {
        val action = when (target.lowercase()) {
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "ses", "sound" -> Settings.ACTION_SOUND_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return "Ayarlar acildi."
    }

    private fun toggleFlashlight(on: Boolean): String {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val camId = cm.cameraIdList.firstOrNull() ?: return "Flas bulunamadi."
        cm.setTorchMode(camId, on)
        return if (on) "El feneri acildi." else "El feneri kapatildi."
    }
}
