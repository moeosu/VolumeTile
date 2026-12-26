package com.moeosu.volumetile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.media.AudioManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class VolumeTileService : TileService() {
    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshTile()
        }
    }

    private var receiverRegistered = false

    override fun onStartListening() {
        super.onStartListening()
        registerVolumeReceiver()
        refreshTile()
    }

    override fun onStopListening() {
        if (receiverRegistered) {
            unregisterReceiver(volumeReceiver)
            receiverRegistered = false
        }
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        // ADJUST_SAME leaves the volume unchanged; FLAG_SHOW_UI asks Android to show its native volume panel.
        audio.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_SAME,
            AudioManager.FLAG_SHOW_UI
        )
        refreshTile()
    }

    private fun registerVolumeReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(volumeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(volumeReceiver, filter)
        }
        receiverRegistered = true
    }

    private fun refreshTile() {
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maximum = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val tile = qsTile ?: return

        tile.label = "$current/$maximum"
        if (Build.VERSION.SDK_INT >= 29) {
            tile.subtitle = "媒体音量"
        }
        tile.state = Tile.STATE_ACTIVE
        tile.icon = android.graphics.drawable.Icon.createWithBitmap(createNumberIcon(current))
        tile.updateTile()
    }

    private fun createNumberIcon(number: Int): Bitmap {
        val size = (48 * resources.displayMetrics.density).toInt().coerceAtLeast(48)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            textSize = size * if (number >= 100) 0.38f else if (number >= 10) 0.48f else 0.58f
        }
        val baseline = size / 2f - (paint.ascent() + paint.descent()) / 2f
        canvas.drawText(number.toString(), size / 2f, baseline, paint)
        return bitmap
    }
}
