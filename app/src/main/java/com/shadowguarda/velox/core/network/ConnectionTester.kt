package com.shadowguarda.velox.core.network

import com.shadowguarda.velox.core.model.ConnectionTestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class ConnectionTester(baseClient: OkHttpClient) {
    private val client = baseClient.newBuilder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun test(apiBaseUrl: String, apiKey: String): ConnectionTestResult =
        withContext(Dispatchers.IO) {
            val clean = apiBaseUrl.trim().trimEnd('/')
            if (clean.isEmpty()) {
                return@withContext ConnectionTestResult(
                    success = false,
                    statusCode = null,
                    latencyMs = 0L,
                    message = "Enter an API Base URL first."
                )
            }
            val targetUrl = "$clean/catalog?page=1"
            val reqBuilder = Request.Builder()
                .url(targetUrl)
                .get()
                .header("Accept", "application/json")
            val token = apiKey.trim()
            if (token.isNotEmpty()) {
                reqBuilder.header(
                    "Authorization",
                    if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer $token"
                )
                reqBuilder.header("X-API-Key", token)
            }

            val startNs = System.nanoTime()
            runCatching {
                client.newCall(reqBuilder.build()).execute().use { response ->
                    val latencyMs = (System.nanoTime() - startNs) / 1_000_000L
                    ConnectionTestResult(
                        success = response.isSuccessful,
                        statusCode = response.code,
                        latencyMs = latencyMs,
                        message = if (response.isSuccessful) {
                            "Connected • HTTP ${response.code} (${latencyMs} ms)"
                        } else {
                            "Server returned HTTP ${response.code} (${latencyMs} ms)"
                        }
                    )
                }
            }.getOrElse { err ->
                val latencyMs = (System.nanoTime() - startNs) / 1_000_000L
                ConnectionTestResult(
                    success = false,
                    statusCode = null,
                    latencyMs = latencyMs,
                    message = err.localizedMessage ?: "Connection failed"
                )
            }
        }
}
