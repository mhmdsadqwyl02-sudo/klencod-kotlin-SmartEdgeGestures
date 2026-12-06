package com.smartedge.gestures

import android.app.*
import android.content.*
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import java.io.File

class ScreenRecordingService:Service(){
    companion object{const val ACTION_START="record_start";const val ACTION_STOP="record_stop";const val CHANNEL="screen_record"}
    private var projection:MediaProjection?=null;private var recorder:MediaRecorder?=null;private var display:VirtualDisplay?=null;private var file:File?=null
    override fun onBind(intent:Intent?)=null
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{if(intent?.action==ACTION_STOP){stopRecording();return START_NOT_STICKY};if(intent?.action==ACTION_START){startForeground(71,notification("تهيئة التسجيل"));val code=intent.getIntExtra("resultCode",Activity.RESULT_CANCELED);val data=intent.getParcelableExtra<Intent>("projectionData")?:return START_NOT_STICKY;val mode=intent.getIntExtra("audioMode",0);val delay=intent.getIntExtra("countdown",0);Handler(Looper.getMainLooper()).postDelayed({startCapture(code,data,mode)},delay*1000L)};return START_STICKY}
    private fun startCapture(code:Int,data:Intent,mode:Int){try{val mgr=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;projection=mgr.getMediaProjection(code,data);val dm=resources.displayMetrics;val w=dm.widthPixels;val h=dm.heightPixels;val density=dm.densityDpi;val dir=getExternalFilesDir("Recordings")?:filesDir;dir.mkdirs();file=File(dir,"Screen-${System.currentTimeMillis()}.mp4")
        recorder=if(Build.VERSION.SDK_INT>=31)MediaRecorder(this)else @Suppress("DEPRECATION") MediaRecorder()
        recorder?.apply{if(mode==1||mode==3){try{setAudioSource(MediaRecorder.AudioSource.MIC)}catch(_:Exception){}};setVideoSource(MediaRecorder.VideoSource.SURFACE);setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);setOutputFile(file!!.absolutePath);setVideoEncoder(MediaRecorder.VideoEncoder.H264);setVideoSize(w.coerceAtMost(1080),h.coerceAtMost(1920));setVideoFrameRate(30);setVideoEncodingBitRate(5_000_000);if(mode==1||mode==3){setAudioEncoder(MediaRecorder.AudioEncoder.AAC);setAudioEncodingBitRate(128000);setAudioSamplingRate(44100)};prepare()}
        display=projection?.createVirtualDisplay("SmartEdgeRecord",w,h,density,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,recorder?.surface,null,null);recorder?.start();startForeground(71,notification("جارٍ تسجيل الشاشة"))
    }catch(e:Exception){stopRecording()}}
    private fun notification(text:String):Notification{if(Build.VERSION.SDK_INT>=26){val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager;nm.createNotificationChannel(NotificationChannel(CHANNEL,"Screen recording",NotificationManager.IMPORTANCE_LOW))};val stop=PendingIntent.getService(this,1,Intent(this,ScreenRecordingService::class.java).setAction(ACTION_STOP),PendingIntent.FLAG_UPDATE_CURRENT or if(Build.VERSION.SDK_INT>=23)PendingIntent.FLAG_IMMUTABLE else 0);return Notification.Builder(this).setContentTitle("Smart Edge Gestures").setContentText(text).setSmallIcon(android.R.drawable.presence_video_online).addAction(Notification.Action.Builder(null,"إيقاف",stop).build()).setOngoing(true).let{if(Build.VERSION.SDK_INT>=26)it.setChannelId(CHANNEL);it.build()}}
    private fun stopRecording(){try{recorder?.stop()}catch(_:Exception){};try{recorder?.reset();recorder?.release()}catch(_:Exception){};recorder=null;try{display?.release()}catch(_:Exception){};display=null;try{projection?.stop()}catch(_:Exception){};projection=null;stopForeground(true);stopSelf()}
    override fun onDestroy(){stopRecording();super.onDestroy()}
}
