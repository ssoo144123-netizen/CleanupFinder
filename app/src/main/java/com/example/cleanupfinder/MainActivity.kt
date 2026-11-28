package com.example.cleanupfinder

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var output: TextView
    private val worker = Executors.newSingleThreadExecutor()
    private val permissionCode = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        output = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
        }

        val scan = Button(this).apply {
            text = "اسکن"
            setOnClickListener { startScan() }
        }

        val scroll = ScrollView(this).apply { addView(output) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.DKGRAY)
            gravity = Gravity.TOP
            addView(scan)
            addView(scroll)
        }
        setContentView(root)
        requestStoragePermission()
    }

    private fun requestStoragePermission() {
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), permissionCode)
        }
    }

    private fun startScan() {
        output.text = "در حال اسکن..."
        worker.execute {
            val base = Environment.getExternalStorageDirectory()
            val empty = Scanner.findEmptyDirs(base)
            val leftovers = Scanner.findAppLeftovers(this)

            val text = buildString {
                appendLine("📂 پوشه‌های خالی: ${empty.size}")
                empty.take(100).forEach { appendLine("• ${it.path}") }
                appendLine()
                appendLine("🗑 باقی‌مانده‌ی نرم‌افزار حذف‌شده: ${leftovers.size}")
                leftovers.forEach {
                    appendLine("• ${it.path}  (${it.sizeBytes / 1024} KB)")
                }
                appendLine()
                appendLine("هیچ موردی به‌صورت خودکار حذف نمی‌شود. مسیرها را بررسی و خودتان پاک کنید.")
            }
            runOnUiThread { output.text = text }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        worker.shutdown()
    }
}
