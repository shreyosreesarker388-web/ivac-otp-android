package com.example.ivacotp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var etPhone: EditText
    private lateinit var btnSavePhone: Button
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etPhone = findViewById(R.id.etPhone)
        btnSavePhone = findViewById(R.id.btnSavePhone)
        tvStatus = findViewById(R.id.tvStatus)

        requestSmsPermissionsIfNeeded()

        val prefs = getSharedPreferences("ivac_prefs", Context.MODE_PRIVATE)
        val savedPhone = prefs.getString("target_phone", "") ?: ""
        if (savedPhone.isNotEmpty()) {
            etPhone.setText(savedPhone)
            tvStatus.text = "Active for: $savedPhone"
        }

        btnSavePhone.setOnClickListener {
            val cleanPhone = normalizePhone(etPhone.text.toString())
            if (cleanPhone.length != 11) {
                tvStatus.text = "Please enter a valid 11-digit number (01XXXXXXXXX)"
                return@setOnClickListener
            }

            prefs.edit().putString("target_phone", cleanPhone).apply()
            etPhone.setText(cleanPhone)
            tvStatus.text = "Saved & Active for: $cleanPhone"
        }
    }

    private fun requestSmsPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val permissions = arrayOf(
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_SMS
            )
            val needed = permissions.filter {
                ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
            }
            if (needed.isNotEmpty()) {
                ActivityCompat.requestPermissions(this, needed.toTypedArray(), 101)
            }
        }
    }

    companion object {
        fun normalizePhone(raw: String): String {
            val digits = raw.replace(Regex("\\D"), "")
            return if (digits.length >= 11) digits.takeLast(11) else digits
        }
    }
}
