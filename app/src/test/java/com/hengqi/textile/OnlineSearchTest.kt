package com.hengqi.textile

import com.hengqi.textile.data.Category
import com.hengqi.textile.data.OnlineTermStore
import com.hengqi.textile.data.Term
import com.hengqi.textile.data.isChineseQuery
import com.hengqi.textile.data.parseWikipediaSummary
import com.hengqi.textile.data.pickRelevantImageUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineSearchTest {

    @Test
    fun isChineseQuery_detectsChineseCharacters() {
        assertTrue(isChineseQuery("石墨烯"))
        assertTrue(isChineseQuery("graphene 石墨烯"))
        assertEquals(false, isChineseQuery("graphene"))
        assertEquals(false, isChineseQuery("nylon"))
    }

    @Test
    fun parseWikipediaSummary_readsExtractAndThumbnail() {
        val json = """
            {"type":"standard","title":"Graphene","description":"Hexagonal lattice made of carbon atoms",
             "extract":"Graphene is a variety of the element carbon.",
             "thumbnail":{"source":"https://example.com/graphene.jpg","width":320,"height":200},
             "content_urls":{"desktop":{"page":"https://en.wikipedia.org/wiki/Graphene"}}}
        """.trimIndent()
        val summary = parseWikipediaSummary(json)
        assertEquals("Graphene", summary?.title)
        assertEquals("Graphene is a variety of the element carbon.", summary?.extract)
        assertEquals("https://example.com/graphene.jpg", summary?.thumbnailUrl)
        assertEquals("https://en.wikipedia.org/wiki/Graphene", summary?.pageUrl)
    }

    @Test
    fun parseWikipediaSummary_returnsNullWhenNotFound() {
        // 词条不存在时接口返回 404，没有 extract
        assertNull(parseWikipediaSummary("""{"status":404,"type":"Internal error"}"""))
        assertNull(parseWikipediaSummary("""{"title":"X","extract":""}"""))
    }

    @Test
    fun pickRelevantImageUrl_acceptsExactTagMatch() {
        val json = """
            {"results":[
              {"title":"DNA Interacts with Graphene","url":"https://example.com/dna.jpg",
               "tags":[{"name":"dna"},{"name":"graphene"}]},
              {"title":"Random photo","url":"https://example.com/random.jpg",
               "tags":[{"name":"other"}]}
            ]}
        """.trimIndent()
        assertEquals("https://example.com/dna.jpg", pickRelevantImageUrl(json, "graphene"))
    }

    @Test
    fun pickRelevantImageUrl_rejectsTitleOnlyMention() {
        // 标题只是提到这个词、标签里没有，才不算相关：宁可没有图也不放错图
        val json = """
            {"results":[
              {"title":"DNA Interacts with Graphene","url":"https://example.com/dna.jpg",
               "tags":[{"name":"dna"},{"name":"biology"}]}
            ]}
        """.trimIndent()
        assertNull(pickRelevantImageUrl(json, "graphene"))
    }

    @Test
    fun pickRelevantImageUrl_returnsNullWhenEmpty() {
        assertNull(pickRelevantImageUrl("""{"results":[]}""", "graphene"))
        assertNull(pickRelevantImageUrl("""{"results":[]}""", ""))
    }

    @Test
    fun onlineTermStore_roundTrip() {
        val term = Term(
            id = "online:graphene",
            nameZh = "Graphene",
            nameEn = "Graphene",
            pinyin = "",
            category = Category.OTHER,
            tagline = "Hexagonal lattice",
            definition = "Graphene is a variety of carbon.",
            features = emptyList(),
            uses = "",
            confusion = "",
            exampleEn = "",
            exampleZh = "",
            image = "",
            isOnline = true,
            source = "Wikipedia",
            imageUrl = "https://example.com/graphene.jpg"
        )
        val json = OnlineTermStore.serialize(listOf(term))
        val parsed = OnlineTermStore.parse(json)
        assertEquals(1, parsed.size)
        assertEquals(term, parsed[0])
        assertTrue(parsed[0].isOnline)
        assertEquals(Category.OTHER, parsed[0].category)
    }

    @Test
    fun onlineTermStore_parseEmptyReturnsEmpty() {
        assertTrue(OnlineTermStore.parse("""{"terms":[]}""").isEmpty())
        assertTrue(OnlineTermStore.parse("""{}""").isEmpty())
    }
}
