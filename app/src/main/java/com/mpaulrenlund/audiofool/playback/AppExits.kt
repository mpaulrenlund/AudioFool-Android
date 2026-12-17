package com.mpaulrenlund.audiofool.playback

import android.app.ActivityManager
import android.content.Context
import com.mpaulrenlund.audiofool.core.playback.PauseLog

/**
 * How Android says the app ended, the last few times, for Statistics > Debug (0.33.3): closed
 * for memory, crashed, swiped away. Music that stops because the app did leaves no pause of its
 * own behind. Android keeps the record, with the few bytes the player last gave it
 * ([summary], `setProcessStateSummary`): whether it was playing.
 */
object AppExits {
    private const val SHOWN = 10
    private const val PLAYING = "playing"
    private const val PAUSED = "paused"

    fun summary(playing: Boolean): ByteArray = (if (playing) PLAYING else PAUSED).toByteArray()

    /** A line each, newest first. Asks the system: off the main thread. */
    fun read(context: Context): List<String> = runCatching {
        context.getSystemService(ActivityManager::class.java)
            .getHistoricalProcessExitReasons(context.packageName, 0, SHOWN)
            .sortedByDescending { it.timestamp }
            .map { exit ->
                val playing = when (exit.processStateSummary?.let { String(it) }) {
                    PLAYING -> true
                    PAUSED -> false
                    else -> null
                }
                "${PauseLog.time(exit.timestamp)} · ${PauseLog.exit(exit.reason, exit.description, playing)}"
            }
    }.getOrDefault(emptyList())
}
