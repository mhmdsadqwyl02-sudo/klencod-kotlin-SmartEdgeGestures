package com.smartedge.gestures

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
    private val blue = Color.rgb(35, 133, 255)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 28, 22, 20); setBackgroundColor(Color.rgb(8, 12, 27)) }
        val title = TextView(this).apply { text = "SMART EDGE\nGESTURES"; textSize = 28f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; setPadding(0, 18, 0, 10) }
        root.addView(title)
        root.addView(TextView(this).apply { text = "التحكم الذكي بالإيماءات"; textSize = 18f; gravity = Gravity.CENTER; setTextColor(Color.LTGRAY); setPadding(0, 0, 0, 26) })
        root.addView(card("المشغل السريع العائم", "افتح لوحة زجاجية صغيرة مشابهة للصورة المرجعية") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                Toast.makeText(this, "اسمح بالظهور فوق التطبيقات، ثم ارجع واضغط تشغيل", Toast.LENGTH_LONG).show()
            } else startService(Intent(this, FloatingPanelService::class.java).setAction(FloatingPanelService.ACTION_SHOW))
        })
        root.addView(card("إعدادات القبضتين", "اليمين واليسار، الحساسية، الحجم والشفافية") { showEdgeSettings() })
        root.addView(card("تشغيل مناطق الإيماءات", "اسحب من الحافة: للأعلى الرئيسية، للأسفل التطبيقات الأخيرة، والسحب القصير رجوع") { if (!Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) else startService(Intent(this, EdgeOverlayService::class.java)) })
        root.addView(card("إيقاف مناطق الإيماءات", "إزالة مناطق اليمين واليسار") { startService(Intent(this, EdgeOverlayService::class.java).setAction("stop")) })
        root.addView(card("تسجيل الشاشة", "اختيار الصوت والعد التنازلي ثم بدء التسجيل") { startActivity(Intent(this, ScreenRecordActivity::class.java)) })
        root.addView(card("صلاحية الإيماءات", "تفعيل أو إيقاف خدمة إمكانية الوصول") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        root.addView(card("نسخ احتياطي للإعدادات", "تصدير إعدادات التطبيق إلى ملف JSON") { createBackup() })
        root.addView(TextView(this).apply { text = "يعمل دون إنترنت. بعض مفاتيح النظام تفتح إعداداتها بسبب قيود Android."; textSize = 12f; setTextColor(0xffaab4ce.toInt()); gravity = Gravity.CENTER; setPadding(8, 22, 8, 0) })
        setContentView(ScrollView(this).apply { addView(root) })
    }
    private fun card(name: String, detail: String, action: () -> Unit): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 16, 18, 16); background = rounded(0xff171f36.toInt(), 22) }
        box.addView(TextView(this).apply { text = name; textSize = 17f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) })
        box.addView(TextView(this).apply { text = detail; textSize = 13f; setTextColor(0xffbac6e2.toInt()); setPadding(0, 6, 0, 12) })
        box.addView(Button(this).apply { text = "فتح"; setTextColor(Color.WHITE); backgroundTintList = android.content.res.ColorStateList.valueOf(blue); setOnClickListener { action() } })
        return box.apply { layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 } }
    }
    private fun rounded(color: Int, radius: Float) = android.graphics.drawable.GradientDrawable().apply { setColor(color); cornerRadius = radius; setStroke(1, 0x445d8dca) }
    private fun showEdgeSettings() {
        val p = getSharedPreferences("edge", MODE_PRIVATE)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 24, 28, 24); setBackgroundColor(0xff0b1020.toInt()) }
        layout.addView(TextView(this).apply { text = "تخصيص القبضتين"; textSize = 22f; setTextColor(Color.WHITE) })
        fun slider(label: String, key: String, max: Int, default: Int) {
            layout.addView(TextView(this).apply { text = label; setTextColor(Color.LTGRAY); setPadding(0, 14, 0, 4) })
            layout.addView(SeekBar(this).apply { this.max = max; progress = p.getInt(key, default); setOnSeekBarChangeListener(object: android.widget.SeekBar.OnSeekBarChangeListener { override fun onProgressChanged(s: SeekBar?, v: Int, u: Boolean) { if (u) p.edit().putInt(key, v).apply() }; override fun onStartTrackingTouch(s: SeekBar?) {}; override fun onStopTrackingTouch(s: SeekBar?) {} }) })
        }
        slider("عرض القبضة", "width", 100, 22); slider("طول القبضة", "height", 100, 38); slider("الارتفاع", "offset", 100, 50); slider("الحساسية", "sensitivity", 100, 55); slider("الشفافية", "alpha", 100, 75)
        AlertDialogBuilderCompat(this, layout).show()
    }
    private fun createBackup() {
        val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "application/json"; putExtra(Intent.EXTRA_TITLE, "SmartEdge-backup.json") }
        startActivityForResult(i, 91)
    }
    @Deprecated("legacy activity result for Android 5 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 91 && resultCode == RESULT_OK && data?.data != null) {
            val prefs = getSharedPreferences("edge", MODE_PRIVATE)
            val json = org.json.JSONObject().apply { listOf("width", "height", "offset", "sensitivity", "alpha").forEach { put(it, prefs.getInt(it, 0)) } }.toString(2)
            contentResolver.openOutputStream(data.data!!)?.use { it.write(json.toByteArray()) }
            Toast.makeText(this, "تم حفظ النسخة الاحتياطية", Toast.LENGTH_SHORT).show()
        }
    }
}

private class AlertDialogBuilderCompat(private val activity: Activity, private val view: View) {
    fun show() = android.app.AlertDialog.Builder(activity).setView(view).setPositiveButton("حفظ", null).setNegativeButton("إغلاق", null).show()
}