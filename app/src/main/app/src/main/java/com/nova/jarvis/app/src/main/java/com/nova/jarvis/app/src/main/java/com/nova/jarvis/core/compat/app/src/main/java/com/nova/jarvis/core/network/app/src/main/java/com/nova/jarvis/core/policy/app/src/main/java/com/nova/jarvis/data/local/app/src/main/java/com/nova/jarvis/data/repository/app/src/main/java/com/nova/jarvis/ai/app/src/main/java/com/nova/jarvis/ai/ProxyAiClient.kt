package com.nova.jarvis.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Talks to YOUR OWN secure proxy (for example a Cloudflare Worker or a small server).
 * The AI API key lives on that proxy, never in this APK.
 * Request: POST {"prompt": "...", "lang": "bn|en"}  Response: {"reply": "..."}
 */
class ProxyAiClient(private val proxyUrl: String) {

    val isConfigured: Boolean get() = proxyUrl.startsWith("https://")

    suspend fun ask(prompt: String, lang: String): String = withContext(Dispatchers.IO) {
        val conn = (URL(proxyUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 20_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        try {
            val body = JSONObject().put("prompt", prompt).put("lang", lang).toString()
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) error("proxy HTTP ${conn.responseCode}")
            val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            JSONObject(raw).getString("reply")
        } finally {
            conn.disconnect()
        }
    }
}
