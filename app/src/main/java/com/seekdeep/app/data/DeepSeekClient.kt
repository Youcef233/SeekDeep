package com.seekdeep.app.data

import com.seekdeep.app.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class DeepSeekResult(
    val content: String,
    val reasoning: String? = null,
    val isError: Boolean = false
)

object DeepSeekClient {
    private const val ENDPOINT = "https://api.deepseek.com/chat/completions"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    suspend fun sendMessage(
        apiKey: String,
        model: String,
        systemPrompt: String,
        history: List<ChatMessage>
    ): DeepSeekResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext DeepSeekResult(
                content = "يرجى إدخال مفتاح DeepSeek API من الإعدادات أولاً.",
                isError = true
            )
        }

        try {
            val messagesArray = JSONArray()

            if (systemPrompt.isNotBlank()) {
                messagesArray.put(
                    JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt.trim())
                    }
                )
            }

            // Exclude error bubbles from conversation context sent to the API.
            history.filter { !it.isError && it.content.isNotBlank() }.forEach { message ->
                messagesArray.put(
                    JSONObject().apply {
                        put("role", message.role)
                        put("content", message.content)
                    }
                )
            }

            val payload = JSONObject().apply {
                put("model", model)
                put("messages", messagesArray)
                put("stream", false)
            }.toString()

            val request = Request.Builder()
                .url(ENDPOINT)
                .addHeader("Authorization", "Bearer $cleanKey")
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody(JSON_MEDIA_TYPE))
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()

                if (response.isSuccessful) {
                    val json = JSONObject(rawBody)
                    val messageObj = json
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")

                    val content = messageObj.optString("content", "").trim()
                    val reasoning = messageObj.optString("reasoning_content", "")
                        .trim()
                        .takeIf { it.isNotEmpty() }

                    if (content.isEmpty()) {
                        DeepSeekResult(
                            content = "تم استلام رد فارغ من الخادم.",
                            isError = true
                        )
                    } else {
                        DeepSeekResult(content = content, reasoning = reasoning)
                    }
                } else {
                    val apiMessage = runCatching {
                        JSONObject(rawBody)
                            .optJSONObject("error")
                            ?.optString("message")
                    }.getOrNull().orEmpty()

                    val friendlyError = when (response.code) {
                        401 -> "مفتاح API غير صالح أو منتهي الصلاحية."
                        402 -> "الرصيد غير كافٍ في حساب DeepSeek."
                        429 -> "تم تجاوز حد الطلبات مؤقتاً. حاول بعد قليل."
                        in 500..599 -> "خادم DeepSeek غير متاح حالياً (${response.code})."
                        else -> "خطأ (${response.code})"
                    }

                    val details = if (apiMessage.isNotBlank()) "\n$apiMessage" else ""
                    DeepSeekResult(content = "$friendlyError$details", isError = true)
                }
            }
        } catch (e: IOException) {
            DeepSeekResult(
                content = "تعذر الاتصال بالإنترنت أو بخادم DeepSeek. تحقق من الشبكة وحاول مجدداً.",
                isError = true
            )
        } catch (e: Exception) {
            DeepSeekResult(
                content = "حدث خطأ غير متوقع: ${e.localizedMessage ?: "خطأ غير معروف"}",
                isError = true
            )
        }
    }
}
