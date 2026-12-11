package com.hengqi.textile.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * 联网搜到的词条存在 App 内部文件里（online_terms.json），
 * 下次搜同一个词直接用保存的结果，断网也能看。
 * 只存联网词条，本地 500 词仍在 assets/terms.json 里。
 */
object OnlineTermStore {

    private const val FILE_NAME = "online_terms.json"

    /** 读出已保存的联网词条，文件不存在或损坏时返回空列表。 */
    fun load(context: Context): List<Term> {
        return runCatching {
            val text = context.openFileInput(FILE_NAME)
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            parse(text)
        }.getOrDefault(emptyList())
    }

    /**
     * 保存一条联网词条（按 id 去重），返回保存后的全部联网词条。
     * 写文件失败时返回原列表，不抛异常、不影响正常使用。
     */
    fun save(context: Context, existing: List<Term>, term: Term): List<Term> {
        if (existing.any { it.id == term.id }) return existing
        val updated = existing + term
        runCatching {
            context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use {
                it.write(serialize(updated).toByteArray(Charsets.UTF_8))
            }
        }.onFailure { return existing }
        return updated
    }

    /** 序列化联网词条列表。纯函数，便于单元测试。 */
    fun serialize(terms: List<Term>): String {
        val array = JSONArray()
        for (term in terms) {
            val obj = JSONObject()
            obj.put("id", term.id)
            obj.put("nameZh", term.nameZh)
            obj.put("nameEn", term.nameEn)
            obj.put("pinyin", term.pinyin)
            obj.put("category", term.category.key)
            obj.put("tagline", term.tagline)
            obj.put("definition", term.definition)
            obj.put("imageUrl", term.imageUrl ?: "")
            obj.put("source", term.source)
            array.put(obj)
        }
        return JSONObject().put("terms", array).toString()
    }

    /** 解析保存的联网词条。纯函数，便于单元测试。 */
    fun parse(jsonText: String): List<Term> {
        val result = ArrayList<Term>()
        val array = JSONObject(jsonText).optJSONArray("terms") ?: return result
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Term(
                    id = obj.getString("id"),
                    nameZh = obj.optString("nameZh"),
                    nameEn = obj.optString("nameEn"),
                    pinyin = obj.optString("pinyin"),
                    category = Category.fromKey(obj.optString("category")),
                    tagline = obj.optString("tagline"),
                    definition = obj.optString("definition"),
                    features = emptyList(),
                    uses = "",
                    confusion = "",
                    exampleEn = "",
                    exampleZh = "",
                    image = "",
                    isOnline = true,
                    source = obj.optString("source"),
                    imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() }
                )
            )
        }
        return result
    }
}
