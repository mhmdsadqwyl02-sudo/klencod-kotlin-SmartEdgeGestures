package com.smartedge.gestures

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class ScreenRecordActivity : Activity() {
    private lateinit var audio: Spinner
    private lateinit var countdown: Spinner
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(26,24,26,24);setBackgroundColor(0xff0b1020.toInt())}
        root.addView(TextView(this).apply{text="إعداد تسجيل الشاشة";textSize=24f;setTextColor(-1);gravity=Gravity.CENTER})
        root.addView(TextView(this).apply{text="الصوت";textSize=16f;setTextColor(-1);setPadding(0,22,0,8)})
        audio=Spinner(this).apply{adapter=ArrayAdapter(this@ScreenRecordActivity,android.R.layout.simple_spinner_dropdown_item,arrayOf("بدون صوت","الميكروفون","صوت الوسائط الداخلي (غير مفعّل حالياً)","الوسائط + الميكروفون (الميكروفون فقط حالياً)"))};root.addView(audio)
        root.addView(TextView(this).apply{text="العد التنازلي";textSize=16f;setTextColor(-1);setPadding(0,22,0,8)})
        countdown=Spinner(this).apply{adapter=ArrayAdapter(this@ScreenRecordActivity,android.R.layout.simple_spinner_dropdown_item,arrayOf("بدون عد","3 ثوانٍ","5 ثوانٍ","10 ثوانٍ"))};root.addView(countdown)
        root.addView(Button(this).apply{text="بدء التسجيل";setOnClickListener{if((audio.selectedItemPosition==1||audio.selectedItemPosition==3)&&checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),45)}else requestProjection()}})
        root.addView(Button(this).apply{text="إيقاف التسجيل";setOnClickListener{startService(Intent(this@ScreenRecordActivity,ScreenRecordingService::class.java).setAction(ScreenRecordingService.ACTION_STOP));finish()}})
        setContentView(root)
    }
    private fun requestProjection(){val m=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;startActivityForResult(m.createScreenCaptureIntent(),44)}
    override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray){super.onRequestPermissionsResult(requestCode,permissions,grantResults);if(requestCode==45&&grantResults.isNotEmpty()&&grantResults[0]==PackageManager.PERMISSION_GRANTED)requestProjection()}
    @Deprecated("legacy result for broad Android compatibility")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==44&&resultCode==RESULT_OK&&data!=null){val seconds=when(countdown.selectedItemPosition){1->3;2->5;3->10;else->0};val i=Intent(this,ScreenRecordingService::class.java).apply{action=ScreenRecordingService.ACTION_START;putExtra("resultCode",resultCode);putExtra("projectionData",data);putExtra("audioMode",audio.selectedItemPosition);putExtra("countdown",seconds)};if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i)else startService(i);Toast.makeText(this,"تم السماح بالتسجيل؛ راجع إشعار التسجيل",Toast.LENGTH_LONG).show();finish()}}
}
