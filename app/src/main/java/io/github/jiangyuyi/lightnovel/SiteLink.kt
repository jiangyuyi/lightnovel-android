package io.github.jiangyuyi.lightnovel

import io.github.jiangyuyi.lightnovel.core.model.DiscoverChannel
import io.github.jiangyuyi.lightnovel.feature.account.SocialMode
import java.net.URI
import java.net.URLDecoder

internal data class SiteLink(
    val route: String,
    val channel: DiscoverChannel? = null,
    val query: String? = null,
)

internal fun parseSiteLink(url: String): SiteLink? {
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return null
    if (uri.host?.lowercase() !in setOf("www.lightnovel.fun", "lightnovel.fun") ||
        uri.rawUserInfo != null || uri.port !in listOf(-1, if (scheme == "https") 443 else 80)
    ) return null
    fun parameter(key: String) = uri.rawQuery?.split('&')?.firstOrNull { it.startsWith("$key=") }
        ?.let { URLDecoder.decode(it.substringAfter('='), "UTF-8") }
    fun id(value: String) = value.takeIf { it.all { c -> c in '0'..'9' } }
        ?.toLongOrNull()?.takeIf { it > 0 }
    fun discover(channel: DiscoverChannel) = SiteLink(Routes.DISCOVER, channel)
    val path = uri.rawPath.removeSuffix("/")
    return when (path) {
        "" -> discover(DiscoverChannel.HOT)
        "/rank" -> discover(DiscoverChannel.RANK)
        "/category/3/106" -> discover(DiscoverChannel.NEW)
        "/category/original" -> discover(DiscoverChannel.ORIGINAL)
        "/category/doujin" -> discover(DiscoverChannel.FANFIC)
        "/category/epub" -> discover(DiscoverChannel.EPUB)
        "/category/lightnovel" -> SiteLink(Routes.SEARCH, query = null)
        "/search" -> SiteLink(Routes.SEARCH, query = parameter("q") ?: parameter("keyword") ?: "")
        "/me" -> SiteLink(Routes.PROFILE)
        "/me/follows" -> SiteLink(Routes.social(if (parameter("tab") == "fans") SocialMode.FOLLOWERS else SocialMode.FOLLOWING))
        "/messages" -> SiteLink(Routes.MESSAGES)
        else -> {
            val parts = path.split('/')
            when {
                parts.size == 3 && parts[1] == "book" -> SiteLink(Routes.book(id(parts[2]) ?: return null))
                parts.size == 4 && parts[1] == "reader" ->
                    SiteLink(Routes.reader(id(parts[2]) ?: return null, id(parts[3]) ?: return null))
                else -> null
            }
        }
    }
}
