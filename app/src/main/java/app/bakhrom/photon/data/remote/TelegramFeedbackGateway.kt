package app.bakhrom.photon.data.remote

import app.bakhrom.photon.data.local.FeedbackStorage
import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.domain.repository.FeedbackGateway
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Sends a report to a private group or a direct chat through the Telegram Bot API.
 *
 * To keep the chat from filling up, one day of reports is collected into a single
 * "digest": when a new report arrives, the collected text plus the new entry is
 * sent as one message and the previous message is deleted. That leaves one (always
 * up to date) message per day in the chat, while still notifying on every report.
 *
 * The token and chat id travel from `local.properties` into `BuildConfig`, so they
 * stay out of git. No extra library is needed: a plain HttpURLConnection will do.
 */
class TelegramFeedbackGateway(
    private val botToken: String,
    private val chatId: String,
    private val deviceInfo: DeviceInfo,
    private val storage: FeedbackStorage,
    private val clock: () -> Long = System::currentTimeMillis,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : FeedbackGateway {

    override val isConfigured: Boolean
        get() = botToken.isNotBlank() && chatId.isNotBlank()

    override suspend fun send(report: FeedbackReport): FeedbackResult {
        if (!isConfigured) return FeedbackResult.NotConfigured
        return withContext(dispatcher) { sendDigest(report) }
    }

    private fun sendDigest(report: FeedbackReport): FeedbackResult {
        val sentAt = Date(clock())
        val day = format(DAY_KEY_PATTERN, sentAt)
        val previous = storage.readDigest(day)

        val nextCount = (previous?.count ?: 0) + 1
        val entry = formatEntry(report, nextCount, sentAt)

        // If the message would exceed the Telegram limit, start a new digest and keep the old one.
        val continuing = previous != null &&
            header(sentAt, nextCount).length + previous.body.length + entry.length + SEPARATOR.length <= MAX_TEXT

        val body = if (continuing) previous!!.body + SEPARATOR + entry else entry
        val count = if (continuing) nextCount else 1
        val text = header(sentAt, count) + SEPARATOR + body

        val payload = JSONObject()
            .put("chat_id", chatId)
            .put("text", text)
            .put("disable_web_page_preview", true)

        return when (val response = call("sendMessage", payload)) {
            is ApiResponse.Ok -> {
                val messageId = response.result?.optInt("message_id") ?: 0
                if (continuing) deletePrevious(previous!!.messageId)
                if (messageId != 0) {
                    storage.saveDigest(FeedbackStorage.Digest(day, messageId, body, count))
                } else {
                    // The id could not be read - the next report starts a fresh digest.
                    storage.clearDigest()
                }
                FeedbackResult.Sent
            }

            is ApiResponse.HttpError -> FeedbackResult.Rejected(response.code)
            ApiResponse.Network -> FeedbackResult.NoNetwork
        }
    }

    /**
     * Deleting the old message is a best-effort step: it fails if the message was
     * removed by hand or is older than 48 hours, and that must not break the send.
     */
    private fun deletePrevious(messageId: Int) {
        call(
            method = "deleteMessage",
            payload = JSONObject().put("chat_id", chatId).put("message_id", messageId)
        )
    }

    private fun call(method: String, payload: JSONObject): ApiResponse {
        val bytes = payload.toString().toByteArray(Charsets.UTF_8)
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL("$API_BASE$botToken/$method").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            connection.outputStream.use { it.write(bytes) }
            val code = connection.responseCode
            if (code in 200..299) {
                val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                ApiResponse.Ok(runCatching { JSONObject(text).optJSONObject("result") }.getOrNull())
            } else {
                connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ApiResponse.HttpError(code)
            }
        } catch (io: IOException) {
            // No internet, DNS failure, or the request timed out.
            ApiResponse.Network
        } catch (json: JSONException) {
            ApiResponse.HttpError(0)
        } finally {
            connection?.disconnect()
        }
    }

    private fun header(date: Date, count: Int): String =
        "📮 Photon · fikr-mulohaza\n${format(DAY_LABEL_PATTERN, date)} · $count ta xabar"

    /** One report block inside the digest. */
    private fun formatEntry(report: FeedbackReport, index: Int, date: Date): String = buildString {
        append("#").append(index).append(' ')
        append(report.topic.marker())
        append(" · ").append(format(TIME_PATTERN, date))
        append('\n')
        append(report.message.trim().take(FeedbackReport.MAX_LENGTH))
        if (report.contact.isNotBlank()) {
            append("\nAloqa: ").append(report.contact.trim().take(FeedbackReport.MAX_CONTACT_LENGTH))
        }
        append('\n').append(report.language.code)
        append(" · v").append(deviceInfo.appVersion)
        append(" · ").append(deviceInfo.model)
        append(" / Android ").append(deviceInfo.androidVersion)
    }

    private fun format(pattern: String, date: Date): String =
        SimpleDateFormat(pattern, Locale.US).format(date)

    private fun FeedbackTopic.marker(): String = when (this) {
        FeedbackTopic.SUGGESTION -> "💡 Taklif"
        FeedbackTopic.PROBLEM -> "🐞 Muammo"
        FeedbackTopic.OTHER -> "✉️ Boshqa"
    }

    private sealed interface ApiResponse {
        data class Ok(val result: JSONObject?) : ApiResponse
        data class HttpError(val code: Int) : ApiResponse
        data object Network : ApiResponse
    }

    private companion object {
        const val API_BASE = "https://api.telegram.org/bot"
        const val TIMEOUT_MS = 15_000

        /** The Telegram limit is 4096 characters; leave some headroom. */
        const val MAX_TEXT = 3900
        const val SEPARATOR = "\n\n"

        const val DAY_KEY_PATTERN = "yyyy-MM-dd"
        const val DAY_LABEL_PATTERN = "dd.MM.yyyy"
        const val TIME_PATTERN = "HH:mm"
    }
}

/** Device details attached to a report. */
data class DeviceInfo(
    val appVersion: String,
    val model: String,
    val androidVersion: String
)
