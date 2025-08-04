// network/SessionCookieJar.kt
package com.example.skillora.data.network

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.util.concurrent.ConcurrentHashMap

class SessionCookieJar : CookieJar {
    // In-memory cookie store; swap to persistent storage if needed
    private val cookieStore: MutableMap<String, MutableList<Cookie>> = ConcurrentHashMap()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val key = url.topPrivateDomain() ?: url.host
        val stored = cookieStore.getOrPut(key) { mutableListOf() }

        // Replace cookies with same name
        cookies.forEach { newCookie ->
            val idx = stored.indexOfFirst { it.name == newCookie.name && it.matches(url) }
            if (idx >= 0) stored[idx] = newCookie else stored.add(newCookie)
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val key = url.topPrivateDomain() ?: url.host
        val cookies = cookieStore[key] ?: return emptyList()
        val now = System.currentTimeMillis()
        return cookies.filter { it.expiresAt >= now && it.matches(url) }
    }
}
