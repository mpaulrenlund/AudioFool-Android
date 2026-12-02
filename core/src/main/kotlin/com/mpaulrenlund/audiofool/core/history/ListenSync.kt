package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.library.SafeFile
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** What one sync did. */
data class SyncResult(val downloaded: Int, val uploaded: Int, val atMs: Long)

/**
 * Keeps the local month files and the repository's `listens/` folder the same, so the
 * desktop and the phone each see the other's listens.
 *
 * Each file is compared by sha, so a sync with nothing new is one request. A file
 * changed on GitHub is downloaded and merged in ([ListenLog.merge]); a file with
 * listens GitHub lacks is uploaded, merged, over the version just read. Merging only
 * ever adds, so whichever device syncs first, nothing is lost; if both write one file
 * at once GitHub refuses the second write, and the next sync reads and merges again.
 *
 * The state file remembers, per file, the sha last seen on GitHub and the sha of the
 * local listens at that moment: a file whose local listens changed since is uploaded
 * even when GitHub's copy didn't change.
 *
 * Ported from the desktop's `AudioFool.Core/History/ListenSync.cs`. The state file is
 * this phone's own (`no_backup/listens-sync.json`), not shared with the desktop.
 */
class ListenSync(private val log: ListenLog, private val remote: GitHubContents, private val statePath: String) {
    private val running = Mutex()

    /** One sync at a time; a call while one runs waits for it. Throws [GitHubException], and [java.io.IOException] from the disk. */
    suspend fun sync(nowMs: Long): SyncResult = running.withLock {
        val state = loadState(nowMs)
        val remoteFiles = remote.list(REMOTE_FOLDER)
            .filter { ListenLog.isFileName(it.name) }
            .associate { it.name to it.sha }

        var downloaded = 0
        var uploaded = 0
        val names = (remoteFiles.keys + log.fileNames()).toSortedSet()

        for (name in names) {
            currentCoroutineContext().ensureActive()
            var remoteSha = remoteFiles[name]
            val known = state.files[name]
            var needsUpload = remoteSha == null

            if (remoteSha != null && remoteSha != known?.remote) {
                val bytes = remote.get("$REMOTE_FOLDER/$name")
                downloaded++

                val theirs = try {
                    ListenLog.parse(bytes)
                } catch (e: IllegalArgumentException) {
                    // Not ours to fix by hand: leave it, and don't write over it.
                    continue
                }

                needsUpload = log.merge(name, theirs).otherLacks
            }

            // One copy of the local listens for the upload and the state: a listen playback
            // adds meanwhile then reads as a change, and goes up with the next sync.
            val local = log.serialize(name)
            val localSha = GitHubContents.blobSha(local)
            if (known != null && remoteSha != null && remoteSha == known.remote) needsUpload = known.local != localSha

            if (needsUpload && name in log.fileNames()) {
                remoteSha = remote.put("$REMOTE_FOLDER/$name", local, remoteSha, "Listens: $name")
                uploaded++
            }

            state.files[name] = FileState(remoteSha, localSha)
        }

        log.save()
        saveState(state)
        SyncResult(downloaded, uploaded, nowMs)
    }

    private fun loadState(nowMs: Long): SyncState =
        SafeFile.read(statePath, nowMs) { json.decodeFromString(SyncState.serializer(), it.toString(Charsets.UTF_8)) }.first
            ?: SyncState()

    private fun saveState(state: SyncState) {
        val bytes = json.encodeToString(SyncState.serializer(), state).toByteArray(Charsets.UTF_8)
        SafeFile.write(statePath) { it.write(bytes) }
    }

    @Serializable
    private class SyncState(val files: MutableMap<String, FileState> = HashMap())

    @Serializable
    private class FileState(val remote: String? = null, val local: String = "")

    companion object {
        const val REMOTE_FOLDER = "listens"

        private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    }
}
