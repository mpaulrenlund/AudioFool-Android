package com.mpaulrenlund.audiofool.cast

import android.content.Context
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider
import com.google.android.gms.cast.framework.media.CastMediaOptions

/**
 * Google Cast's options for Play On (2026-12-04), named in the manifest. Google's own Default
 * Media Receiver plays the songs (no receiver app of our own to register). The Cast library's
 * own notification and media session are off: the app's ([com.mpaulrenlund.audiofool.playback.SystemControls])
 * already show the song and work the device through [com.mpaulrenlund.audiofool.playback.Player].
 * A session is never resumed at the next start: the phone's song server is gone by then.
 */
class CastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions {
        val media = CastMediaOptions.Builder()
            .setNotificationOptions(null)
            .setMediaSessionEnabled(false)
            .build()
        return CastOptions.Builder()
            .setReceiverApplicationId(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID)
            .setCastMediaOptions(media)
            .setResumeSavedSession(false)
            .setStopReceiverApplicationWhenEndingSession(true)
            .setEnableReconnectionService(false)
            .build()
    }

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}
