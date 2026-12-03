package com.kirkanos.ourspots.network

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/**
 * Haelt die Session-Cookie der API ueber App-Neustarts hinweg, sonst muesste
 * man sich nach jedem Prozess-Kill neu anmelden. Fuer diesen Prototyp reicht
 * ein einzelner Eintrag je Host in SharedPreferences, es ist ja nur die eine
 * API-Herkunft im Spiel.
 */
class PersistentCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("cookie_jar", Context.MODE_PRIVATE)

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        val serialized = cookies.joinToString(";") { "${it.name}=${it.value}" }
        prefs.edit().putString(url.host, serialized).apply()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val stored = prefs.getString(url.host, null) ?: return emptyList()
        return stored.split(";").mapNotNull { pair ->
            val (name, value) = pair.split("=", limit = 2).takeIf { it.size == 2 } ?: return@mapNotNull null
            Cookie.Builder().name(name).value(value).domain(url.host).build()
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
