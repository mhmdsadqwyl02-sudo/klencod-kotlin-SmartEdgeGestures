package com.smartedge.gestures

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.*
import android.widget.FrameLayout

/** Lightweight edge touch zones. Swipe mapping is user-adjustable in the next settings layer. */
class EdgeOverlayService:Service(){
    private lateinit var wm:WindowManager;private val views=mutableListOf<View>()
    override fun onBind(intent:Intent?):IBinder?=null
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{if(intent?.action=="stop")remove();else add();return START_STICKY}
    private fun add(){if(views.isNotEmpty()||!Settings.canDrawOverlays(this))return;wm=getSystemService(WINDOW_SERVICE) as WindowManager
        listOf(Gravity.LEFT,Gravity.RIGHT).forEach{side->val v=FrameLayout(this).apply{background=GradientDrawable().apply{setColor(0x334c9eff);cornerRadius=24f};setOnTouchListener(object:View.OnTouchListener{var downX=0f;var downY=0f;override fun onTouch(v:View,e:MotionEvent):Boolean{if(e.action==MotionEvent.ACTION_DOWN){downX=e.rawX;downY=e.rawY;return true};if(e.action==MotionEvent.ACTION_UP){val dx=e.rawX-downX;val dy=e.rawY-downY;val action=when{dy < -55->AccessibilityServiceGlobal.HOME;dy>55->AccessibilityServiceGlobal.RECENTS;else->AccessibilityServiceGlobal.BACK};startService(Intent(this@EdgeOverlayService,EdgeAccessibilityService::class.java).setAction(EdgeAccessibilityService.ACTION_GLOBAL).putExtra("action",action));return true};return true}})};val p=WindowManager.LayoutParams((resources.displayMetrics.density*20).toInt(),(resources.displayMetrics.heightPixels*0.35f).toInt(),if(Build.VERSION.SDK_INT>=26)WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT).apply{gravity=side or Gravity.CENTER_VERTICAL;x=0;y=0};wm.addView(v,p);views.add(v)} }
    private fun remove(){if(::wm.isInitialized)views.forEach{try{wm.removeView(it)}catch(_:Exception){}};views.clear();stopSelf()}
    override fun onDestroy(){remove();super.onDestroy()}
}
