package com.mpaulrenlund.audiofool.youtube

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mpaulrenlund.audiofool.core.youtube.YouTubeClient
import com.mpaulrenlund.audiofool.core.youtube.YouTubeException
import com.mpaulrenlund.audiofool.core.youtube.YouTubeKey
import com.mpaulrenlund.audiofool.storage.KeystoreSecret
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Where the YouTube key is kept: SharedPreferences `youtube`, encrypted with the Keystore key `audiofool.youtube`. */
interface YouTubeKeyStore {
    fun read(): String?
    fun save(key: String)
    fun forget()
}

/** The real one. Never logs or shows the key: this repo and its builds are public. */
class YouTubeStore(context: Context) : YouTubeKeyStore {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val secret = KeystoreSecret(ALIAS)

    override fun read(): String? = prefs.getString(KEY, null)?.let(secret::open)

    override fun save(key: String) {
        prefs.edit().putString(KEY, secret.seal(key)).apply()
    }

    override fun forget() {
        prefs.edit().remove(KEY).apply()
    }

    private companion object {
        const val FILE = "youtube"
        const val ALIAS = "audiofool.youtube"
        const val KEY = "key"
    }
}

/**
 * Settings' YouTube panel (spec 4.5, 2026-12-09): the user's own YouTube Data API key,
 * which the Genius screen's YOUTUBE COMMENTS need (spec 5.2). Typed on each phone, never
 * in an APK (as Last.fm's key wasn't, since 2026-11-12), checked with YouTube before it
 * is kept, and kept encrypted. Read once when made: the app makes it in the background
 * at start. Main thread, as the rest of Settings' calls.
 */
@Stable
class YouTubeSetup(private val store: YouTubeKeyStore, private val client: YouTubeClient, private val scope: CoroutineScope) {
    class Status(
        /** A key is saved: the Genius screen asks YouTube for comments. */
        val setUp: Boolean = false,
        /** Set Up was tapped: Settings shows the key field. */
        val settingUp: Boolean = false,
        /** Save was tapped: YouTube is being asked whether the key works. */
        val checking: Boolean = false,
        /** Why Save didn't keep the key, over the field. */
        val formError: String? = null,
    )

    /** The key, for the Genius screen; null when none is saved (or it can't be opened). */
    @Volatile
    var key: String? = store.read()
        private set

    var status: Status by mutableStateOf(Status(setUp = key != null))
        private set

    fun startSettingUp() {
        status = Status(setUp = status.setUp, settingUp = true)
    }

    fun cancelSettingUp() {
        status = Status(setUp = status.setUp)
    }

    /**
     * Save: the key is checked by its shape, then with YouTube (one request), and kept
     * only once YouTube took it. A key whose day's requests are used up works, so it is
     * kept. Otherwise the field stays, with the problem over it.
     */
    fun save(input: String) {
        val typed = input.trim()
        when {
            typed.isEmpty() -> status = Status(status.setUp, settingUp = true, formError = PASTE_KEY)
            !YouTubeKey.looksRight(typed) -> status = Status(status.setUp, settingUp = true, formError = NOT_A_KEY)
            else -> {
                status = Status(status.setUp, settingUp = true, checking = true)
                scope.launch(Dispatchers.Main) {
                    val problem = try {
                        client.checkKey(typed)
                        null
                    } catch (e: YouTubeException) {
                        e.takeUnless { it.problem == YouTubeException.Problem.Quota }
                    }
                    status = if (problem == null) {
                        withContext(Dispatchers.IO) { store.save(typed) }
                        key = typed
                        Status(setUp = true)
                    } else {
                        val why = if (problem.problem == YouTubeException.Problem.Key) problem.message else "Couldn't check the key. ${problem.message}"
                        Status(status.setUp, settingUp = true, formError = why)
                    }
                }
            }
        }
    }

    /** Remove Key: forgotten on this phone. The Genius screen shows the hint again. */
    fun remove() {
        store.forget()
        key = null
        status = Status()
    }

    companion object {
        const val PASTE_KEY = "Paste the key Google Cloud gave you."
        const val NOT_A_KEY = "That isn't a YouTube key: a key starts with AIza and is 39 characters long."

        /** Google Cloud's pages: the YouTube Data API v3, to turn it on, and Credentials, to make a key. */
        const val API_URL = "https://console.cloud.google.com/apis/library/youtube.googleapis.com"
        const val NEW_KEY_URL = "https://console.cloud.google.com/apis/credentials"
    }
}
