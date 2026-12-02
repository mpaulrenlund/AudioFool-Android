package com.mpaulrenlund.audiofool.history

import android.util.Log
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mpaulrenlund.audiofool.core.history.GitHubContents
import com.mpaulrenlund.audiofool.core.history.GitHubException
import com.mpaulrenlund.audiofool.core.history.ListenLog
import com.mpaulrenlund.audiofool.core.history.ListenRecorder
import com.mpaulrenlund.audiofool.core.history.ListenSync
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.playback.PlayWatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * AudioFool's own listening record (2026-12-02, replacing Last.fm): every listen this
 * phone plays, saved as device [DEVICE] in month files in `no_backup/listens/`, and,
 * once a GitHub repository and token are set, synced with the desktop's through it
 * (the desktop's `docs/listening-history.md` is the contract both follow).
 *
 * Recording: a [PlayWatcher] feeding the Core's [ListenRecorder]. A listen in progress
 * is saved after every 30 s heard, since Android can end the app without warning.
 *
 * Syncing, in the background on the IO dispatcher, never on the main thread: at start,
 * after a play when the last sync is [SYNC_EVERY_MS] old, when playback stops, when the
 * app goes out of sight (Android has no "close"), and when Listening History opens. A
 * failed sync is logged (`history: sync failed: …`, never the token) and retried by the
 * next. The desktop's `MainViewModel.History.cs`.
 *
 * Playback calls come on the main thread.
 */
@Stable
class Listens(noBackup: File, private val store: HistoryStore, private val scope: CoroutineScope) : PlayWatcher {
    val log: ListenLog = ListenLog.open(File(noBackup, FOLDER).path)
    private val statePath = File(noBackup, STATE_FILE).path

    private val recorder = ListenRecorder(log, DEVICE, background = { save -> scope.launch(Dispatchers.IO) { save() } }).also {
        it.onPlayRecorded = { onPlayRecorded() }
    }

    /** Where the sync stands, for Settings and Listening History. */
    class SyncStatus(
        /** A repository and a token are saved: the phone syncs. */
        val setUp: Boolean = false,
        /** The repository saved, if any, to fill Settings' field. */
        val repo: String? = null,
        val syncing: Boolean = false,
        /** When the last sync that worked ended, this run. */
        val syncedAtMs: Long? = null,
        /** The last sync's failure, in plain words; null when it worked. */
        val error: String? = null,
        /** Set Up was tapped: Settings shows the repository and token fields. */
        val settingUp: Boolean = false,
        /** Save and Sync was tapped: the first sync with them is running. */
        val sending: Boolean = false,
        /** Why Save and Sync didn't work, over the fields. */
        val formError: String? = null,
    )

    var status: SyncStatus by mutableStateOf(SyncStatus())
        private set

    /** Goes up when the record changes (a listen saved, the files read, a sync brought listens): the screen adds up again. */
    var changes: Int by mutableIntStateOf(0)
        private set

    @Volatile
    private var sync: ListenSync? = null
    @Volatile
    private var syncJob: Job? = null
    private var syncStartedAtMs = 0L

    init {
        log.onChanged = { scope.launch(Dispatchers.Main) { changes++ } }
        scope.launch(Dispatchers.IO) {
            log.readSaved(System.currentTimeMillis())
            if (log.hasUnsaved) trySave()
            configure(store.read())
            withContext(Dispatchers.Main) { syncNow() }
        }
    }

    // ---- playback (PlayWatcher) ----

    override fun started(track: Track) = recorder.trackStarted(track, track.durationMs)

    override fun position(track: Track, positionMs: Long) = recorder.advance(positionMs, track)

    override fun stopped() {
        recorder.stopped()
        syncNow()
    }

    override fun retagged(track: Track) = recorder.trackRetagged(track)

    /** The app went out of sight, and Android may end it: the listen so far is saved, and a sync started. */
    fun wentOutOfSight() {
        recorder.flush()
        syncNow()
    }

    // ---- the sync ----

    /** Set Up (Settings): the repository and token fields. Main thread, as the rest of Settings' calls. */
    fun startSettingUp() {
        status = copy(settingUp = true, formError = null)
    }

    fun cancelSettingUp() {
        status = copy(settingUp = false, formError = null)
    }

    /**
     * Save and Sync: saves the repository and token, as the desktop's window does, and
     * syncs with them. The fields close once the sync worked; otherwise they stay, with
     * the problem in plain words over them.
     */
    fun saveAndSync(repoInput: String, token: String) {
        val repo = GitHubContents.repoFromInput(repoInput)
        val trimmed = token.trim()
        when {
            repo == null -> status = copy(formError = "That isn't a repository. Type it as owner/name, or paste its address from GitHub.")
            trimmed.isEmpty() -> status = copy(formError = "Paste the token GitHub gave you.")
            else -> {
                status = copy(sending = true, formError = null)
                scope.launch(Dispatchers.Main) {
                    withContext(Dispatchers.IO) {
                        syncJob?.join()
                        store.save(repo, trimmed)
                        configure(store.read(), keepForm = true)
                    }
                    syncNow()?.join()
                    val error = status.error
                    status = copy(sending = false, settingUp = error != null, formError = error)
                }
            }
        }
    }

    /** Stop Syncing: the token is forgotten on this phone; the repository and its listens stay as they are. */
    fun stopSyncing() {
        scope.launch(Dispatchers.IO) {
            syncJob?.join()
            store.forgetToken()
            configure(store.read())
        }
    }

    /** Starts a sync in the background, or returns the one running; null when not set up. Main thread. */
    fun syncNow(): Job? {
        val sync = this.sync ?: return null
        syncJob?.takeIf { it.isActive }?.let { return it }

        syncStartedAtMs = System.currentTimeMillis()
        status = copy(syncing = true)
        val job = scope.launch(Dispatchers.IO) {
            val outcome: Result<Long> = try {
                Result.success(sync.sync(System.currentTimeMillis()).atMs)
            } catch (e: GitHubException) {
                Result.failure(e)
            } catch (e: IOException) {
                Result.failure(e)
            }
            outcome.exceptionOrNull()?.let { Log.w(TAG, "history: sync failed: ${it.message}") }
            withContext(Dispatchers.Main) {
                status = outcome.fold(
                    onSuccess = { copy(syncing = false, syncedAtMs = it, error = null) },
                    onFailure = { copy(syncing = false, error = it.message ?: "The sync failed.") },
                )
            }
        }
        syncJob = job
        return job
    }

    private fun onPlayRecorded() {
        if (System.currentTimeMillis() - syncStartedAtMs >= SYNC_EVERY_MS) syncNow()
    }

    /** Picks up the repository and token saved. IO dispatcher. */
    private suspend fun configure(saved: HistoryStore.Saved?, keepForm: Boolean = false) {
        val token = saved?.token
        sync = if (saved != null && token != null && GitHubContents.isRepoName(saved.repo)) {
            ListenSync(log, GitHubContents(saved.repo, token), statePath)
        } else {
            null
        }
        withContext(Dispatchers.Main) {
            val form = status.takeIf { keepForm }
            status = SyncStatus(
                setUp = sync != null,
                repo = saved?.repo,
                settingUp = form?.settingUp ?: false,
                sending = form?.sending ?: false,
            )
        }
    }

    private fun trySave() {
        try {
            log.save()
        } catch (e: IOException) {
            // The next save tries again.
        }
    }

    private fun copy(
        syncing: Boolean = status.syncing,
        syncedAtMs: Long? = status.syncedAtMs,
        error: String? = status.error,
        settingUp: Boolean = status.settingUp,
        sending: Boolean = status.sending,
        formError: String? = status.formError,
    ) = SyncStatus(status.setUp, status.repo, syncing, syncedAtMs, error, settingUp, sending, formError)

    companion object {
        /**
         * This app's name in the record: both phones (the S24 and the M21) write as
         * "phone" (the plan's recommendation; the user's call is still to come).
         */
        const val DEVICE = "phone"

        /** In `no_backup`: the month files, the same names as in the repository. */
        const val FOLDER = "listens"

        /** In `no_backup`: what the last sync saw, per file. */
        const val STATE_FILE = "listens-sync.json"

        const val SYNC_EVERY_MS = 5 * 60_000L

        private const val TAG = "AudioFoolHistory"
    }
}
