package com.hengqi.textile.data

import org.json.JSONObject

/** 术语分类。key 与 terms.json 中的 category 字段一致。 */
enum class Category(val key: String, val nameZh: String, val nameEn: String) {
    FIBER("fiber", "纤维", "Fiber"),
    FABRIC("fabric", "面料", "Fabric"),
    CRAFT("craft", "工艺", "Craft / Process"),
    TESTING("testing", "检测", "Testing"),
    /** 联网搜索存下来的词条，不属于本地四大分类。 */
    OTHER("online", "网络", "Online");

    companion object {
        fun fromKey(key: String): Category =
            entries.firstOrNull { it.key == key } ?: FIBER
    }
}

/**
 * 纺织术语词条，与 assets/terms.json 中每条记录一一对应。
 */
data class Term(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val pinyin: String,
    val category: Category,
    val tagline: String,
    val definition: String,
    val features: List<String>,
    val uses: String,
    val confusion: String,
    val exampleEn: String,
    val exampleZh: String,
    val image: String,
    /** 联网搜索来的词条为 true，本地 500 词为 false。 */
    val isOnline: Boolean = false,
    /** 联网词条的来源名称，如 "Wikipedia"，本地词条为空。 */
    val source: String = "",
    /** 联网词条的配图直链（Wikipedia 缩略图或 Openverse），本地词条为空。 */
    val imageUrl: String? = null
)

/** 解析 terms.json 全文。纯函数，便于单元测试。 */
fun parseTerms(jsonText: String): List<Term> {
    val root = JSONObject(jsonText)
    val array = root.getJSONArray("terms")
    val result = ArrayList<Term>(array.length())
    for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val featuresArray = obj.getJSONArray("features")
        val features = ArrayList<String>(featuresArray.length())
        for (j in 0 until featuresArray.length()) {
            features.add(featuresArray.getString(j))
        }
        result.add(
            Term(
                id = obj.getString("id"),
                nameZh = obj.getString("nameZh"),
                nameEn = obj.getString("nameEn"),
                pinyin = obj.getString("pinyin"),
                category = Category.fromKey(obj.getString("category")),
                tagline = obj.getString("tagline"),
                definition = obj.getString("definition"),
                features = features,
                uses = obj.getString("uses"),
                confusion = obj.getString("confusion"),
                exampleEn = obj.getString("exampleEn"),
                exampleZh = obj.getString("exampleZh"),
                image = obj.getString("image")
            )
        )
    }
    return result
}

/**
 * 搜索过滤：中文名、英文名、拼音任一包含关键词即命中（英文不区分大小写）。
 * 关键词为空时返回全部。纯函数，便于单元测试。
 */
fun searchTerms(terms: List<Term>, query: String): List<Term> {
    val q = query.trim()
    if (q.isEmpty()) return terms
    return terms.filter { term ->
        term.nameZh.contains(q) ||
            term.nameEn.contains(q, ignoreCase = true) ||
            term.pinyin.contains(q, ignoreCase = true)
    }
}

/**
 * 每日一词：按日期（epochDay）确定性选取，同一天所有人看到同一个词，
 * 词条按列表顺序轮换。纯函数，便于单元测试。
 */
fun dailyTerm(terms: List<Term>, epochDay: Long): Term {
    require(terms.isNotEmpty()) { "terms must not be empty" }
    val index = Math.floorMod(epochDay, terms.size.toLong()).toInt()
    return terms[index]
}
