package com.hengqi.textile.data

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * 联网搜索：本地 500 词搜不到时才用。
 *
 * 解释来自 Wikipedia 摘要接口（中英文维基），配图优先用 Wikipedia
 * 自带的缩略图（与词条直接相关），没有缩略图时才去 Openverse
 * 找一张 CC 协议图片，且只接受标题或标签与搜索词完全相符的
 * 结果——宁可没有图，也不放一张意思不对的图。
 * 搜不到或没网时返回 null，界面显示“本地没有这个词，网上也没找到”，
 * 不崩溃、不瞎编。
 */

/** Wikipedia 摘要接口返回的关键字段。 */
data class WikiSummary(
    val title: String,
    val description: String,
    val extract: String,
    val thumbnailUrl: String?,
    val pageUrl: String
)

/** 查询词是否含中文：含中文先查中文维基，否则先查英文维基。 */
fun isChineseQuery(query: String): Boolean =
    query.any { it in '\u4e00'..'\u9fff' }

fun wikipediaSummaryUrl(query: String, lang: String): String =
    "https://$lang.wikipedia.org/api/rest_v1/page/summary/" +
        URLEncoder.encode(query.trim(), "UTF-8")

/**
 * 解析 Wikipedia 摘要接口的 JSON。纯函数，便于单元测试。
 * 词条不存在时接口返回 404（无 extract），此时返回 null。
 */
fun parseWikipediaSummary(jsonText: String): WikiSummary? {
    val root = JSONObject(jsonText)
    val extract = root.optString("extract").trim()
    if (extract.isEmpty()) return null
    val thumbnailUrl = root.optJSONObject("thumbnail")
        ?.optString("source")?.takeIf { it.isNotBlank() }
    val pageUrl = root.optJSONObject("content_urls")
        ?.optJSONObject("desktop")?.optString("page") ?: ""
    return WikiSummary(
        title = root.optString("title"),
        description = root.optString("description"),
        extract = extract,
        thumbnailUrl = thumbnailUrl,
        pageUrl = pageUrl
    )
}

/** 联网取一条 Wikipedia 摘要。中文词先查中文维基再查英文维基，反之亦然。 */
suspend fun fetchWikipediaSummary(query: String): WikiSummary? =
    withContext(Dispatchers.IO) {
        val langs = if (isChineseQuery(query)) listOf("zh", "en") else listOf("en", "zh")
        for (lang in langs) {
            try {
                val connection =
                    URL(wikipediaSummaryUrl(query, lang)).openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                connection.setRequestProperty("User-Agent", "Textile/1.2.0")
                connection.setRequestProperty("Accept", "application/json")
                try {
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) continue
                    val text = connection.inputStream.bufferedReader().use { it.readText() }
                    parseWikipediaSummary(text)?.let { return@withContext it }
                } finally {
                    connection.disconnect()
                }
            } catch (_: Exception) {
                continue
            }
        }
        null
    }

/**
 * 从 Openverse 搜索结果里挑一张与搜索词相关的图。
 * 只接受标题与词完全相同、或任一标签与词完全相同的图片；
 * 标题只是“提到”这个词的图片（如“DNA 与石墨烯”）不算相关，
 * 避免放错图。没有符合的返回 null。纯函数，便于单元测试。
 */
fun pickRelevantImageUrl(jsonText: String, query: String): String? {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return null
    val results = JSONObject(jsonText).optJSONArray("results") ?: return null
    for (i in 0 until results.length()) {
        val obj = results.getJSONObject(i)
        val url = obj.optString("url").takeIf { it.isNotBlank() } ?: continue
        val title = obj.optString("title").trim().lowercase()
        val tagsArray = obj.optJSONArray("tags")
        val tags = ArrayList<String>()
        if (tagsArray != null) {
            for (j in 0 until tagsArray.length()) {
                tags.add(tagsArray.getJSONObject(j).optString("name").lowercase())
            }
        }
        if (title == q || tags.any { it == q }) return url
    }
    return null
}

/** 联网去 Openverse 按词搜一张相关的 CC 协议图片，搜不到返回 null。 */
suspend fun fetchOpenverseImageUrl(query: String): String? =
    withContext(Dispatchers.IO) {
        try {
            val keyword = URLEncoder.encode(query.trim().lowercase(), "UTF-8")
            val apiUrl = URL(
                "https://api.openverse.org/v1/images/?q=$keyword&page_size=10&license_type=all-cc"
            )
            val connection = apiUrl.openConnection() as HttpURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.setRequestProperty("User-Agent", "Textile/1.2.0")
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
                val text = connection.inputStream.bufferedReader().use { it.readText() }
                pickRelevantImageUrl(text, query)
            } finally {
                connection.disconnect()
            }
        } catch (_: Exception) {
            null
        }
    }

/**
 * 联网搜一个词：Wikipedia 有解释才算找到。
 * 配图优先用 Wikipedia 缩略图，没有才找 Openverse 相关图，都没有就不配图。
 * 中文词：中文名用维基标题，英文名和拼音留空；英文词：中英文名都用维基标题。
 * 解释过长时截到 800 字。找不到返回 null。
 */
suspend fun searchOnline(query: String): Term? {
    val q = query.trim()
    if (q.isEmpty()) return null
    val summary = fetchWikipediaSummary(q) ?: return null
    val imageUrl = summary.thumbnailUrl ?: fetchOpenverseImageUrl(q)
    val chinese = isChineseQuery(q)
    return Term(
        id = "online:" + q.lowercase(),
        nameZh = summary.title,
        nameEn = if (chinese) "" else summary.title,
        pinyin = "",
        category = Category.OTHER,
        tagline = summary.description,
        definition = summary.extract.take(800),
        features = emptyList(),
        uses = "",
        confusion = "",
        exampleEn = "",
        exampleZh = "",
        image = "",
        isOnline = true,
        source = "Wikipedia",
        imageUrl = imageUrl
    )
}
