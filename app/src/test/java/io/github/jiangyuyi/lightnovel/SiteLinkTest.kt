package io.github.jiangyuyi.lightnovel

import io.github.jiangyuyi.lightnovel.core.model.DiscoverChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SiteLinkTest {
    private val site = "https://www.lightnovel.fun"

    @Test fun canonicalLinks() {
        assertEquals("book/11534", parseSiteLink("$site/book/11534/?source=share#detail")?.route)
        assertEquals("reader/327/259918", parseSiteLink("http://lightnovel.fun/reader/327/259918")?.route)
        assertEquals(DiscoverChannel.HOT, parseSiteLink(site)?.channel)
        assertEquals(DiscoverChannel.FANFIC, parseSiteLink("$site/category/doujin")?.channel)
        assertEquals(DiscoverChannel.NEW, parseSiteLink("$site/category/3/106?type=new")?.channel)
        assertEquals("social/followers", parseSiteLink("$site/me/follows?tab=fans")?.route)
    }

    @Test fun queryIsDecodedOnlyOnce() {
        assertEquals("书 A+B", parseSiteLink("$site/search?q=%E4%B9%A6+A%2BB")?.query)
        assertEquals("%26", parseSiteLink("$site/search?keyword=%2526")?.query)
    }

    @Test fun rejectInvalidOrUnrelatedLinks() {
        listOf("https://lightnovel.fun.example.org/book/1", "https://api.lightnovel.fun/book/1",
            "https://user@lightnovel.fun/book/1", "file://lightnovel.fun/book/1", "$site:123/book/1",
            "$site/book/0", "$site/reader/1/-2", "$site/book/999999999999999999999",
            "$site/book/1%2F2", "$site/reader/1", "$site/book/1/edit", "$site/write",
            "$site/upload-files/1.epub", "$site/api/test").forEach { assertNull(it, parseSiteLink(it)) }
    }
}
