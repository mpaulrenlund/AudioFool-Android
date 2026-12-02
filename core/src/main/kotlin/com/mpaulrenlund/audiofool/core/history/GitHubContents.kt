package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.net.NetworkError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Base64

/** A file in a repository folder, as GitHub lists it. */
data class RemoteFile(val name: String, val sha: String)

/** Why a GitHub call failed, worded for the user. [status] is the HTTP status, 0 when none came back. */
class GitHubException(val status: Int, message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** The token is wrong, expired, or can't see the repository. */
    val isAuthFailure: Boolean get() = status == 401 || status == 403

    /** Someone else changed the file since it was read: read it again and retry. */
    val isConflict: Boolean get() = status == 409 || status == 422
}

/** One request to GitHub. [authorization] is the whole header value; never log a request. */
class GitHubRequest(val method: String, val url: String, val accept: String, val authorization: String, val body: String?) {
    override fun toString() = "$method $url"
}

/** GitHub's answer: the status, the body's bytes, and the rate-limit header (null when absent). */
class GitHubAnswer(val status: Int, val body: ByteArray, val rateLimitRemaining: String? = null)

/** Sends one request; swapped out in tests. Throws [IOException] when GitHub can't be reached. */
fun interface GitHubTransport {
    fun send(request: GitHubRequest): GitHubAnswer
}

/**
 * The few calls of GitHub's contents API Listening History needs, on a private
 * repository of the user's, with a fine-grained token limited to that one repository
 * (Contents: read and write). List a folder, read a file, write one. Runs on the IO
 * dispatcher, through `java.net` as [com.mpaulrenlund.audiofool.core.updates.GitHubReleases]
 * does: no new dependency.
 *
 * The token is kept only in this object and sent only in the Authorization header:
 * the repo is public, so it is never logged, printed or put in an error.
 *
 * Ported from the desktop's `AudioFool.Core/History/GitHubContents.cs`.
 *
 * @param repo "owner/name".
 */
class GitHubContents(repo: String, token: String, private val transport: GitHubTransport = HttpTransport) {
    private val repo = repo.trim()
    private val token = token.trim()

    init {
        require(isRepoName(repo)) { "Not a repository name of the form owner/name." }
    }

    override fun toString() = "GitHubContents($repo)"

    /** The files in a folder; none when the folder (or the whole repository) is still empty. */
    suspend fun list(folder: String): List<RemoteFile> {
        val answer = send("GET", url(folder), JSON_ACCEPT, null)
        if (answer.status == 404) return emptyList()
        throwIfFailed(answer)

        val items = parse(answer) as? JsonArray ?: throw notJson(answer.status)
        return items.mapNotNull { item ->
            val o = item as? JsonObject ?: return@mapNotNull null
            val name = text(o, "name")
            val sha = text(o, "sha")
            if (text(o, "type") == "file" && name != null && sha != null) RemoteFile(name, sha) else null
        }
    }

    /** A file's bytes, as stored. */
    suspend fun get(path: String): ByteArray {
        val answer = send("GET", url(path), RAW_ACCEPT, null)
        throwIfFailed(answer)
        return answer.body
    }

    /**
     * Writes a file: a new one when [sha] is null, otherwise over the version with that
     * sha (a conflict if it has changed since). Returns the new version's sha.
     */
    suspend fun put(path: String, content: ByteArray, sha: String?, message: String): String {
        val body = buildJsonObject {
            put("message", message)
            put("content", Base64.getEncoder().encodeToString(content))
            if (sha != null) put("sha", sha)
        }.toString()
        val answer = send("PUT", url(path), JSON_ACCEPT, body)
        throwIfFailed(answer)

        val saved = ((parse(answer) as? JsonObject)?.get("content") as? JsonObject)?.let { text(it, "sha") }
        return saved ?: throw GitHubException(answer.status, "GitHub saved the file but didn't say how.")
    }

    private fun url(path: String): String =
        "https://api.github.com/repos/$repo/contents/" +
            path.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    private suspend fun send(method: String, url: String, accept: String, body: String?): GitHubAnswer =
        withContext(Dispatchers.IO) {
            try {
                transport.send(GitHubRequest(method, url, accept, "Bearer $token", body))
            } catch (e: IOException) {
                throw GitHubException(0, NetworkError.sentence("GitHub", e, "GitHub can't be reached. Check the internet connection."), e)
            }
        }

