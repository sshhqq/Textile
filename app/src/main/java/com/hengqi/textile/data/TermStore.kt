package com.hengqi.textile.data

import android.content.Context

/** 从 assets 加载词条数据（离线可用）。 */
object TermRepository {

    @Volatile
    private var cache: List<Term>? = null

    fun load(context: Context): List<Term> {
        cache?.let { return it }
        val text = context.assets.open("terms.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val terms = parseTerms(text)
        cache = terms
        return terms
    }
}

/** 收藏存储：SharedPreferences 保存收藏的词条 id 集合。 */
class FavoritesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun save(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    companion object {
        private const val PREFS_NAME = "textile_favorites"
        private const val KEY_FAVORITES = "favorite_ids"
    }
}
