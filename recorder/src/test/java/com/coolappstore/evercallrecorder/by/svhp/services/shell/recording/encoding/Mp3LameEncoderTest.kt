package com.coolappstore.evercallrecorder.by.svhp.services.shell.recording.encoding

import com.coolappstore.evercallrecorder.by.svhp.data.recording.RecordingCodec
import com.coolappstore.evercallrecorder.by.svhp.services.shell.recording.AudioConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

class Mp3LameEncoderTest {

    @Test
    fun `mp3 codec metadata is configured`() {
        assertEquals("mp3", RecordingCodec.MP3.key)
        assertEquals(".mp3", RecordingCodec.MP3.containerExtension)
        assertEquals("audio/mpeg", RecordingCodec.MP3.mimeType)
        assertTrue(RecordingCodec.MP3.isSupported())
        assertTrue(RecordingCodec.MP3.isBitRateSupported(32_000))
        assertEquals(RecordingCodec.MP3, RecordingCodec.fromKey("mp3"))
    }

    @Test
    fun `encodes mono 16kHz PCM16 into valid MP3 frames`() {
        val tempFile = File.createTempFile("test_mono_", ".mp3")
        tempFile.deleteOnExit()

        RandomAccessFile(tempFile, "rw").use { raf ->
            val encoder = Mp3LameEncoder(
                outputFileDescriptor = raf.fd,
                sampleRate = AudioConfig.SAMPLE_RATE,
                channelCount = 1,
                bitrateBps = 32_000
            )
            // Feed 1 second (50 blocks of 20ms) of 440Hz sine wave
            val pcm = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
            var sampleIdx = 0
            repeat(50) {
                pcm.clear()
                for (i in 0 until AudioConfig.BLOCK_SAMPLE_COUNT) {
                    val sample = (sin(2.0 * PI * 440.0 * sampleIdx / AudioConfig.SAMPLE_RATE) * 16000.0).toInt().toShort()
                    pcm.putShort(sample)
                    sampleIdx++
                }
                pcm.flip()
                encoder.encode(pcm)
            }
            encoder.finish()
            encoder.release()
        }

        val bytes = tempFile.readBytes()
        assertTrue("Expected non-empty MP3 output, got ${bytes.size} bytes", bytes.size > 1000)
        // Verify MPEG frame sync header (0xFF followed by 0xE0..0xFF)
        val hasSync = (0 until bytes.size - 1).any { idx ->
            (bytes[idx].toInt() and 0xFF) == 0xFF && (bytes[idx + 1].toInt() and 0xE0) == 0xE0
        }
        assertTrue("Expected valid MPEG audio frame sync header", hasSync)
    }

    @Test
    fun `encodes stereo 16kHz PCM16 into valid MP3 frames`() {
        val tempFile = File.createTempFile("test_stereo_", ".mp3")
        tempFile.deleteOnExit()

        RandomAccessFile(tempFile, "rw").use { raf ->
            val encoder = Mp3LameEncoder(
                outputFileDescriptor = raf.fd,
                sampleRate = AudioConfig.SAMPLE_RATE,
                channelCount = 2,
                bitrateBps = 64_000
            )
            val pcm = ByteBuffer.allocateDirect(AudioConfig.STEREO_BLOCK_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
            var sampleIdx = 0
            repeat(50) {
                pcm.clear()
                for (i in 0 until AudioConfig.BLOCK_SAMPLE_COUNT) {
                    val sampleL = (sin(2.0 * PI * 440.0 * sampleIdx / AudioConfig.SAMPLE_RATE) * 16000.0).toInt().toShort()
                    val sampleR = (sin(2.0 * PI * 880.0 * sampleIdx / AudioConfig.SAMPLE_RATE) * 16000.0).toInt().toShort()
                    pcm.putShort(sampleL)
                    pcm.putShort(sampleR)
                    sampleIdx++
                }
                pcm.flip()
                encoder.encode(pcm)
            }
            encoder.finish()
            encoder.release()
        }

        val bytes = tempFile.readBytes()
        assertTrue("Expected non-empty stereo MP3 output, got ${bytes.size} bytes", bytes.size > 2000)
        val hasSync = (0 until bytes.size - 1).any { idx ->
            (bytes[idx].toInt() and 0xFF) == 0xFF && (bytes[idx + 1].toInt() and 0xE0) == 0xE0
        }
        assertTrue("Expected valid MPEG audio frame sync header", hasSync)
    }
}
