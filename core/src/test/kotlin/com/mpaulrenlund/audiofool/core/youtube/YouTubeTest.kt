package com.mpaulrenlund.audiofool.core.youtube

import com.mpaulrenlund.audiofool.core.net.HttpAnswer
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Test
import java.io.IOException
import java.net.UnknownHostException
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// The YouTube comments under the Genius screen's page (spec 5.2, 2026-12-09): the
// phone's own, with no desktop tests to port. The answers below are made up in the
// YouTube Data API's shape (its error shape as YouTube sent it for a made-up key,
// 2026-12-09); no one's comments are copied.

class YouTubeTest {
    private fun json(text: String): JsonObject = Json.parseToJsonElement(text) as JsonObject

    // --------------------------------------------------------- the video

    @Test
    fun `idOf reads the video from every kind of YouTube address`() {
        val cases = listOf(
            "https://www.youtube.com/watch?v=1uYWYWPc9HU" to "1uYWYWPc9HU",
            "http://www.youtube.com/watch?v=1uYWYWPc9HU" to "1uYWYWPc9HU",
            "https://www.youtube.com/watch?feature=share&v=Z-48u_uWMHY&t=10s" to "Z-48u_uWMHY",
            "https://m.youtube.com/watch?v=1uYWYWPc9HU" to "1uYWYWPc9HU",
            "https://music.youtube.com/watch?v=1uYWYWPc9HU" to "1uYWYWPc9HU",
            "https://youtu.be/1uYWYWPc9HU" to "1uYWYWPc9HU",
            "https://youtu.be/1uYWYWPc9HU?t=42" to "1uYWYWPc9HU",
            "https://www.youtube.com/embed/1uYWYWPc9HU" to "1uYWYWPc9HU",
            "https://www.youtube.com/shorts/1uYWYWPc9HU" to "1uYWYWPc9HU",
            "https://www.youtube.com/live/1uYWYWPc9HU" to "1uYWYWPc9HU",
            " https://www.youtube.com/watch?v=1uYWYWPc9HU " to "1uYWYWPc9HU",
        )
        for ((url, id) in cases) assertEquals(id, YouTubeVideo.idOf(url), url)
    }

    @Test
    fun `idOf finds nothing in other addresses`() {
        val cases = listOf(
            null, "", "not a link", "https://vimeo.com/12345678901",
            "https://www.youtube.com/watch?v=short", "https://www.youtube.com/channel/UC1234567890",
            "https://www.youtube.com/playlist?list=PL1234567890", "https://notyoutube.com/watch?v=1uYWYWPc9HU",
        )
        for (url in cases) assertNull(YouTubeVideo.idOf(url), url.toString())
    }

