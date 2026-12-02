package com.mpaulrenlund.audiofool.history

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Where Listening History syncs (2026-12-02): the GitHub repository ("owner/name") and
 * the fine-grained token for it, entered on each phone. The token is stored encrypted:
 * AES-GCM with a key that lives in the Android Keystore and never leaves it, saved as
 * the IV and the ciphertext in Base64, in SharedPreferences `history` (as Last.fm's
 * session was). The desktop keeps them in its settings, the token under Windows' DPAPI.
 *
 * A token that can't be decrypted (the Keystore key gone, as after a restore onto
 * another phone) reads as missing, so Settings asks for it again. The token is never
 * logged or shown: this repo and its builds are public.
 */
class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** The repository, and the token when one is saved and readable. */
    class Saved(val repo: String, val token: String?)

    fun read(): Saved? {
        val repo = prefs.getString(KEY_REPO, null)?.takeIf { it.isNotBlank() } ?: return null
        return Saved(repo, prefs.getString(KEY_TOKEN, null)?.let(::decrypt))
    }

    fun save(repo: String, token: String) {
        prefs.edit().putString(KEY_REPO, repo).putString(KEY_TOKEN, encrypt(token)).apply()
    }

    /** Stop Syncing: the token goes; the repository's name stays to fill the field next time (as the desktop's). */
    fun forgetToken() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }

    private fun encrypt(text: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val sealed = cipher.iv + cipher.doFinal(text.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(sealed, Base64.NO_WRAP)
    }

    private fun decrypt(stored: String): String? = try {
        val sealed = Base64.decode(stored, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, sealed, 0, IV_BYTES))
        cipher.doFinal(sealed, IV_BYTES, sealed.size - IV_BYTES).toString(Charsets.UTF_8)
    } catch (e: GeneralSecurityException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val FILE = "history"
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "audiofool.history"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BITS = 128
        const val KEY_REPO = "repo"
        const val KEY_TOKEN = "token"
    }
}
