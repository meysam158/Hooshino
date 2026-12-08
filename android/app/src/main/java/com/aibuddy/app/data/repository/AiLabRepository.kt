package com.aibuddy.app.data.repository

import com.aibuddy.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class AiLabMode(val id: String, val titleFa: String, val hintFa: String) {
    IMPROVE_PROMPT("improve_prompt", "بهبود پرامپت", "پرامپت ضعیف خود را بنویس تا بادی حرفه‌ای‌اش کند..."),
    ASK_AI("ask_ai", "پرسش از بادی", "هر سوالی درباره هوش مصنوعی داری به فارسی بپرس..."),
    EXPLAIN_CONCEPT("explain_concept", "توضیح ساده مفهوم", "نام یک مفهوم (مثل RAG یا Token) را بنویس..."),
    REAL_TASK("real_task", "تمرین سناریوی واقعی", "موقعیت کاری یا درسی‌ات را بنویس تا با هم حلش کنیم...")
}

data class AiLabResult(
    val replyTextFa: String,
    val isOfflineFallback: Boolean,
    val errorNoticeFa: String? = null
)

class AiLabRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun sendPrompt(userPrompt: String, mode: AiLabMode): AiLabResult = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.AI_LAB_BASE_URL.trimEnd('/')
        if (baseUrl.isBlank()) {
            return@withContext buildOfflineCoachResponse(
                userPrompt = userPrompt,
                mode = mode,
                notice = "سرویس آنلاین آزمایشگاه پیکربندی نشده است؛ پاسخ از مربی آفلاین بادی ارائه شد."
            )
        }

        val payload = JSONObject().apply {
            put("prompt", userPrompt)
            put("mode", mode.id)
            put("language", "fa")
        }

        val request = Request.Builder()
            .url("$baseUrl/api/ai-lab")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        return@withContext try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (response.isSuccessful && bodyStr.isNotBlank()) {
                    val json = JSONObject(bodyStr)
                    val text = json.optString("reply").ifBlank { json.optString("text") }
                    if (text.isNotBlank()) {
                        AiLabResult(replyTextFa = text, isOfflineFallback = false)
                    } else {
                        buildOfflineCoachResponse(
                            userPrompt, mode,
                            "پاسخ سرور خالی بود؛ حالت مربی آفلاین بادی فعال شد."
                        )
                    }
                } else {
                    buildOfflineCoachResponse(
                        userPrompt, mode,
                        "سرویس آنلاین موقتاً در دسترس نیست (کد ${response.code})؛ مربی آفلاین بادی پاسخ داد."
                    )
                }
            }
        } catch (_: Exception) {
            buildOfflineCoachResponse(
                userPrompt, mode,
                "اتصال به سرور آزمایشگاه برقرار نشد؛ حالت مربی آفلاین بادی در دسترس است."
            )
        }
    }

    private fun buildOfflineCoachResponse(
        userPrompt: String,
        mode: AiLabMode,
        notice: String
    ): AiLabResult {
        val trimmed = userPrompt.trim()
        val reply = when (mode) {
            AiLabMode.IMPROVE_PROMPT -> {
                val hasRole = trimmed.contains("نقش") || trimmed.contains("متخصص") || trimmed.contains("معلم")
                val hasFormat = trimmed.contains("جدول") || trimmed.contains("فهرست") || trimmed.contains("خط")
                val hasAudience = trimmed.contains("مبتدی") || trimmed.contains("مشتری") || trimmed.contains("دانش")
                val missingTips = buildList {
                    if (!hasRole) add("• تعیین نقش (مثلاً: «در نقش یک مشاور یا مربی حرفه‌ای»)")
                    if (!hasAudience) add("• مشخص کردن مخاطب و زمینه (برای چه کسی و با چه هدفی؟)")
                    if (!hasFormat) add("• تعیین قالب خروجی (جدول، چک‌لیست ۵ موردی یا حداکثر ۱۰۰ کلمه)")
                }
                buildString {
                    appendLine("🔍 تحلیل آفلاین پرامپت شما:")
                    if (missingTips.isEmpty()) {
                        appendLine("پرامپت بسیار خوبی نوشتی! شامل نقش، زمینه و ساختار است.")
                    } else {
                        appendLine("برای جهش کیفیت، این بخش‌ها را اضافه کن:")
                        missingTips.forEach { appendLine(it) }
                    }
                    appendLine()
                    appendLine("✨ نسخه پیشنهادی ارتقایافته:")
                    append("«در نقش یک متخصص باتجربه، موضوع «$trimmed» را با مثال‌های واقعی و به زبان فارسی روان، در قالب ۵ نکته کاربردی و قابل اجرا توضیح بده و در پایان یک تمرین کوتاه پیشنهاد بده.»")
                }
            }
            AiLabMode.EXPLAIN_CONCEPT -> {
                val lower = trimmed.lowercase()
                when {
                    "rag" in lower || "رگ" in trimmed ->
                        "📚 توضیح RAG (بازیابی + تولید):\nهوش مصنوعی به جای حدس زدن از حافظه قدیمی، ابتدا بخش مرتبط از فایل‌ها و اسناد واقعی شما را پیدا می‌کند و سپس بر اساس همان سند پاسخ دقیق و مستند می‌سازد."
                    "token" in lower || "توکن" in trimmed ->
                        "🧩 توضیح توکن (Token):\nمدل‌های زبانی متن را به تکه‌های کوچک به نام توکن می‌شکنند (هر کلمه فارسی معمولاً ۱ تا ۳ توکن است). هزینه، سرعت و ظرفیت حافظه گفتگو با تعداد توکن سنجیده می‌شود."
                    "prompt" in lower || "پرامپت" in trimmed ->
                        "✨ توضیح پرامپت (Prompt):\nدستور یا درخواست متنی/تصویری شما به هوش مصنوعی است. یک پرامپت عالی ۴ رکن دارد: نقش، زمینه، وظیفه دقیق و قالب خروجی."
                    else ->
                        "🤖 راهنمای آفلاین مفهوم «$trimmed»:\nدر حالت آفلاین پاسخ کوتاه آماده شده است: این مفهوم را می‌توانی با پرسیدن ۳ سوال بررسی کنی: ۱) چه مشکلی را حل می‌کند؟ ۲) ورودی و خروجی‌اش چیست؟ ۳) در کار روزمره من کجا به کار می‌آید؟"
                }
            }
            AiLabMode.REAL_TASK -> {
                "🛠️ نقشه حل مسئله آفلاین برای «$trimmed»:\n" +
                    "۱) هدف نهایی خودت را در یک جمله بنویس.\n" +
                    "۲) اگر داده حساس یا شخصی دارد، ابتدا نام و شماره تماس‌ها را ناشناس کن.\n" +
                    "۳) با ساختار «نقش + زمینه + ۵ اقدام اول» پرامپت را به دستیار بده و خروجی را بازبینی کن."
            }
            AiLabMode.ASK_AI -> {
                "🤖 پیام آفلاین بادی درباره «$trimmed»:\n" +
                    "در حال حاضر اتصال به سرور آنلاین Gemini برقرار نیست، اما برای دریافت بهترین نتیجه در کار با AI همیشه: ۱) هدف و مخاطب را دقیق بنویس ۲) قالب خروجی (جدول/فهرست) بخواه ۳) اطلاعات مهم را راستی‌آزمایی کن."
            }
        }
        return AiLabResult(
            replyTextFa = reply,
            isOfflineFallback = true,
            errorNoticeFa = notice
        )
    }
}
