package com.mc88.vela.ui.setup

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.mc88.vela.R
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.LocalVela

private const val TARGET_VOLUME = 0.32f

@Composable
fun SetupMusic(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val s = LocalSettings.current
    val t = LocalVela.current
    val owner = LocalLifecycleOwner.current
    val enabled = s.setupMusic

    DisposableEffect(enabled, owner) {
        val audio = context.getSystemService(AudioManager::class.java)
        var player: MediaPlayer? = null
        var fade: ValueAnimator? = null
        var volume = 0f

        fun release(p: MediaPlayer, fadeOut: Boolean) {
            if (!fadeOut) {
                runCatching { p.release() }
                return
            }
            ValueAnimator.ofFloat(volume, 0f).apply {
                duration = 700
                addUpdateListener { runCatching { p.setVolume(it.animatedValue as Float, it.animatedValue as Float) } }
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        runCatching { p.release() }
                    }
                })
                start()
            }
        }

        fun start() {
            if (!enabled || player != null) return
            if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.isMusicActive) return
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val created = runCatching {
                MediaPlayer.create(context, R.raw.setup_ambient, attributes, audio.generateAudioSessionId())
            }.getOrNull() ?: return
            created.isLooping = true
            created.setVolume(0f, 0f)
            created.start()
            player = created
            fade = ValueAnimator.ofFloat(0f, TARGET_VOLUME).apply {
                duration = 3500
                addUpdateListener {
                    volume = it.animatedValue as Float
                    runCatching { created.setVolume(volume, volume) }
                }
                start()
            }
        }

        fun stop(fadeOut: Boolean) {
            fade?.cancel()
            player?.let { release(it, fadeOut) }
            player = null
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) start()
            else if (event == Lifecycle.Event.ON_PAUSE) stop(false)
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            stop(true)
        }
    }

    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(t.surface)
            .pressable({ s.setupMusic = !s.setupMusic })
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        KText(if (enabled) "♪  Music on" else "♪  Music off", size = 13.sp, color = t.muted)
    }
}
