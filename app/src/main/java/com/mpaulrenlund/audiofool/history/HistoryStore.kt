package com.mpaulrenlund.audiofool.history

import android.content.Context
import com.mpaulrenlund.audiofool.storage.KeystoreSecret

/**
 * Where Listening History syncs (2026-12-02): the GitHub repository ("owner/name") and
 * the fine-grained token for it, entered on each phone. The token is stored encrypted
 * ([KeystoreSecret]: AES-GCM with a key that lives in the Android Keystore and never
 * leaves it), in SharedPreferences `history` (as Last.fm's session was). The desktop keeps them in its settings, the token under Windows' DPAPI.
 *
 * A token that can't be decrypted (the Keystore key gone, as after a restore onto
 * another phone) reads as missing, so Settings asks for it again. The token is never
 * logged or shown: this repo and its builds are public.
 */
class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val secret = KeystoreSecret(ALIAS)

    /** The repository, and the token when one is saved and readable. */
    class Saved(val repo: String, val token: String?)

    fun read(): Saved? {
        val repo = prefs.getString(KEY_REPO, null)?.takeIf { it.isNotBlank() } ?: return null
        return Saved(repo, prefs.getString(KEY_TOKEN, null)?.let(secret::open))
    }

    fun save(repo: String, token: String) {
        prefs.edit().putString(KEY_REPO, repo).putString(KEY_TOKEN, secret.seal(token)).apply()
    }

    /** Stop Syncing: the token goes; the repository's name stays to fill the field next time (as the desktop's). */
    fun forgetToken() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }

    private companion object {
        const val FILE = "history"
        const val ALIAS = "audiofool.history"
        const val KEY_REPO = "repo"
        const val KEY_TOKEN = "token"
    }
}
