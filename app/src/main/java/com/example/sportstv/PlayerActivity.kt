package com.example.sportstv

import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_player)
        title = intent.getStringExtra("name")
    }

    override fun onStart() {
        super.onStart()
        val url = intent.getStringExtra("url") ?: return
        player = ExoPlayer.Builder(this).build().also { p ->
            findViewById<PlayerView>(R.id.playerView).player = p
            p.setMediaItem(MediaItem.fromUri(url))
            p.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(this@PlayerActivity, R.string.play_failed, Toast.LENGTH_LONG).show()
                }
            })
            p.prepare(); p.playWhenReady = true
        }
    }

    override fun onStop() { super.onStop(); player?.release(); player = null }
}
