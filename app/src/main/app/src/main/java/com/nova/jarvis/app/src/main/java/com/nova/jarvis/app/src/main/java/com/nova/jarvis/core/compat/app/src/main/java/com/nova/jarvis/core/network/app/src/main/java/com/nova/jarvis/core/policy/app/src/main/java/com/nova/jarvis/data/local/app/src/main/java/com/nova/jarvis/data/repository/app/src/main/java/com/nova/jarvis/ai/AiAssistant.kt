package com.nova.jarvis.ai

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import com.nova.jarvis.R
import com.nova.jarvis.core.network.NetworkStatus
import com.nova.jarvis.data.repository.TaskRepository
import java.util.Locale

data class Reply(val text: String, val online: Boolean)

/**
 * Online AI is the primary path. If it is not configured, or the device is offline,
 * the offline assistant answers instead.
 */
class AssistantRouter(
    private val context: Context,
    private val online: ProxyAiClient,
    private val offline: OfflineAssistant
) {
    suspend fun reply(input: String): Reply {
        val lang = detectLang(input)
        if (online.isConfigured && NetworkStatus.isOnline(context)) {
            runCatching { online.ask(input, lang) }.getOrNull()?.let {
                return Reply(it, online = true)
            }
        }
        return Reply(offline.reply(input, lang), online = false)
    }

    private fun detectLang(text: String): String =
        if (text.any { it in '\u0980'..'\u09FF' }) "bn" else "en"
}

class OfflineAssistant(
    private val context: Context,
    private val tasks: TaskRepository
) {
    suspend fun reply(input: String, lang: String): String {
        val q = input.lowercase()
        return when {
            q.contains("help") || input.contains("সাহায্য") ->
                localized(lang, R.string.assistant_help)
            q.contains("task") || input.contains("কাজ") ->
                localized(lang, R.string.assistant_pending, tasks.pendingCount())
            else -> localized(lang, R.string.assistant_unknown)
        }
    }

    /** Returns a string in the requested language, regardless of the phone's system language. */
    private fun localized(lang: String, @StringRes id: Int, vararg args: Any): String {
        val config = Configuration(context.resources.configuration).apply { setLocale(Locale(lang)) }
        return context.createConfigurationContext(config).getString(id, *args)
    }
}
