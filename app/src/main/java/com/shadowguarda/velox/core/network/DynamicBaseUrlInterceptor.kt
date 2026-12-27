package com.shadowguarda.velox.core.network

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Rewrites Retrofit requests at runtime to use the user-configured API Base URL
 * and injects an optional API Key / Bearer Token header without rebuilding Retrofit.
 */
class DynamicBaseUrlInterceptor(
    private val baseUrlProvider: () -> String,
    private val apiKeyProvider: () -> String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = baseUrlProvider().trim().trimEnd('/').toHttpUrlOrNull()

        val builder = original.newBuilder()

        if (configuredBase != null && original.url.host == PLACEHOLDER_HOST) {
            val pathSegments = original.url.encodedPath.trimStart('/')
            val combinedPath = buildString {
                val basePath = configuredBase.encodedPath.trimEnd('/')
                if (basePath.isNotEmpty()) append(basePath)
                if (pathSegments.isNotEmpty()) append('/').append(pathSegments)
            }.ifEmpty { "/" }

            val newUrl = configuredBase.newBuilder()
                .encodedPath(combinedPath)
                .encodedQuery(original.url.encodedQuery)
                .build()
            builder.url(newUrl)
        }

        val token = apiKeyProvider().trim()
        if (token.isNotEmpty()) {
            val headerValue = if (token.startsWith("Bearer ", ignoreCase = true)) {
                token
            } else {
                "Bearer $token"
            }
            builder.header("Authorization", headerValue)
            builder.header("X-API-Key", token)
        }

        builder.header("Accept", "application/json")
        builder.header("User-Agent", "Velox-Android/0.1.0")

        return chain.proceed(builder.build())
    }

    companion object {
        const val PLACEHOLDER_HOST = "velox.local.placeholder"
        const val PLACEHOLDER_BASE_URL = "https://$PLACEHOLDER_HOST/"
    }
}