    @Test
    fun `a key is checked by its shape`() {
        assertTrue(YouTubeKey.looksRight("AIza" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6-_q"))
        assertFalse(YouTubeKey.looksRight("AIza" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6-_"), "one short")
        assertFalse(YouTubeKey.looksRight("BIza" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6-_q"), "not AIza")
        assertFalse(YouTubeKey.looksRight("<AIza" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6-_q>"), "a placeholder's brackets kept")
        assertFalse(YouTubeKey.looksRight(""))
    }

    // --------------------------------------------------------- picking

    private fun comment(author: String, likes: Long) = YouTubeComment(author, null, likes, "text")

    @Test
    fun `mostLiked takes the most-liked, ties in YouTube's order`() {
        val top = listOf(comment("a", 5), comment("b", 900), comment("c", 5), comment("d", 12), comment("e", 0))

        assertEquals(listOf("b", "d", "a", "c", "e"), YouTubeTop.mostLiked(top).map { it.author })
        assertEquals(listOf("b", "d"), YouTubeTop.mostLiked(top, 2).map { it.author })
    }

    @Test
    fun `mostLiked keeps twenty of a hundred`() {
        val top = (1..100).map { comment("c$it", (it * 37 % 101).toLong()) }

        val shown = YouTubeTop.mostLiked(top)
        assertEquals(YouTubeTop.SHOWN, shown.size)
        assertEquals(top.sortedByDescending { it.likes }.take(20), shown)
    }

    // --------------------------------------------------------- reading

    private val threads = """
        {"kind":"youtube#commentThreadListResponse","items":[
          {"snippet":{"topLevelComment":{"snippet":{"authorDisplayName":"@first","textDisplay":"Best song ever.\nSecond line.",
            "textOriginal":"Best song ever.\nSecond line.","likeCount":41203,"publishedAt":"2017-03-07T12:00:00Z"}},"totalReplyCount":12}},
          {"snippet":{"topLevelComment":{"snippet":{"authorDisplayName":"@second","textDisplay":"It&#39;s the bass at 2:41 &amp; the drums",
            "likeCount":7,"publishedAt":"not a date"}}}},
          {"snippet":{"topLevelComment":{"snippet":{"textDisplay":"  "}}}},
          {"snippet":{"topLevelComment":{"snippet":{"textOriginal":"Only the original."}}}},
          {"snippet":{}}
        ]}
    """

    @Test
    fun `comments read author, date, likes and plain text`() {
        val comments = YouTubeJson.comments(json(threads))

        assertEquals(3, comments.size)
        assertEquals(YouTubeComment("@first", Instant.parse("2017-03-07T12:00:00Z"), 41203, "Best song ever.\nSecond line."), comments[0])
        assertEquals(YouTubeComment("@second", null, 7, "It's the bass at 2:41 & the drums"), comments[1])
        assertEquals(YouTubeComment("Anonymous", null, 0, "Only the original."), comments[2])
    }

    @Test
    fun `plain turns entities back into characters and leaves the rest`() {
        assertEquals("a & b < c > d \" e ' f ' g é", YouTubeJson.plain("a &amp; b &lt; c &gt; d &quot; e &#39; f &apos; g &#xE9;"))
        assertEquals("&nbsp; and &#99999999; stay", YouTubeJson.plain("&nbsp; and &#99999999; stay"))
        assertNull(YouTubeJson.plain("   "))
    }

    private fun failure(status: Int, vararg reasons: String, message: String = "Something.") = json(
        """{"error":{"code":$status,"message":"$message","errors":[${reasons.filter { it[0].isLowerCase() }.joinToString(",") { """{"reason":"$it"}""" }}],
            "details":[${reasons.filter { it[0].isUpperCase() }.joinToString(",") { """{"@type":"type.googleapis.com/google.rpc.ErrorInfo","reason":"$it"}""" }}]}}""",
    )

    @Test
    fun `errors say what went wrong in words`() {
        val cases = listOf(
            Triple(400, failure(400, "badRequest", "API_KEY_INVALID"), YouTubeException.Problem.Key to "YouTube didn't accept the key."),
            Triple(403, failure(403, "accessNotConfigured", "SERVICE_DISABLED"),
                YouTubeException.Problem.Key to "The YouTube Data API isn't turned on for the key's Google Cloud project."),
            Triple(403, failure(403, "forbidden", "API_KEY_SERVICE_BLOCKED"),
                YouTubeException.Problem.Key to "The key isn't allowed to use the YouTube Data API."),
            Triple(403, failure(403, "commentsDisabled"), YouTubeException.Problem.CommentsOff to "Comments are turned off on this video."),
            Triple(404, failure(404, "videoNotFound"), YouTubeException.Problem.NoVideo to "YouTube has no video at Genius's link."),
            Triple(403, failure(403, "quotaExceeded"), YouTubeException.Problem.Quota to "The key's YouTube requests for today are used up."),
            Triple(500, failure(500, "backendError", message = "Backend Error."), YouTubeException.Problem.Other to "YouTube answered HTTP 500: Backend Error"),
            Triple(503, json("{}"), YouTubeException.Problem.Other to "YouTube answered HTTP 503."),
        )
        for ((status, doc, expected) in cases) {
            val e = YouTubeJson.error(status, doc)
            assertEquals(expected.first, e.problem, doc.toString())
            assertEquals(expected.second, e.message, doc.toString())
        }
    }

    // --------------------------------------------------------- the client

    /** YouTube made up: [answer] for each address, with the key it was sent. */
    private class FakeYouTube(var offline: Boolean = false, val answer: (String) -> HttpAnswer) : YouTubeTransport {
        val asked = ArrayList<Pair<String, String>>()

        override fun get(url: String, key: String): HttpAnswer {
            asked.add(url to key)
            if (offline) throw UnknownHostException("Unable to resolve host \"www.googleapis.com\"")
            return answer(url)
        }
    }

    private val key = "AIza" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6-_q"

    @Test
    fun `client asks for a hundred top comments in plain text, the key in the header only`() = runBlocking {
        val fake = FakeYouTube { HttpAnswer(200, threads) }

        val comments = YouTubeClient(fake).topComments("1uYWYWPc9HU", key)

        assertEquals(3, comments.size)
        val (url, sentKey) = fake.asked.single()
        assertEquals(
            "https://www.googleapis.com/youtube/v3/commentThreads?part=snippet&videoId=1uYWYWPc9HU&order=relevance&maxResults=100&textFormat=plainText",
            url,
        )
        assertEquals(key, sentKey)
        assertFalse(key in url)
    }

    @Test
    fun `client turns failures into a YouTubeException`() = runBlocking {
        val blocked = assertFailsWith<YouTubeException> { YouTubeClient(FakeYouTube { HttpAnswer(403, "<html>no</html>") }).topComments("1uYWYWPc9HU", key) }
        assertEquals("YouTube answered HTTP 403 without a page AudioFool can read.", blocked.message)

        val off = assertFailsWith<YouTubeException> {
            YouTubeClient(FakeYouTube { HttpAnswer(403, failure(403, "commentsDisabled").toString()) }).topComments("1uYWYWPc9HU", key)
        }
        assertEquals(YouTubeException.Problem.CommentsOff, off.problem)

        val offline = assertFailsWith<YouTubeException> { YouTubeClient(FakeYouTube(offline = true) { error("unreached") }).topComments("1uYWYWPc9HU", key) }
        assertEquals("No internet connection.", offline.message)
        assertEquals(YouTubeException.Problem.Other, offline.problem)
    }

    @Test
    fun `checkKey asks one cheap question with the key`() = runBlocking {
        val fake = FakeYouTube { HttpAnswer(200, """{"items":[]}""") }
        YouTubeClient(fake).checkKey(key)
        assertEquals("https://www.googleapis.com/youtube/v3/i18nLanguages?part=snippet&hl=en", fake.asked.single().first)

        val bad = assertFailsWith<YouTubeException> {
            YouTubeClient(FakeYouTube { HttpAnswer(400, failure(400, "badRequest", "API_KEY_INVALID").toString()) }).checkKey(key)
        }
        assertEquals(YouTubeException.Problem.Key, bad.problem)
    }

    // --------------------------------------------------------- the lookup

    @Test
    fun `lookup keeps the twenty most-liked for the run and never keeps a failure`() = runBlocking {
        var fail = true
        val many = """{"items":[${(1..30).joinToString(",") { """{"snippet":{"topLevelComment":{"snippet":{"authorDisplayName":"c$it","textDisplay":"t","likeCount":$it}}}}""" }}]}"""
        val fake = FakeYouTube { if (fail) throw IOException("reset") else HttpAnswer(200, many) }
        val lookup = YouTubeLookup(YouTubeClient(fake))

        assertFailsWith<YouTubeException> { lookup.mostLiked("1uYWYWPc9HU", key) }
        fail = false
        val top = lookup.mostLiked("1uYWYWPc9HU", key)
        assertEquals((30 downTo 11).map { "c$it" }, top.map { it.author })

        assertEquals(top, lookup.mostLiked("1uYWYWPc9HU", key))
        assertEquals(2, fake.asked.size)
    }
}
