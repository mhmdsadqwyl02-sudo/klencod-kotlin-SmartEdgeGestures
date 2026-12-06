package com.smartedge.gestures

import android.app.*
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*

class FloatingPanelService : Service() {
    companion object { const val ACTION_SHOW = "show"; const val ACTION_HIDE = "hide" }
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams
    override fun onBind(intent: Intent?) = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_HIDE) removePanel() else showPanel()
        return START_STICKY
    }
    private fun showPanel() {
        if (panel != null || !Settings.canDrawOverlays(this)) return
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(15), dp(15), dp(15)); background = glass(); elevation = dp(18).toFloat() }
        // The layout intentionally resembles the user's reference: two vertical sliders, media keys, then compact round toggles.
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; weightSum = 3f }
        val brightness = verticalSlider("☼", 100, Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 130) * 100 / 255) { value ->
            if (Settings.System.canWrite(this@FloatingPanelService)) Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, value * 255 / 100)
            else openSettings(Settings.ACTION_MANAGE_WRITE_SETTINGS)
        }
        val volume = verticalSlider("◖))", 100, (getSystemService(AUDIO_SERVICE) as AudioManager).getStreamVolume(AudioManager.STREAM_MUSIC) * 100 / (getSystemService(AUDIO_SERVICE) as AudioManager).getStreamMaxVolume(AudioManager.STREAM_MUSIC)) { value ->
            val am = getSystemService(AUDIO_SERVICE) as AudioManager; am.setStreamVolume(AudioManager.STREAM_MUSIC, value * am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) / 100, 0)
        }
        top.addView(brightness, LinearLayout.LayoutParams(0, dp(172), 1f)); top.addView(volume, LinearLayout.LayoutParams(0, dp(172), 1f))
        val media = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; background = round(0x33ffffff, 24); setPadding(dp(5), dp(8), dp(5), dp(8)) }
        val music = TextView(this).apply { text = "♫      ♬"; textSize = 26f; gravity = Gravity.CENTER; setTextColor(Color.WHITE) }
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER; addView(textButton("⏮") { mediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }); addView(textButton("▶") { mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY) }); addView(textButton("⏭") { mediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) }) }
        media.addView(music); media.addView(controls); top.addView(media, LinearLayout.LayoutParams(0, dp(172), 1.35f)); outer.addView(top)
        val toggles = arrayOf(
            "Wi-Fi" to "◉", "بيانات" to "⇅", "الصوت" to "◖))", "Bluetooth" to "ᛒ",
            "لقطة" to "▧", "تدوير" to "⟳", "منبه" to "◷", "مصباح" to "☼",
            "ليل" to "☾", "تسجيل" to "▣", "آلة حاسبة" to "▦", "إغلاق" to "×"
        )
        val grid = GridLayout(this).apply { columnCount = 4; rowCount = 3; setPadding(0, dp(8), 0, 0) }
        toggles.forEach { (name, glyph) -> grid.addView(tile(name, glyph), GridLayout.LayoutParams().apply { width = 0; height = dp(63); columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); setMargins(dp(3), dp(3), dp(3), dp(3)) }) }
        outer.addView(grid)
        params = WindowManager.LayoutParams(dp(286), WindowManager.LayoutParams.WRAP_CONTENT, if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.CENTER; x = 0; y = dp(45) }
        outer.setOnTouchListener(object : View.OnTouchListener { var sx=0f; var sy=0f; var px=0; var py=0; override fun onTouch(v: View, e: MotionEvent): Boolean { when(e.action){ MotionEvent.ACTION_DOWN->{sx=e.rawX; sy=e.rawY; px=params.x; py=params.y; return true}; MotionEvent.ACTION_MOVE->{params.x=px+(e.rawX-sx).toInt(); params.y=py+(e.rawY-sy).toInt(); wm.updateViewLayout(outer,params); return true} }; return false } })
        panel = outer; wm.addView(outer, params)
    }
    private fun verticalSlider(label: String, max: Int, initial: Int, onChange: (Int)->Unit): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; background = round(0x22ffffff, 30); setPadding(dp(5), dp(8), dp(5), dp(8)) }
        box.addView(TextView(this).apply { text = label; textSize = 22f; gravity = Gravity.CENTER; setTextColor(Color.WHITE) })
        val seek = SeekBar(this).apply { this.max=max; progress=initial.coerceIn(0,max); rotation = -90f; setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener { override fun onProgressChanged(s: SeekBar?, v: Int, user: Boolean) { if(user) onChange(v) }; override fun onStartTrackingTouch(s: SeekBar?) {}; override fun onStopTrackingTouch(s: SeekBar?) {} }) }
        box.addView(seek, LinearLayout.LayoutParams(dp(130), dp(42)).apply { gravity=Gravity.CENTER; topMargin=dp(30); bottomMargin=dp(22) }); return box
    }
    private fun tile(name: String, glyph: String): View = LinearLayout(this).apply {
        orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
        val button=TextView(this@FloatingPanelService).apply { text=glyph; textSize=24f; gravity=Gravity.CENTER; setTextColor(Color.WHITE); background=round(if(name=="Wi-Fi"||name=="الصوت"||name=="Bluetooth") 0xff167be8.toInt() else 0x33ffffff, 100); layoutParams=LinearLayout.LayoutParams(dp(42),dp(42)) }
        addView(button); addView(TextView(this@FloatingPanelService).apply { text=name; textSize=9f; setTextColor(Color.WHITE); gravity=Gravity.CENTER; setPadding(0,dp(3),0,0) })
        setOnClickListener { handle(name) }
    }
    private fun textButton(t:String, action:()->Unit)=TextView(this).apply { text=t; textSize=18f; gravity=Gravity.CENTER; setTextColor(Color.WHITE); setPadding(dp(5),dp(8),dp(5),dp(8)); setOnClickListener { action() } }
    private fun handle(name:String) { when(name){ "Wi-Fi"->openSettings(Settings.ACTION_WIFI_SETTINGS); "بيانات"->openSettings(Settings.ACTION_DATA_ROAMING_SETTINGS); "Bluetooth"->{ try { val b=getSystemService(BLUETOOTH_SERVICE) as android.bluetooth.BluetoothAdapter; if(Build.VERSION.SDK_INT<33) { if(b.isEnabled) b.disable() else b.enable() } else openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) } catch(_:Exception){openSettings(Settings.ACTION_BLUETOOTH_SETTINGS)} }; "الصوت"->(getSystemService(AUDIO_SERVICE) as AudioManager).adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI); "لقطة"->performGlobal(AccessibilityServiceGlobal.SCREENSHOT); "تدوير"->openSettings(Settings.ACTION_DISPLAY_SETTINGS); "منبه"->openSettings("android.intent.action.SET_ALARM"); "مصباح"->torch(); "ليل"->openSettings(Settings.ACTION_DISPLAY_SETTINGS); "تسجيل"->startActivity(Intent(this,ScreenRecordActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); "آلة حاسبة"->openSettings("android.intent.action.MAIN"); "إغلاق"->removePanel() } }
    private fun performGlobal(action:Int) { Toast.makeText(this,"فعّل خدمة إمكانية الوصول لاستخدام أوامر النظام",Toast.LENGTH_SHORT).show(); sendBroadcast(Intent(EdgeAccessibilityService.ACTION_GLOBAL).putExtra("action",action)) }
    private fun mediaKey(code:Int){ try { val am=getSystemService(AUDIO_SERVICE) as AudioManager; am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN,code)); am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP,code)) }catch(_:Exception){} }
    private fun torch(){ try { val cm=getSystemService(CAMERA_SERVICE) as CameraManager; val id=cm.cameraIdList.firstOrNull { cm.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE)==true }; if(id!=null) cm.setTorchMode(id,true) }catch(_:Exception){Toast.makeText(this,"المصباح غير متاح",Toast.LENGTH_SHORT).show()} }
    private fun openSettings(action:String){ try { startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }catch(_:Exception){} }
    private fun glass()=GradientDrawable().apply { setColor(0xddbacde2.toInt()); cornerRadius=dp(28).toFloat(); setStroke(dp(1),0x66ffffff) }
    private fun round(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat();setStroke(dp(1),0x22ffffff)}
    private fun dp(v:Int)= (v*resources.displayMetrics.density).toInt()
    private fun removePanel(){ try{panel?.let{wm.removeView(it)} }catch(_:Exception){}; panel=null; stopSelf() }
    override fun onDestroy(){removePanel();super.onDestroy()}
}

object AccessibilityServiceGlobal { const val SCREENSHOT=1; const val HOME=2; const val BACK=3; const val RECENTS=4 }
