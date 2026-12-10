package com.mpaulrenlund.audiofool.core.youtube

import com.mpaulrenlund.audiofool.core.net.HttpAnswer
import com.mpaulrenlund.audiofool.core.net.NetworkError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.concurrent.ConcurrentHashMap

/** One GET with the key in its header; swapped out in tests. Throws [IOException] when YouTube can't be reached. */
fun interface YouTubeTransport {
    fun get(url: String, key: String): HttpAnswer
}

/**
 * Reads a video's comments from the YouTube Data API v3 (`commentThreads`), with the
 * user's own key. The key goes in the `X-Goog-Api-Key` header, never in the address,
 * so no address AudioFool logs carries it. Each request costs 1 of the key's 10,000
 * free units a day. The phone's own (2026-12-09).
 */
class YouTubeClient(private val transport: YouTubeTransport = HttpTransport) {
    /**
     * The video's top comments in YouTube's "Top comments" order ([YouTubeTop.ASKED] of
     * them, the most one request gives), as plain text.
     */
    suspend fun topComments(videoId: String, key: String): List<YouTubeComment> =
        get("commentThreads?part=snippet&videoId=$videoId&order=relevance&maxResults=${YouTubeTop.ASKED}&textFormat=plainText", key, YouTubeJson::comments)

    /** Asks YouTube something that costs 1 unit and needs no video, to learn whether [key] works: Settings' check. */
    suspend fun checkKey(key: String) {
        get("i18nLanguages?part=snippet&hl=en", key) { }
    }

    private suspend fun <T> get(path: String, key: String, read: (JsonObject) -> T): T = withContext(Dispatchers.IO) {
        val answer = try {
            transport.get(BASE_URL + path, key)
        } catch (e: IOException) {
            throw YouTubeException(NetworkError.sentence("YouTube", e))
        }

        val doc = try {
            json.parseToJsonElement(answer.body) as? JsonObject
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        } ?: throw YouTubeException("YouTube answered HTTP ${answer.status} without a page AudioFool can read.")

        if (answer.status !in 200..299) throw YouTubeJson.error(answer.status, doc)
        read(doc)
    }

    /** The real one: java.net, 20 seconds to connect and to answer. */
    object HttpTransport : YouTubeTransport {
        override fun get(url: String, key: String): HttpAnswer {
            val connection = URI(url).toURL().openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 20_000
                connection.readTimeout = 20_000
                connection.setRequestProperty("X-Goog-Api-Key", key)
                connection.setRequestProperty("Accept", "application/json")

                val status = connection.responseCode
                val stream = if (status >= 400) connection.errorStream else connection.inputStream
                val body = stream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
                return HttpAnswer(status, body)
            } finally {
                connection.disconnect()
            }
        }
    }

    companion object {
        const val BASE_URL = "https://www.googleapis.com/youtube/v3/"

        private val json = Json { ignoreUnknownKeys = true }
    }
}

/**
 * Reads the YouTube Data API's answers. A comment missing its text is skipped; any
 * other field missing is left empty, as Genius's are.
 */
object YouTubeJson {
    /** The top-level comments of a `commentThreads` answer, in YouTube's order. */
    fun comments(doc: JsonElement): List<YouTubeComment> {
        val items = (doc as? JsonObject)?.get("items") as? JsonArray ?: return emptyList()
        return items.mapNotNull { item ->
            val s = (((item as? JsonObject)?.get("snippet") as? JsonObject)?.get("topLevelComment") as? JsonObject)
                ?.get("snippet") as? JsonObject ?: return@mapNotNull null
            val body = (text(s, "textDisplay") ?: text(s, "textOriginal"))?.let(::plain) ?: return@mapNotNull null
            val posted = text(s, "publishedAt")?.let {
                try {
                    Instant.parse(it)
                } catch (e: DateTimeParseException) {
                    null
                }
            }
            val likes = (s["likeCount"] as? JsonPrimitive)?.takeIf { !it.isString }?.longOrNull ?: 0
            YouTubeComment(text(s, "authorDisplayName") ?: "Anonymous", posted, likes, body)
        }
    }

