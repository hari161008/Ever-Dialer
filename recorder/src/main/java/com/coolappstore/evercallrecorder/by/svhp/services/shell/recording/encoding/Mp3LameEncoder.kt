package com.coolappstore.evercallrecorder.by.svhp.services.shell.recording.encoding

import com.coolappstore.evercallrecorder.by.svhp.services.shell.recording.AudioConfig
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import de.sciss.jump3r.mp3.BitStream
import de.sciss.jump3r.mp3.GainAnalysis
import de.sciss.jump3r.mp3.GetAudio
import de.sciss.jump3r.mp3.ID3Tag
import de.sciss.jump3r.mp3.Lame
import de.sciss.jump3r.mp3.LameGlobalFlags
import de.sciss.jump3r.mp3.MPEGMode
import de.sciss.jump3r.mp3.Parse
import de.sciss.jump3r.mp3.Presets
import de.sciss.jump3r.mp3.PsyModel
import de.sciss.jump3r.mp3.Quantize
import de.sciss.jump3r.mp3.QuantizePVT
import de.sciss.jump3r.mp3.Reservoir
import de.sciss.jump3r.mp3.Takehiro
import de.sciss.jump3r.mp3.VBRTag
import de.sciss.jump3r.mp3.VbrMode
import de.sciss.jump3r.mp3.Version
import de.sciss.jump3r.mpg.Common
import de.sciss.jump3r.mpg.Interface
import de.sciss.jump3r.mpg.MPGLib
import java.io.FileDescriptor
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Pure-Java LAME MP3 encoder for PCM16 audio, writing MP3 frames directly to [FileOutputStream].
 * Avoids MediaCodec/MediaMuxer (Android does not ship a built-in MP3 encoder or MP3 muxer)
 * and requires no native JNI libraries so it runs reliably in both app and Shizuku shell processes.
 */
internal class Mp3LameEncoder(
    outputFileDescriptor: FileDescriptor,
    sampleRate: Int = AudioConfig.SAMPLE_RATE,
    private val channelCount: Int,
    bitrateBps: Int
) {
    private val outputStream = FileOutputStream(outputFileDescriptor)
    private val lame = Lame()
    private val gfp: LameGlobalFlags
    private var finished = false
    private var released = false

    private var leftSamples = IntArray(0)
    private var rightSamples = IntArray(0)
    private var mp3Buffer = ByteArray(16384)

    init {
        val ga = GainAnalysis()
        val bs = BitStream()
        val p = Presets()
        val qupvt = QuantizePVT()
        val qu = Quantize()
        val vbr = VBRTag()
        val ver = Version()
        val id3 = ID3Tag()
        val rv = Reservoir()
        val tak = Takehiro()
        val parse = Parse()
        val gaud = GetAudio()
        val mpg = MPGLib()
        val intf = Interface()
        val common = Common()
        val psy = PsyModel()

        lame.setModules(ga, bs, p, qupvt, qu, vbr, ver, id3, mpg)
        bs.setModules(ga, mpg, ver, vbr)
        id3.setModules(bs, ver)
        p.setModules(lame)
        qu.setModules(bs, rv, qupvt, tak)
        qupvt.setModules(tak, rv, psy)
        rv.setModules(bs)
        tak.setModules(qupvt)
        vbr.setModules(lame, bs, ver)
        gaud.setModules(parse, mpg)
        parse.setModules(ver, id3, p)
        mpg.setModules(intf, common)
        intf.setModules(vbr, common)

        gfp = lame.lame_init()
        gfp.num_channels = channelCount
        gfp.in_samplerate = sampleRate
        gfp.out_samplerate = sampleRate
        gfp.mode = if (channelCount == 1) MPEGMode.MONO else MPEGMode.JOINT_STEREO
        gfp.VBR = VbrMode.vbr_off
        gfp.brate = (bitrateBps / 1000).coerceIn(8, 320)
        gfp.quality = 5
        gfp.bWriteVbrTag = false
        id3.id3tag_init(gfp)
        gfp.write_id3tag_automatic = false
        gfp.findReplayGain = false

        val rc = lame.lame_init_params(gfp)
        if (rc < 0) {
            throw IllegalStateException("LAME lame_init_params failed with code $rc")
        }
        runCatching {
            AppLogger.i("Mp3LameEncoder initialized: sampleRate=$sampleRate, channels=$channelCount, kbps=${gfp.brate}")
        }
    }

    fun encode(pcm: ByteBuffer) {
        if (released || finished) return
        val remaining = pcm.remaining()
        if (remaining <= 0) return

        val bytesPerFrame = channelCount * AudioConfig.PCM_BYTES_PER_SAMPLE
        val sampleCount = remaining / bytesPerFrame
        if (sampleCount <= 0) return

        if (leftSamples.size < sampleCount) {
            leftSamples = IntArray(sampleCount)
            rightSamples = IntArray(sampleCount)
        }

        val ordered = pcm.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until sampleCount) {
            val l = ordered.short.toInt() shl 16
            leftSamples[i] = l
            rightSamples[i] = if (channelCount == 2) (ordered.short.toInt() shl 16) else l
        }
        pcm.position(pcm.position() + sampleCount * bytesPerFrame)

        val neededMp3Size = (1.25 * sampleCount + 7200).toInt()
        if (mp3Buffer.size < neededMp3Size) {
            mp3Buffer = ByteArray(neededMp3Size)
        }

        val encodedBytes = lame.lame_encode_buffer_int(
            gfp,
            leftSamples,
            rightSamples,
            sampleCount,
            mp3Buffer,
            0,
            mp3Buffer.size
        )
        if (encodedBytes < 0) {
            throw IllegalStateException("LAME lame_encode_buffer_int failed with code $encodedBytes")
        }
        if (encodedBytes > 0) {
            outputStream.write(mp3Buffer, 0, encodedBytes)
        }
    }

    fun finish() {
        if (released || finished) return
        finished = true
        val flushBytes = lame.lame_encode_flush(gfp, mp3Buffer, 0, mp3Buffer.size)
        if (flushBytes > 0) {
            outputStream.write(mp3Buffer, 0, flushBytes)
        }
        runCatching { outputStream.flush() }
    }

    fun release() {
        if (released) return
        released = true
        runCatching {
            if (!finished) {
                finish()
            }
        }
        runCatching { lame.lame_close(gfp) }
        runCatching { outputStream.close() }
    }
}
