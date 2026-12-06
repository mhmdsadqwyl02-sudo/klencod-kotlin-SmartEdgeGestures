package com.smartedge.gestures

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

class QuickPanelTileService:TileService(){
    override fun onClick(){super.onClick();if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"امنح صلاحية الظهور فوق التطبيقات من التطبيق",Toast.LENGTH_LONG).show();startActivityAndCollapse(Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return};startService(Intent(this,FloatingPanelService::class.java).setAction(FloatingPanelService.ACTION_SHOW));qsTile?.state=Tile.STATE_ACTIVE;qsTile?.updateTile()}
}
