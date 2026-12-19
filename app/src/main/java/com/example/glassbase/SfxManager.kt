package com.example.glassbase

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import kotlin.math.PI
import kotlin.math.sin

class SfxManager(private val context: Context) {
    var enabled: Boolean = true
    var volume: Float = 0.8f
    private var bgmPlayer: MediaPlayer? = null
    private var bgmName: String? = null

    private fun tryPlayAsset(name: String): Boolean {
        if (!enabled) return true
        return try {
            val afd = context.assets.openFd("audio/$name")
            val mp = MediaPlayer()
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            mp.setVolume(volume, volume)
            mp.prepare()
            mp.start()
            mp.setOnCompletionListener { it.release() }
            afd.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun playPcm(buf: ShortArray, sampleRate: Int) {
        if (!enabled) return
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buf.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buf, 0, buf.size)
            track.setVolume(volume)
            track.play()
            val dur = (buf.size * 1000L / sampleRate) + 80L
            Thread {
                try { Thread.sleep(dur) } catch (_: Exception) {}
                try { track.stop() } catch (_: Exception) {}
                try { track.release() } catch (_: Exception) {}
            }.start()
        } catch (_: Exception) {}
    }

    private fun synthNotes(notes: List<Pair<Float, Int>>, gain: Float = 0.25f) {
        if (!enabled) return
        val sr = 22050
        var total = 0
        for ((_, ms) in notes) total += (sr * ms / 1000)
        val buf = ShortArray(total.coerceAtLeast(1))
        var offset = 0
        for ((freq, ms) in notes) {
            val n = (sr * ms / 1000).coerceAtLeast(1)
            var phase = 0.0
            for (i in 0 until n) {
                val t = i.toFloat() / n
                phase += 2.0 * PI * freq / sr
                val env = (1f - t * 0.75f).coerceIn(0f, 1f)
                val v = (sin(phase) * gain * env * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767)
                if (offset + i < buf.size) buf[offset + i] = v.toShort()
            }
            offset += n
        }
        playPcm(buf, sr)
    }

    fun playClick() {
        if (tryPlayAsset("sfx_click")) return
        synthNotes(listOf(880f to 28), 0.18f)
    }

    fun playTick() {
        if (!enabled) return
        if (tryPlayAsset("sfx_tick")) return
        synthNotes(listOf(1250f to 12), 0.06f)
    }

    fun playSelect() {
        if (tryPlayAsset("sfx_select")) return
        synthNotes(listOf(523f to 55, 659f to 90), 0.28f)
    }

    fun playTransition() {
        if (tryPlayAsset("sfx_transition")) return
        synthNotes(listOf(392f to 55, 523f to 75, 659f to 110), 0.20f)
    }

    fun playEnding(he: Boolean) {
        if (he) {
            if (tryPlayAsset("sfx_he")) return
            synthNotes(listOf(523f to 110, 659f to 110, 784f to 110, 1046f to 240), 0.30f)
        } else {
            if (tryPlayAsset("sfx_be")) return
            synthNotes(listOf(440f to 130, 349f to 130, 294f to 130, 220f to 300), 0.26f)
        }
    }

    fun updateBgm(sceneKey: String?) {
        val assetName = if (sceneKey == null) "bgm_title" else "bgm_$sceneKey"
        if (bgmName == assetName && bgmPlayer != null) {
            bgmPlayer?.setVolume(volume, volume)
            return
        }
        try { bgmPlayer?.release() } catch (_: Exception) {}
        bgmPlayer = null
        bgmName = assetName
        if (!enabled) return
        try {
            val afd = context.assets.openFd("audio/$assetName")
            val mp = MediaPlayer()
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            mp.isLooping = true
            mp.setVolume(volume, volume)
            mp.prepare()
            mp.start()
            bgmPlayer = mp
            afd.close()
        } catch (_: Exception) {
            bgmPlayer = null
        }
    }

    fun release() {
        try { bgmPlayer?.release() } catch (_: Exception) {}
        bgmPlayer = null
    }
}
