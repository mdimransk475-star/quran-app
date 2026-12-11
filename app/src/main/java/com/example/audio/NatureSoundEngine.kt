package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.NatureSoundId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time acoustic PCM soundscape synthesizer for Nature Sounds.
 * Completely independent from QuranAudioEngine; never auto-starts with Quran recitations.
 */
class NatureSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val activeJobs = ConcurrentHashMap<NatureSoundId, Job>()
    private val activeTracks = ConcurrentHashMap<NatureSoundId, AudioTrack>()
    private val volumes = ConcurrentHashMap<NatureSoundId, Float>()

    fun startSound(id: NatureSoundId, volume: Float) {
        volumes[id] = volume.coerceIn(0f, 1f)
        if (activeJobs[id]?.isActive == true) {
            setVolume(id, volume)
            return
        }

        val job = scope.launch {
            val sampleRate = 22050
            val minBufferBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufferBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            activeTracks[id] = track
            val initialVol = volumes[id] ?: 0.65f
            track.setVolume(initialVol)
            track.play()

            val chunkSamples = minBufferBytes / 2
            val buffer = ShortArray(chunkSamples)
            val generator = createGenerator(id, sampleRate)

            try {
                while (isActive) {
                    generator.fill(buffer)
                    track.write(buffer, 0, buffer.size)
                }
            } finally {
                runCatching { track.pause() }
                runCatching { track.flush() }
                runCatching { track.release() }
                activeTracks.remove(id)
            }
        }
        activeJobs[id] = job
    }

    fun stopSound(id: NatureSoundId) {
        activeJobs.remove(id)?.cancel()
        activeTracks.remove(id)?.let { track ->
            runCatching { track.pause() }
            runCatching { track.flush() }
            runCatching { track.release() }
        }
    }

    fun setVolume(id: NatureSoundId, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        volumes[id] = clamped
        activeTracks[id]?.let { track ->
            runCatching { track.setVolume(clamped) }
        }
    }

    fun stopAll() {
        NatureSoundId.entries.forEach { stopSound(it) }
    }

    private interface SoundGenerator {
        fun fill(out: ShortArray)
    }

    private fun createGenerator(id: NatureSoundId, sampleRate: Int): SoundGenerator {
        val rng = Random(id.ordinal * 997 + 42)
        return when (id) {
            NatureSoundId.RAIN -> object : SoundGenerator {
                var lp1 = 0.0
                var lp2 = 0.0
                var dropAmp = 0.0
                var dropPhase = 0.0
                var dropFreq = 1400.0
                override fun fill(out: ShortArray) {
                    for (i in out.indices) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        lp1 = lp1 * 0.92 + white * 0.08
                        lp2 = lp2 * 0.65 + white * 0.35
                        if (rng.nextDouble() < 0.0007) {
                            dropAmp = 0.25 + rng.nextDouble() * 0.25
                            dropFreq = 900.0 + rng.nextDouble() * 1400.0
                        }
                        dropAmp *= 0.996
                        dropPhase += 2.0 * PI * dropFreq / sampleRate
                        val drop = sin(dropPhase) * dropAmp
                        val sample = (lp1 * 0.55 + lp2 * 0.20 + drop * 0.22) * 0.72
                        out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }

            NatureSoundId.WIND -> object : SoundGenerator {
                var lp = 0.0
                var lfoPhase = 0.0
                override fun fill(out: ShortArray) {
                    for (i in out.indices) {
                        lfoPhase += 2.0 * PI * 0.16 / sampleRate
                        val gust = 0.45 + 0.45 * sin(lfoPhase) + 0.10 * sin(lfoPhase * 2.7)
                        val white = rng.nextDouble() * 2.0 - 1.0
                        val cutoff = 0.03 + 0.06 * gust
                        lp = lp * (1.0 - cutoff) + white * cutoff
                        val sample = lp * (0.6 + 0.7 * gust) * 1.35
                        out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }

            NatureSoundId.WATER -> object : SoundGenerator {
                var lp = 0.0
                var bp = 0.0
                var modPhase = 0.0
                var bubbleAmp = 0.0
                var bubblePhase = 0.0
                var bubbleFreq = 520.0
                override fun fill(out: ShortArray) {
                    for (i in out.indices) {
                        modPhase += 2.0 * PI * 0.45 / sampleRate
                        val flowMod = 0.7 + 0.3 * sin(modPhase)
                        val white = rng.nextDouble() * 2.0 - 1.0
                        lp = lp * 0.88 + white * 0.12
                        bp = bp * 0.75 + (lp - bp) * 0.25
                        if (rng.nextDouble() < 0.0014) {
                            bubbleAmp = 0.18 + rng.nextDouble() * 0.2
                            bubbleFreq = 380.0 + rng.nextDouble() * 520.0
                        }
                        bubbleAmp *= 0.992
                        bubblePhase += 2.0 * PI * (bubbleFreq + (1.0 - bubbleAmp) * 260.0) / sampleRate
                        val bubble = sin(bubblePhase) * bubbleAmp
                        val sample = (lp * 0.48 * flowMod + bp * 0.35 + bubble * 0.28) * 0.78
                        out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }

            NatureSoundId.BIRDS -> object : SoundGenerator {
                var breeze = 0.0
                var chirpRemaining = 0
                var chirpTotal = 1
                var chirpPhase = 0.0
                var baseFreq = 2600.0
                var sweepFreq = 900.0
                var cooldown = sampleRate / 2
                override fun fill(out: ShortArray) {
                    for (i in out.indices) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        breeze = breeze * 0.97 + white * 0.03
                        var bird = 0.0
                        if (chirpRemaining > 0) {
                            val progress = 1.0 - chirpRemaining.toDouble() / chirpTotal
                            val env = sin(progress * PI)
                            val freq = baseFreq + sin(progress * PI * 3.0) * sweepFreq
                            chirpPhase += 2.0 * PI * freq / sampleRate
                            bird = (sin(chirpPhase) * 0.7 + sin(chirpPhase * 2.0) * 0.25) * env * 0.35
                            chirpRemaining--
                        } else {
                            cooldown--
                            if (cooldown <= 0) {
                                chirpTotal = (sampleRate * (0.09 + rng.nextDouble() * 0.14)).toInt()
                                chirpRemaining = chirpTotal
                                baseFreq = 2100.0 + rng.nextDouble() * 1600.0
                                sweepFreq = 450.0 + rng.nextDouble() * 900.0
                                cooldown = if (rng.nextDouble() < 0.55) {
                                    (sampleRate * (0.06 + rng.nextDouble() * 0.15)).toInt()
                                } else {
                                    (sampleRate * (0.8 + rng.nextDouble() * 1.9)).toInt()
                                }
                            }
                        }
                        val sample = breeze * 0.25 + bird
                        out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }

            NatureSoundId.DUCKS -> object : SoundGenerator {
                var pond = 0.0
                var quackRemaining = 0
                var quackTotal = 1
                var quackPhase = 0.0
                var quacksInBurst = 0
                var cooldown = sampleRate / 3
                override fun fill(out: ShortArray) {
                    for (i in out.indices) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        pond = pond * 0.94 + white * 0.06
                        var duck = 0.0
                        if (quackRemaining > 0) {
                            val p = 1.0 - quackRemaining.toDouble() / quackTotal
                            val env = sin(p * PI)
                            val f0 = 330.0 - 75.0 * p
                            quackPhase += 2.0 * PI * f0 / sampleRate
                            // Formant-like nasal harmonics for gentle distant duck quack
                            val wave = sin(quackPhase) * 0.35 +
                                sin(quackPhase * 2.0) * 0.45 +
                                sin(quackPhase * 3.0) * 0.35 +
                                sin(quackPhase * 4.0) * 0.15
                            duck = wave * env * 0.28
                            quackRemaining--
                        } else {
                            cooldown--
                            if (cooldown <= 0) {
                                quackTotal = (sampleRate * (0.14 + rng.nextDouble() * 0.08)).toInt()
                                quackRemaining = quackTotal
                                if (quacksInBurst <= 0) {
                                    quacksInBurst = 2 + rng.nextInt(3)
                                }
                                quacksInBurst--
                                cooldown = if (quacksInBurst > 0) {
                                    (sampleRate * (0.12 + rng.nextDouble() * 0.09)).toInt()
                                } else {
                                    (sampleRate * (1.8 + rng.nextDouble() * 2.4)).toInt()
                                }
                            }
                        }
                        val sample = pond * 0.35 + duck
                        out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }

            NatureSoundId.FOREST -> object : SoundGenerator {
                var canopy = 0.0
                var lfoPhase = 0.0
                var birdRemaining = 0
                var birdTotal = 1
                var birdPhase = 0.0
                var birdFreq = 2400.0
                var birdCooldown = sampleRate
                override fun fill(out: ShortArray) {
                    for (i in out.indices) {
                        lfoPhase += 2.0 * PI * 0.11 / sampleRate
                        val swell = 0.55 + 0.45 * sin(lfoPhase)
                        val white = rng.nextDouble() * 2.0 - 1.0
                        canopy = canopy * 0.955 + white * 0.045
                        var distantBird = 0.0
                        if (birdRemaining > 0) {
                            val p = 1.0 - birdRemaining.toDouble() / birdTotal
                            val env = sin(p * PI)
                            birdPhase += 2.0 * PI * (birdFreq + 320.0 * sin(p * PI * 2.0)) / sampleRate
                            distantBird = sin(birdPhase) * env * 0.16
                            birdRemaining--
                        } else {
                            birdCooldown--
                            if (birdCooldown <= 0) {
                                birdTotal = (sampleRate * (0.12 + rng.nextDouble() * 0.12)).toInt()
                                birdRemaining = birdTotal
                                birdFreq = 1900.0 + rng.nextDouble() * 1400.0
                                birdCooldown = (sampleRate * (1.4 + rng.nextDouble() * 2.8)).toInt()
                            }
                        }
                        val sample = canopy * 0.9 * swell + distantBird
                        out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }
        }
    }
}