    /**
     * A failed answer in words. Google names the cause twice: the old `errors[].reason`
     * ("commentsDisabled", "quotaExceeded") and the newer `details[].reason`
     * ("API_KEY_INVALID", "SERVICE_DISABLED"); both are read.
     */
    fun error(status: Int, doc: JsonObject): YouTubeException {
        val error = doc["error"] as? JsonObject
        val reasons = buildSet {
            for (list in listOf("errors", "details")) {
                (error?.get(list) as? JsonArray)?.forEach { e -> (e as? JsonObject)?.let { text(it, "reason") }?.let(::add) }
            }
        }
        val message = error?.let { text(it, "message") }
        fun has(vararg names: String) = names.any { it in reasons }

        return when {
            has("API_KEY_INVALID", "keyInvalid", "keyExpired", "API_KEY_EXPIRED") ->
                YouTubeException("YouTube didn't accept the key.", YouTubeException.Problem.Key)
            has("SERVICE_DISABLED", "accessNotConfigured") ->
                YouTubeException("The YouTube Data API isn't turned on for the key's Google Cloud project.", YouTubeException.Problem.Key)
            has("API_KEY_SERVICE_BLOCKED", "API_KEY_ANDROID_APP_BLOCKED", "API_KEY_HTTP_REFERRER_BLOCKED", "API_KEY_IP_ADDRESS_BLOCKED", "ipRefererBlocked") ->
                YouTubeException("The key isn't allowed to use the YouTube Data API.", YouTubeException.Problem.Key)
            has("commentsDisabled") ->
                YouTubeException("Comments are turned off on this video.", YouTubeException.Problem.CommentsOff)
            has("videoNotFound") ->
                YouTubeException("YouTube has no video at Genius's link.", YouTubeException.Problem.NoVideo)
            has("quotaExceeded", "dailyLimitExceeded", "RATE_LIMIT_EXCEEDED", "rateLimitExceeded") ->
                YouTubeException("The key's YouTube requests for today are used up.", YouTubeException.Problem.Quota)
            !message.isNullOrEmpty() -> YouTubeException("YouTube answered HTTP $status: ${message.trimEnd('.')}")
            else -> YouTubeException("YouTube answered HTTP $status.")
        }
    }

    /**
     * Plain text as asked for (`textFormat=plainText`), with the few HTML entities
     * YouTube has been seen to leave in it anyway (`&#39;`, `&amp;`) turned back into
     * characters.
     */
    fun plain(text: String): String? =
        ENTITY.replace(text) { m ->
            val name = m.groupValues[1]
            when {
                name.startsWith("#x") || name.startsWith("#X") -> name.substring(2).toIntOrNull(16)?.let(::codePoint)
                name.startsWith("#") -> name.substring(1).toIntOrNull()?.let(::codePoint)
                else -> NAMED[name]
            } ?: m.value
        }.trim().ifEmpty { null }

    private val ENTITY = Regex("&(#[0-9]{1,7}|#[xX][0-9a-fA-F]{1,6}|amp|lt|gt|quot|apos);")
    private val NAMED = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "apos" to "'")

    private fun codePoint(n: Int): String? = if (Character.isValidCodePoint(n)) String(Character.toChars(n)) else null

    private fun text(o: JsonObject, property: String): String? =
        (o[property] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim()?.ifEmpty { null }
}

/**
 * A video's most-liked comments, kept for the run by video, so opening the same song
 * again asks YouTube nothing. Nothing is saved to disk, and a failure is never kept.
 */
class YouTubeLookup(val client: YouTubeClient) {
    private val tops = ConcurrentHashMap<String, List<YouTubeComment>>()

    /** The [YouTubeTop.SHOWN] most-liked of the video's top comments. */
    suspend fun mostLiked(videoId: String, key: String): List<YouTubeComment> {
        tops[videoId]?.let { return it }
        val top = YouTubeTop.mostLiked(client.topComments(videoId, key))
        tops[videoId] = top
        return top
    }
}
