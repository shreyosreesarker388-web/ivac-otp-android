package com.example.ivacotp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class SmsOtpReceiver : BroadcastReceiver() {

    private val client = OkHttpClient()
    private val firebaseDbUrl = "https://ivac-otp-forward-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onReceive(context: Context, intent: Intent) {
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION != intent.action) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val fullBody = messages.joinToString("") { it.messageBody ?: "" }

        val otpMatch = Regex("""\b(\d{4,6})\b""").find(fullBody)?.value ?: return

        val prefs = context.getSharedPreferences("ivac_prefs", Context.MODE_PRIVATE)
        val phone = MainActivity.normalizePhone(prefs.getString("target_phone", "") ?: "")
        if (phone.length != 11) return

        val payload = JSONObject().apply {
            put("phone", phone)
            put("otp", otpMatch)
            put("timestamp", System.currentTimeMillis())
            put("used", false)
        }

        val url = "$firebaseDbUrl/ivac_otp/$phone.json"
        val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(url)
            .put(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
            }

            override fun onResponse(call: Call, response: Response) {
                response.close()
            }
        })
    }
}
