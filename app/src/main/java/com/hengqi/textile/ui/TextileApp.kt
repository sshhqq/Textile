package com.hengqi.textile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hengqi.textile.data.Category
import com.hengqi.textile.data.FavoritesStore
import com.hengqi.textile.data.OnlineTermStore
import com.hengqi.textile.data.searchOnline
import com.hengqi.textile.data.Term
import com.hengqi.textile.data.TermRepository
import com.hengqi.textile.data.dailyTerm
import com.hengqi.textile.ui.theme.IosColors
import java.time.LocalDate

private sealed interface Screen {
    data object Home : Screen
    data object Categories : Screen
    data object Favorites : Screen
    data class CategoryTerms(val category: Category) : Screen
    data class Search(val initialQuery: String) : Screen
    data class Detail(val term: Term) : Screen
}

private enum class Tab(val label: String, val icon: ImageVector) {
    HOME("首页", Icons.Filled.Home),
    CATEGORIES("分类", Icons.Filled.GridView),
    FAVORITES("收藏", Icons.Filled.Bookmark)
}

@Composable
fun TextileApp() {
    val context = LocalContext.current
    val terms = remember { TermRepository.load(context) }
    // 以前联网搜到并存下来的词条：和本地 500 词一起参与搜索/收藏/详情，
    // 但每日一词只从本地 500 词里轮换。
    var onlineTerms by remember { mutableStateOf(OnlineTermStore.load(context)) }
    val allTerms = remember(terms, onlineTerms) { terms + onlineTerms }
    val favoritesStore = remember { FavoritesStore(context) }
    var favoriteIds by remember { mutableStateOf(favoritesStore.load()) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    // 记录进入详情/列表前的页面，返回时回到原处
    var backStack by remember { mutableStateOf<List<Screen>>(emptyList()) }
    // 各列表的滚动状态提升到这里按 key 保存：页面切换时屏幕会重建，
    // 传回同一个 LazyListState 才能恢复滚动位置（分类按类别分别保存，不串位）
    val listStates = remember { mutableMapOf<String, LazyListState>() }
    fun listState(key: String): LazyListState = listStates.getOrPut(key) { LazyListState() }
    // 搜索词同样提升保存，从详情返回搜索页时结果和滚动位置才对得上
    var searchQuery by remember { mutableStateOf("") }

    fun navigate(to: Screen) {
        backStack = backStack + screen
        screen = to
    }

    fun goBack() {
        val previous = backStack.lastOrNull()
        if (previous != null) {
            backStack = backStack.dropLast(1)
            screen = previous
        } else {
            screen = Screen.Home
        }
    }

    fun switchTab(tab: Tab) {
        backStack = emptyList()
        screen = when (tab) {
            Tab.HOME -> Screen.Home
            Tab.CATEGORIES -> Screen.Categories
            Tab.FAVORITES -> Screen.Favorites
        }
    }

    // 系统返回键/侧滑手势：有上一页时回到上一页，只有在标签根页面才退出 App
    BackHandler(enabled = backStack.isNotEmpty()) { goBack() }

    val currentTab = when (screen) {
        Screen.Home -> Tab.HOME
        Screen.Categories, is Screen.CategoryTerms -> Tab.CATEGORIES
        Screen.Favorites -> Tab.FAVORITES
        is Screen.Search, is Screen.Detail -> null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.Background)
            .statusBarsPadding()
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300)))
                    .togetherWith(slideOutHorizontally(tween(300)) { -it / 4 } + fadeOut(tween(300)))
            },
            label = "screenTransition"
        ) { current ->
            when (current) {
                Screen.Home -> HomeScreen(
                    daily = dailyTerm(terms, LocalDate.now().toEpochDay()),
                    listState = listState("home"),
                    onSearch = { query ->
                        searchQuery = query
                        navigate(Screen.Search(query))
                    },
                    onOpenTerm = { term -> navigate(Screen.Detail(term)) },
                    onOpenCategory = { category -> navigate(Screen.CategoryTerms(category)) }
                )
                Screen.Categories -> CategoryListScreen(
                    listState = listState("categories"),
                    onOpenCategory = { category -> navigate(Screen.CategoryTerms(category)) }
                )
                Screen.Favorites -> TermListScreen(
                    title = "收藏",
                    listState = listState("favorites"),
                    terms = allTerms.filter { it.id in favoriteIds },
                    emptyText = "还没有收藏的术语\n在词条页点右上角星星收藏",
                    onBack = null,
                    onOpenTerm = { term -> navigate(Screen.Detail(term)) }
                )
                is Screen.CategoryTerms -> TermListScreen(
                    title = current.category.nameZh,
                    listState = listState("category:${current.category.name}"),
                    terms = terms.filter { it.category == current.category },
                    emptyText = "这个分类暂时没有词条",
                    onBack = { goBack() },
                    onOpenTerm = { term -> navigate(Screen.Detail(term)) }
                )
                is Screen.Search -> SearchScreen(
                    allTerms = allTerms,
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    listState = listState("search"),
                    onBack = { goBack() },
                    onOpenTerm = { term -> navigate(Screen.Detail(term)) },
                    onSearchOnline = { query -> searchOnline(query) },
                    onOnlineTermSaved = { term ->
                        onlineTerms = OnlineTermStore.save(context, onlineTerms, term)
                    }
                )
                is Screen.Detail -> TermDetailScreen(
                    term = current.term,
                    isFavorite = current.term.id in favoriteIds,
                    onToggleFavorite = {
                        favoriteIds = if (current.term.id in favoriteIds) {
                            favoriteIds - current.term.id
                        } else {
                            favoriteIds + current.term.id
                        }
                        favoritesStore.save(favoriteIds)
                    },
                    onBack = { goBack() }
                )
            }
        }

        // 底部毛玻璃感标签栏
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(IosColors.TabBar)
                .navigationBarsPadding()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(IosColors.Separator)
                )
                Row(modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)) {
                    Tab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { switchTab(tab) }
                                .padding(vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) IosColors.Blue else IosColors.SecondaryLabel,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) IosColors.Blue else IosColors.SecondaryLabel
                            )
                        }
                    }
                }
            }
        }
    }
}
