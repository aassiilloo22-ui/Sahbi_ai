package com.sahbiai.app

import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Gemini REST client.
 * Uses the documented generateContent endpoint and response shape.
 * The user supplies their own API key; never place a key in source control.
 */
object GeminiService {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private const val MODEL = "gemini-4-hydrogen"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    fun reply(apiKey: String, conversation: String, callback: (Result<String>) -> Unit) {
        executor.execute {
            val result = runCatching {
                require(apiKey.isNotBlank()) { "مفتاح Gemini ناقص. زيدو من الإعدادات." }
                val systemPrompt = """
                    أنت Assiliano، المساعدة الذكية في تطبيق Sahbi AI.
                    احكي دائماً باللهجة التونسية الطبيعية، وبأسلوب ودود وواضح.
                    افهم التونسي المكتوب بالعربية أو بالحروف اللاتينية، وجاوب بنفس لغة المستخدم قدر الإمكان.
                    حافظ على سياق المحادثة، ولا تخترع معلومات أو تدّعي تنفيذ أفعال في الهاتف.
                    إذا طلب المستخدم فعلاً يحتاج صلاحية أو تأكيداً، وضّح ذلك ولا تدّعِ أنك نفذته.
                    خلي الإجابة مختصرة ومفيدة، إلا إذا طلب المستخدم التفصيل.
                """.trimIndent()
                val contents = JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", conversation)))
                )
                val body = JSONObject()
                    .put("systemInstruction", JSONObject().put(
                        "parts", JSONArray().put(JSONObject().put("text", systemPrompt))
                    ))
                    .put("contents", contents)
                    .put("generationConfig", JSONObject()
                        .put("temperature", 0.7)
                        .put("maxOutputTokens", 2048)
                    )

                val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20000
                    readTimeout = 60000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("x-goog-api-key", apiKey.trim())
                }
                try {
                    connection.outputStream.use {
                        it.write(body.toString().toByteArray(Charsets.UTF_8))
                    }
                    val code = connection.responseCode
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    val json = runCatching { JSONObject(raw) }.getOrNull()
                    if (code !in 200..299) {
                        val detail = json?.optJSONObject("error")?.optString("message")
                        val message = when (code) {
                            400 -> "الطلب موش صحيح: ${detail?.takeIf { it.isNotBlank() } ?: "تحقّق من الإعدادات"}"
                            401, 403 -> "مفتاح Gemini غير مقبول أو ما عندوش الصلاحية. راجع المفتاح في الإعدادات."
                            404 -> "موديل Gemini موش متاح للمفتاح هذا. راجع صلاحية الموديل."
                            429 -> "وصلنا لحدّ الاستعمال متاع Gemini. استنّى شوية وعاود."
                            else -> "خطأ من Gemini ($code): ${detail?.takeIf { it.isNotBlank() } ?: "حاول من جديد"}"
                        }
                        throw IllegalStateException(message)
                    }

                    val candidates = json?.optJSONArray("candidates")
                    val first = candidates?.optJSONObject(0)
                    val parts = first?.optJSONObject("content")?.optJSONArray("parts")
                    val answer = buildString {
                        if (parts != null) {
                            for (index in 0 until parts.length()) {
                                val part = parts.optJSONObject(index)
                                val text = part?.optString("text").orEmpty()
                                if (text.isNotBlank()) {
                                    if (isNotEmpty()) append("\n")
                                    append(text)
                                }
                            }
                        }
                    }.trim()
                    if (answer.isNotBlank()) answer
                    else {
                        val reason = first?.optString("finishReason").orEmpty()
                        throw IllegalStateException(
                            if (reason.isNotBlank()) "Gemini ما رجّعش إجابة نصية ( $reason ). جرّب صياغة أخرى."
                            else "المحرّك رجّع إجابة فارغة"
                        )
                    }
                } finally {
                    connection.disconnect()
                }
            }
            main.post { callback(result) }
        }
    }
}
