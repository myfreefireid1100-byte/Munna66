package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>,
    @Json(name = "role") val role: String? = "user"
)

@JsonClass(generateAdapter = true)
data class GeminiThinkingConfig(
    @Json(name = "thinkingLevel") val thinkingLevel: String = "HIGH"
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float? = 0.4f,
    @Json(name = "thinkingConfig") val thinkingConfig: GeminiThinkingConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

object GeminiClient {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeTransaction(
        rawSms: String,
        provider: String,
        amount: Double,
        trxId: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(Exception("Gemini API key not configured in AI Studio Secrets panel."))
        }

        // Use gemini-3.1-pro-preview with high thinking mode
        val model = "gemini-3.1-pro-preview"
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

        val systemPrompt = """
            You are a specialized Bangladeshi Mobile Financial Services (MFS) fraud detection, transaction verification, and SMS forensic expert.
            You examine incoming SMS alerts from bKash, Nagad, and Rocket to verify legitimacy, detect phishing/fake SMS spoofing, verify mathematical balance consistency, and highlight anomalies.
            Provide concise, highly actionable analysis with:
            1. Authenticity Verdict (LIKELY LEGITIMATE / SUSPICIOUS / SPOOFED / UNCERTAIN)
            2. MFS Arithmetic & Fee Check
            3. TrxID Format & Structure Validation
            4. Recommended Action (APPROVE / REJECT / HOLD FOR MANUAL REVIEW)
        """.trimIndent()

        val userPrompt = """
            Analyze this MFS Transaction SMS:
            Provider: $provider
            Extracted Amount: Tk $amount
            Extracted TrxID: ${trxId ?: "None"}
            Raw Message Content:
            \"\"\"
            $rawSms
            \"\"\"
        """.trimIndent()

        val requestObj = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = userPrompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.3f,
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            )
        )

        try {
            val jsonAdapter = moshi.adapter(GeminiRequest::class.java)
            val jsonBody = jsonAdapter.toJson(requestObj)
            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("Gemini API error: HTTP ${response.code} ${response.message}"))
            }

            val respBodyStr = response.body?.string() ?: ""
            val respAdapter = moshi.adapter(GeminiResponse::class.java)
            val respObj = respAdapter.fromJson(respBodyStr)

            val textResult = respObj?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No analysis returned from model."
            Result.success(textResult)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
