package com.mpaulrenlund.audiofool.core.youtube

import java.time.Instant

// The comments on a song's YouTube video, under the Genius screen's page (spec 5.2,
// 2026-12-09, the user's request: "the top 20 highest rated Youtube comments from the
// official video of the song"). The phone's own: the desktop has no YouTube. The video
// is the one Genius links for the song; the comments come from the YouTube Data API v3
// with the user's own key, typed in Settings on each phone and never in an APK.

/** YouTube couldn't be asked, or answered with something other than comments. */
class YouTubeException(message: String, val problem: Problem = Problem.Other) : Exception(message) {
    /** What went wrong, where the screen says it differently. */
    enum class Problem {
        /** The key is wrong, or can't use the YouTube Data API: Settings is where to fix it. */
        Key,

        /** The video's comments are turned off: nothing to try again. */
        CommentsOff,

        /** YouTube has no video at Genius's link (taken down, made private). */
        NoVideo,

        /** The key's free requests for the day are used up. */
        Quota,

        /** Anything else: no network, an answer AudioFool can't read; worth trying again. */
        Other,
    }
}

/** One top-level comment: who, when, how many likes, and its text. Replies aren't read. */
data class YouTubeComment(val author: String, val posted: Instant?, val likes: Long, val body: String)

object YouTubeVideo {
    private val ID = Regex("^[A-Za-z0-9_-]{11}$")
    private val HOSTS = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com", "youtu.be", "www.youtu.be")

    /**
     * The video's id in a YouTube address: `watch?v=`, `youtu.be/`, `/embed/`,
     * `/shorts/`, `/live/` or `/v/`; null for anything else (another site, a channel,
     * a playlist).
     */
    fun idOf(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val uri = try {
            java.net.URI(url.trim())
        } catch (e: java.net.URISyntaxException) {
            return null
        }
        val host = uri.host?.lowercase() ?: return null
        if (host !in HOSTS) return null
        val path = uri.rawPath.orEmpty().trim('/').split('/')

        val id = when {
            host.endsWith("youtu.be") -> path.firstOrNull()
            path.firstOrNull() == "watch" -> uri.rawQuery?.split('&')?.firstOrNull { it.startsWith("v=") }?.substring(2)
            path.size >= 2 && path[0] in setOf("embed", "shorts", "live", "v") -> path[1]
            else -> null
        }
        return id?.takeIf { ID.matches(it) }
    }

    fun watchUrl(id: String): String = "https://www.youtube.com/watch?v=$id"
}

object YouTubeKey {
    private val SHAPE = Regex("^AIza[A-Za-z0-9_-]{35}$")

    /**
     * Whether [key] has the shape of a Google API key: "AIza" and 35 more letters,
     * digits, "-" or "_". Settings checks a pasted key by its shape before asking
     * YouTube, so a placeholder or a stray character is caught at once.
     */
    fun looksRight(key: String): Boolean = SHAPE.matches(key)
}

/** Which comments the screen shows. */
object YouTubeTop {
    /** How many comments are shown: the user's "top 20". */
    const val SHOWN = 20

    /** How many YouTube is asked for, in its "Top comments" order, to pick the most-liked from: one request's most. */
    const val ASKED = 100

    /**
     * The [count] most-liked of [comments] (YouTube's top 100), most likes first. YouTube
     * can't sort by likes itself; on a tie, YouTube's own order stands (the user's pick,
     * 2026-12-09, over YouTube's top 20 as they come).
     */
    fun mostLiked(comments: List<YouTubeComment>, count: Int = SHOWN): List<YouTubeComment> =
        comments.sortedByDescending { it.likes }.take(count)
}
