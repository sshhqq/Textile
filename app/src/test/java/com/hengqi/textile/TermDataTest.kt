package com.hengqi.textile

import com.hengqi.textile.data.Category
import com.hengqi.textile.data.Term
import com.hengqi.textile.data.dailyTerm
import com.hengqi.textile.data.parseTerms
import com.hengqi.textile.data.searchTerms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TermDataTest {

    private fun sampleTerm(
        id: String,
        nameZh: String,
        nameEn: String,
        pinyin: String,
        category: Category = Category.FIBER
    ) = Term(
        id = id,
        nameZh = nameZh,
        nameEn = nameEn,
        pinyin = pinyin,
        category = category,
        tagline = "一句话特点",
        definition = "详细解释。",
        features = listOf("特点一", "特点二", "特点三"),
        uses = "常见用途。",
        confusion = "易混淆对比。",
        exampleEn = "This is an example.",
        exampleZh = "这是一个例句。",
        image = "cat_fiber.webp"
    )

    private val terms = listOf(
        sampleTerm("cotton", "棉", "Cotton", "mián"),
        sampleTerm("polyester", "涤纶", "Polyester", "dí lún"),
        sampleTerm("denim", "牛仔布", "Denim", "niú zǎi bù", Category.FABRIC)
    )

    @Test
    fun parseTerms_readsAllFields() {
        val json = """
            {"version":1,"terms":[
              {"id":"cotton","nameZh":"棉","nameEn":"Cotton","pinyin":"mián",
               "category":"fiber","tagline":"天然植物纤维","definition":"棉是天然纤维。",
               "features":["柔软","透气","吸湿"],"uses":"做 T 恤。",
               "confusion":"与麻不同。","exampleEn":"Cotton is soft.",
               "exampleZh":"棉很柔软。","image":"cotton.webp"}
            ]}
        """.trimIndent()

        val parsed = parseTerms(json)

        assertEquals(1, parsed.size)
        val term = parsed[0]
        assertEquals("cotton", term.id)
        assertEquals("棉", term.nameZh)
        assertEquals("Cotton", term.nameEn)
        assertEquals("mián", term.pinyin)
        assertEquals(Category.FIBER, term.category)
        assertEquals(listOf("柔软", "透气", "吸湿"), term.features)
        assertEquals("cotton.webp", term.image)
    }

    @Test
    fun categoryFromKey_mapsAllKeys() {
        assertEquals(Category.FIBER, Category.fromKey("fiber"))
        assertEquals(Category.FABRIC, Category.fromKey("fabric"))
        assertEquals(Category.CRAFT, Category.fromKey("craft"))
        assertEquals(Category.TESTING, Category.fromKey("testing"))
    }

    @Test
    fun search_matchesChineseEnglishAndPinyin() {
        assertEquals(listOf("cotton"), searchTerms(terms, "棉").map { it.id })
        assertEquals(listOf("polyester"), searchTerms(terms, "poly").map { it.id })
        assertEquals(listOf("polyester"), searchTerms(terms, "POLYESTER").map { it.id })
        assertEquals(listOf("denim"), searchTerms(terms, "niú").map { it.id })
        assertTrue(searchTerms(terms, "不存在的词").isEmpty())
    }

    @Test
    fun search_emptyQueryReturnsAll() {
        assertEquals(terms.size, searchTerms(terms, "").size)
        assertEquals(terms.size, searchTerms(terms, "   ").size)
    }

    @Test
    fun dailyTerm_isDeterministicAndRotates() {
        assertEquals(dailyTerm(terms, 20000L), dailyTerm(terms, 20000L))
        assertEquals(terms[0], dailyTerm(terms, 3L))
        assertEquals(terms[1], dailyTerm(terms, 4L))
        assertEquals(terms[2], dailyTerm(terms, 5L))
        assertEquals(terms[0], dailyTerm(terms, 6L))
        // 负数日期也不能越界
        assertEquals(terms[2], dailyTerm(terms, -1L))
    }
}
