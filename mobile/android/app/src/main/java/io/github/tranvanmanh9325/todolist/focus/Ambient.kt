package io.github.tranvanmanh9325.todolist.focus

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.random.Random

enum class Sound { OFF, RAIN, BROWN, WHITE }

private const val RATE = 22_050

private fun noise(sound: Sound): ShortArray {
    var last = 0f
    var drop = 0f
    return ShortArray(RATE * 8) {
        val white = Random.nextFloat() * 2 - 1
        val sample = when (sound) {
            Sound.BROWN -> {
                last = (last + .02f * white) / 1.02f
                last * 3.5f
            }
            Sound.RAIN -> {
                // A soft hiss with short random taps for the drops.
                last = .6f * last + .4f * white
                if (Random.nextFloat() < .0012f) drop = .7f
                drop *= .985f
                last * .22f + drop * white * .5f
            }
            else -> white * .25f
        }
        (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
    }
}

/** Looping noise synthesised on the device, so there are no audio files or licences. */
class Ambient {
    private var track: AudioTrack? = null

    fun play(sound: Sound) {
        stop()
        if (sound == Sound.OFF) return
        val samples = noise(sound)
        track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
            .apply {
                write(samples, 0, samples.size)
                setLoopPoints(0, samples.size, -1)
                play()
            }
    }

    fun stop() {
        track?.release()
        track = null
    }
}
