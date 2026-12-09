package com.mc88.vela.system

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.mc88.vela.R

object Sounds {
    const val TICK = 0
    const val ON = 1
    const val OFF = 2
    const val NEXT = 3
    const val DONE = 4

    private val resources = intArrayOf(R.raw.tick, R.raw.on, R.raw.off, R.raw.next, R.raw.done)
    private val ids = IntArray(resources.size)
    private val ready = BooleanArray(resources.size)
    private var pool: SoundPool? = null

    private fun ensure(context: Context): SoundPool {
        pool?.let { return it }
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val created = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attributes).build()
        created.setOnLoadCompleteListener { _, id, status ->
            if (status == 0) for (i in ids.indices) if (ids[i] == id) ready[i] = true
        }
        for (i in resources.indices) ids[i] = created.load(context.applicationContext, resources[i], 1)
        pool = created
        return created
    }

    fun warm(context: Context) {
        ensure(context)
    }

    fun play(context: Context, which: Int) {
        val prefs = context.applicationContext.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("uiSounds", true)) return
        val p = ensure(context)
        if (ready[which]) p.play(ids[which], 0.5f, 0.5f, 1, 0, 1f)
    }
}