    /** The real one: java.net, 20 seconds to connect and to answer. */
    object HttpTransport : GitHubTransport {
        override fun send(request: GitHubRequest): GitHubAnswer {
            val connection = URI(request.url).toURL().openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 20_000
                connection.readTimeout = 20_000
                connection.requestMethod = request.method
                connection.useCaches = false
                connection.setRequestProperty("Authorization", request.authorization)
                connection.setRequestProperty("Accept", request.accept)
                // GitHub turns away a request that doesn't name its app.
                connection.setRequestProperty("User-Agent", USER_AGENT)
                connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                if (request.body != null) {
                    val bytes = request.body.toByteArray(Charsets.UTF_8)
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.setFixedLengthStreamingMode(bytes.size)
                    connection.outputStream.use { it.write(bytes) }
                }

                val status = connection.responseCode
                val stream = if (status >= 400) connection.errorStream else connection.inputStream
                val body = stream?.use { it.readBytes() } ?: ByteArray(0)
                return GitHubAnswer(status, body, connection.getHeaderField("x-ratelimit-remaining"))
            } finally {
                connection.disconnect()
            }
        }
    }

    companion object {
        const val USER_AGENT = "AudioFool-Android"
        private const val JSON_ACCEPT = "application/vnd.github+json"
        private const val RAW_ACCEPT = "application/vnd.github.raw+json"

        private val json = Json { ignoreUnknownKeys = true }
        private val repoPattern = Regex("^[A-Za-z0-9-]+/[A-Za-z0-9._-]+$")

        fun isRepoName(repo: String?): Boolean = repo != null && repoPattern.matches(repo.trim())

        /**
         * "owner/name" from what the user typed or pasted: the name itself, or the
         * repository's address ("https://github.com/owner/name", with or without ".git"
         * or a trailing slash). Null when it is neither.
         */
        fun repoFromInput(input: String?): String? {
            var text = input?.trim() ?: ""
            for (prefix in listOf("https://github.com/", "http://github.com/", "github.com/"))
                if (text.startsWith(prefix, ignoreCase = true)) text = text.substring(prefix.length)

            text = text.trimEnd('/')
            if (text.endsWith(".git", ignoreCase = true)) text = text.dropLast(4)

            return if (isRepoName(text)) text else null
        }

        /**
         * The sha git gives these bytes as a file (a blob), which is the sha GitHub
         * lists: equal shas mean equal files, with nothing downloaded.
         */
        fun blobSha(content: ByteArray): String {
            val sha1 = MessageDigest.getInstance("SHA-1")
            sha1.update("blob ${content.size}\u0000".toByteArray(Charsets.US_ASCII))
            sha1.update(content)
            return sha1.digest().joinToString("") { "%02x".format(it) }
        }

        private fun throwIfFailed(answer: GitHubAnswer) {
            if (answer.status in 200..299) return
            val status = answer.status
            throw GitHubException(
                status,
                when (status) {
                    401 -> "GitHub didn't accept the token. It may have expired: make a new one."
                    403 -> if (isRateLimited(answer)) "GitHub asked AudioFool to slow down. It tries again later."
                    else "The token can't write to that repository. Give it Contents: read and write."
                    404 -> "GitHub can't find that repository. Check its name, and that the token can see it."
                    409, 422 -> "The file changed on GitHub meanwhile. It's read again on the next sync."
                    else -> "GitHub answered HTTP $status."
                },
            )
        }

        private fun isRateLimited(answer: GitHubAnswer): Boolean =
            answer.rateLimitRemaining == "0" || answer.body.toString(Charsets.UTF_8).contains("rate limit", ignoreCase = true)

        private fun parse(answer: GitHubAnswer): JsonElement = try {
            json.parseToJsonElement(answer.body.toString(Charsets.UTF_8))
        } catch (e: SerializationException) {
            throw notJson(answer.status, e)
        } catch (e: IllegalArgumentException) {
            throw notJson(answer.status, e)
        }

        private fun notJson(status: Int, cause: Throwable? = null) =
            GitHubException(status, "GitHub answered with something other than JSON.", cause)

        private fun text(o: JsonObject, key: String) = (o[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
    }
}
