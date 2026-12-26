package com.ghostmode.app.shell

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import android.util.Base64
import androidx.core.content.edit
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores the Shizuku start authorization encrypted with an Android Keystore AES key.
 *
 * The ciphertext is kept in private preferences; the encryption key never leaves Android Keystore.
 * All instances share one lock because callers may create short-lived store instances.
 */
class ShizukuAutoStartStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(value: String) = synchronized(STORE_LOCK) {
        val normalized = value.trim()
        if (normalized.isEmpty()) {
            clearLocked()
            return@synchronized
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(normalized.toByteArray(Charsets.UTF_8))
        prefs.edit {
            putString(KEY_CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            putString(KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
        }
    }

    fun read(): String? = synchronized(STORE_LOCK) {
        val encoded = prefs.getString(KEY_CIPHERTEXT, null) ?: return@synchronized null
        val encodedIv = prefs.getString(KEY_IV, null) ?: run {
            clearLocked()
            return@synchronized null
        }

        try {
            val iv = Base64.decode(encodedIv, Base64.NO_WRAP)
            val ciphertext = Base64.decode(encoded, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8).takeIf { it.isNotBlank() }
                ?: run {
                    clearLocked()
                    null
                }
        } catch (_: Exception) {
            // A missing/invalid Keystore key or corrupted ciphertext cannot be recovered.
            // Remove the unusable entry so the UI can ask the user to configure it again.
            clearLocked()
            null
        }
    }

    /** Removes both the saved authorization and its device-bound encryption key. */
    fun clear() = synchronized(STORE_LOCK) {
        clearLocked()
    }

    private fun clearLocked() {
        prefs.edit { remove(KEY_CIPHERTEXT).remove(KEY_IV) }
        runCatching {
            KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }.deleteEntry(KEY_ALIAS)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                return generateKey(strongBoxBacked = true)
            } catch (_: StrongBoxUnavailableException) {
                // StrongBox is optional; use the regular Android Keystore when unavailable.
                keyStore.deleteEntry(KEY_ALIAS)
            } catch (_: ProviderException) {
                // Some vendor providers report unsupported StrongBox configurations this way.
                keyStore.deleteEntry(KEY_ALIAS)
            }
        }

        return generateKey(strongBoxBacked = false)
    }

    private fun generateKey(strongBoxBacked: Boolean): SecretKey {
        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(KEY_SIZE_BITS)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)

        if (strongBoxBacked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) builder.setIsStrongBoxBacked(true)

        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE).run {
            init(builder.build())
            generateKey()
        }
    }

    private companion object {
        val STORE_LOCK = Any()

        const val PREFS = "shizuku_auto_start"
        const val KEY_ALIAS = "ghostmode_shizuku_auth"
        const val KEY_CIPHERTEXT = "auth_ciphertext"
        const val KEY_IV = "auth_iv"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val KEY_SIZE_BITS = 256
        const val GCM_TAG_LENGTH_BITS = 128
    }
}
