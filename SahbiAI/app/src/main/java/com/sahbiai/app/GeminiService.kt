package com.sahbiai.app

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

object GeminiService {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private const val MODEL = "gemini-4-hydrogen"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/interactions"

    fun reply(apiKey: String, conversation: String, callback: (Result<String>) -> Unit) {
        executor.execute {
            val result = runCatching {
                val prompt = "أنت Assiliano، مساعدة Sahbi AI. احكي باللهجة التونسية بطريقة طبيعية وودودة. " +
                    "جاوب بوضوح وباختصار مناسب، وما تدّعيش أنك نفذت حاجة خارج التطبيق.\n\n" + conversation
                val body = JSONObject().put("model", MODEL).put("input", prompt)
                val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20000
                    readTimeout = 60000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("x-goog-api-key", apiKey)
                }
                try {
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    val code = connection.responseCode
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    if (code !in 200..299) {
                        val detail = runCatching { JSONObject(raw).optJSONObject("error")?.optString("message") }.getOrNull()
                        throw IllegalStateException(detail?.takeIf { !it.isNullOrBlank() } ?: "خطأ اتصال ($code)")
                    }
                    val json = JSONObject(raw)
                    val answer = json.optString("output_text").trim()
                    if (answer.isNotBlank()) answer else throw IllegalStateException("المحرّك رجّع إجابة فارغة")
                } finally { connection.disconnect() }
            }
            main.post { callback(result) }
        }
    }
}
