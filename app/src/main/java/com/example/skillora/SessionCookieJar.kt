// File: SessionCookieJar.kt
package com.example.skillora

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class SessionCookieJar : CookieJar {

    private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val host = url.host
        val storedCookies = cookieStore.getOrPut(host) { mutableListOf() }

        for (cookie in cookies) {
            storedCookies.removeAll { it.name == cookie.name }
            storedCookies.add(cookie)
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }
}
