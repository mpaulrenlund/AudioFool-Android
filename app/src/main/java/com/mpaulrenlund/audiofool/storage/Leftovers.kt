package com.mpaulrenlund.audiofool.storage

import android.content.Context
import com.mpaulrenlund.audiofool.core.library.SafeFile
import java.io.File
import java.security.KeyStore

/**
 * What older builds left on the phone that nothing reads any more, deleted at each start, off
 * the main thread. Each is a check that finds nothing once it has gone.
 *
 * - The 96-bar waveforms before 0.2.4 (`no_backup/waveforms`; the user's call then).
 * - Last.fm's (2026-12-10, the user's call; unread since the listening record replaced Last.fm
 *   on 2026-12-02): SharedPreferences `lastfm` (the key, the secret and the session, sealed),
 *   the Keystore key that sealed them (`audiofool.lastfm`), and the scrobbles waiting to be
 *   sent (`no_backup/scrobbles.json` and its `.bak`).
 */
object Leftovers {
    const val OLD_WAVEFORMS = "waveforms"
    const val LASTFM_PREFS = "lastfm"
    const val LASTFM_KEY = "audiofool.lastfm"
    const val SCROBBLES = "scrobbles.json"

    fun clear(context: Context) {
        val noBackup = context.noBackupFilesDir
        File(noBackup, OLD_WAVEFORMS).deleteRecursively()

        val scrobbles = File(noBackup, SCROBBLES).path
        File(scrobbles).delete()
        File(SafeFile.backupPathFor(scrobbles)).delete()

        // deleteSharedPreferences says true for a file that was never there too, so look first;
        // the Keystore key went with that file, so it is only looked for while the file is there.
        if (File(context.dataDir, "shared_prefs/$LASTFM_PREFS.xml").exists()) {
            context.deleteSharedPreferences(LASTFM_PREFS)
            try {
                KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry(LASTFM_KEY)
            } catch (e: Exception) {
                // No Keystore (a test) or no such key: nothing to delete.
            }
        }
    }
}
