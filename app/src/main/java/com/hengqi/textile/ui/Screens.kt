package com.hengqi.textile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hengqi.textile.data.Category
import kotlinx.coroutines.delay
import com.hengqi.textile.data.Term
import com.hengqi.textile.data.searchTerms
import com.hengqi.textile.ui.theme.IosColors

/** iOS 风格搜索框（圆角灰底 + 放大镜）。 */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(IosColors.SearchField)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = IosColors.SecondaryLabel,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = "搜索术语",
                    fontSize = 17.sp,
                    color = IosColors.SecondaryLabel
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 17.sp, color = IosColors.Label),
                cursorBrush = SolidColor(IosColors.Blue),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Text(
                text = "取消",
                fontSize = 17.sp,
                color = IosColors.Blue,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clickable { onValueChange("") }
            )
        }
    }
}

@Composable
fun HomeScreen(
    daily: Term,
    listState: LazyListState,
    onSearch: (String) -> Unit,
    onOpenTerm: (Term) -> Unit,
    onOpenCategory: (Category) -> Unit
) {
    var query by remember { mutableStateOf("") }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "Textile",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = IosColors.Label
            )
        }
        item {
            SearchField(
                value = query,
                onValueChange = {
                    query = it
                    if (it.isNotEmpty()) onSearch(it)
                }
            )
        }
        item {
            // 每日一词大卡片
            IosCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenTerm(daily) }) {
                Column {
                    Box {
                        AssetImage(
                            imageName = daily.image,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                        )
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xE6F2F2F7))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "每日一词",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IosColors.Label
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = IosColors.SecondaryLabel,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(18.dp)
                                .size(16.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = daily.nameZh,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            color = IosColors.Label
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = daily.nameEn,
                            fontSize = 24.sp,
                            color = IosColors.Label
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = daily.pinyin,
                            fontSize = 16.sp,
                            color = IosColors.SecondaryLabel
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = daily.tagline,
                            fontSize = 15.sp,
                            color = IosColors.SecondaryLabel
                        )
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CategoryCard(Category.FIBER, Modifier.weight(1f)) { onOpenCategory(Category.FIBER) }
                    CategoryCard(Category.FABRIC, Modifier.weight(1f)) { onOpenCategory(Category.FABRIC) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CategoryCard(Category.CRAFT, Modifier.weight(1f)) { onOpenCategory(Category.CRAFT) }
                    CategoryCard(Category.TESTING, Modifier.weight(1f)) { onOpenCategory(Category.TESTING) }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(category: Category, modifier: Modifier = Modifier, onClick: () -> Unit) {
    IosCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(18.dp)) {
            CategoryIcon(category = category, modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(14.dp))
            Text(
                text = category.nameZh,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                color = IosColors.Label
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = category.nameEn,
                fontSize = 15.sp,
                color = IosColors.SecondaryLabel
            )
        }
    }
}

@Composable
fun CategoryListScreen(
    listState: LazyListState,
    onOpenCategory: (Category) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "分类",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = IosColors.Label
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CategoryCard(Category.FIBER, Modifier.weight(1f)) { onOpenCategory(Category.FIBER) }
                    CategoryCard(Category.FABRIC, Modifier.weight(1f)) { onOpenCategory(Category.FABRIC) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CategoryCard(Category.CRAFT, Modifier.weight(1f)) { onOpenCategory(Category.CRAFT) }
                    CategoryCard(Category.TESTING, Modifier.weight(1f)) { onOpenCategory(Category.TESTING) }
                }
            }
        }
    }
}

@Composable
fun TermListScreen(
    title: String,
    listState: LazyListState,
    terms: List<Term>,
    emptyText: String,
    onBack: (() -> Unit)?,
    onOpenTerm: (Term) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = IosColors.Blue,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { onBack() }
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = title,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = IosColors.Label
                )
            }
        }
        if (terms.isEmpty()) {
            item {
                Text(
                    text = emptyText,
                    fontSize = 16.sp,
                    color = IosColors.SecondaryLabel,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp)
                )
            }
        } else {
            items(terms, key = { it.id }) { term ->
                TermRow(term = term) { onOpenTerm(term) }
            }
        }
    }
}

/** 联网搜索的状态：本地搜不到时才触发。 */
private sealed interface OnlineState {
    data object Idle : OnlineState
    data object Loading : OnlineState
    data class Found(val term: Term) : OnlineState
    data object NotFound : OnlineState
}

@Composable
fun SearchScreen(
    allTerms: List<Term>,
    query: String,
    onQueryChange: (String) -> Unit,
    listState: LazyListState,
    onBack: () -> Unit,
    onOpenTerm: (Term) -> Unit,
    onSearchOnline: suspend (String) -> Term?,
    onOnlineTermSaved: (Term) -> Unit
) {
    val results = remember(query, allTerms) { searchTerms(allTerms, query) }
    var onlineState by remember { mutableStateOf<OnlineState>(OnlineState.Idle) }
    // 本地搜不到才联网：等 500ms 防抖，搜到就存下来（下次断网也能看），
    // 搜不到就提示。本地一旦有了结果（包括刚存下来的），就不再联网。
    LaunchedEffect(query, results.isEmpty()) {
        if (query.isBlank() || results.isNotEmpty()) {
            onlineState = OnlineState.Idle
        } else {
            onlineState = OnlineState.Loading
            delay(500)
            val found = onSearchOnline(query)
            if (found != null) {
                onOnlineTermSaved(found)
                onlineState = OnlineState.Found(found)
            } else {
                onlineState = OnlineState.NotFound
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = IosColors.Blue,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "搜索",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = IosColors.Label
            )
        }
        Spacer(Modifier.height(16.dp))
        SearchField(value = query, onValueChange = onQueryChange)
        Spacer(Modifier.height(16.dp))
        if (results.isEmpty()) {
            when (val state = onlineState) {
                OnlineState.Idle -> {
                    Text(
                        text = "没有找到「$query」相关的术语",
                        fontSize = 16.sp,
                        color = IosColors.SecondaryLabel,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp)
                    )
                }
                OnlineState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "本地没有，正在联网搜索…",
                            fontSize = 16.sp,
                            color = IosColors.SecondaryLabel
                        )
                    }
                }
                is OnlineState.Found -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OnlineResultBadge(source = state.term.source)
                        TermRow(term = state.term) { onOpenTerm(state.term) }
                    }
                }
                OnlineState.NotFound -> {
                    Text(
                        text = "本地没有这个词，网上也没找到",
                        fontSize = 16.sp,
                        color = IosColors.SecondaryLabel,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.id }) { term ->
                    TermRow(term = term) { onOpenTerm(term) }
                }
            }
        }
    }
}

/** 联网搜索结果的标识：与本地词条一眼区分开。 */
@Composable
private fun OnlineResultBadge(source: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFEAF3FF))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "联网搜索结果",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = IosColors.Blue
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "来源：$source",
            fontSize = 14.sp,
            color = IosColors.SecondaryLabel
        )
    }
}

@Composable
fun TermDetailScreen(
    term: Term,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val speaker = rememberSpeaker()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = IosColors.Blue,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onBack() }
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = if (isFavorite) "取消收藏" else "收藏",
                    tint = if (isFavorite) Color(0xFFFF9500) else IosColors.SecondaryLabel,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onToggleFavorite() }
                )
            }
        }
        item {
            TermImage(
                term = term,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }
        if (term.isOnline) {
            item { OnlineResultBadge(source = term.source) }
        }
        item {
            Column {
                Text(
                    text = term.nameZh,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = IosColors.Label
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val subTitle = listOf(term.nameEn, term.pinyin)
                        .filter { it.isNotBlank() }.joinToString(" · ")
                    if (subTitle.isNotBlank()) {
                        Text(
                            text = subTitle,
                            fontSize = 19.sp,
                            color = IosColors.SecondaryLabel
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(IosColors.SearchField)
                            .clickable { speaker.speak(term.nameEn.ifBlank { term.nameZh }) }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "朗读英文名",
                            tint = IosColors.Blue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(IosColors.Card)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = term.category.nameZh,
                            fontSize = 13.sp,
                            color = IosColors.SecondaryLabel
                        )
                    }
                }
                if (term.tagline.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = term.tagline,
                        fontSize = 16.sp,
                        color = IosColors.SecondaryLabel
                    )
                }
            }
        }
        item { DetailCard(title = "详细解释", body = term.definition) }
        if (term.features.isNotEmpty()) {
        item {
            IosCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    DetailTitle("主要特点")
                    Spacer(Modifier.height(10.dp))
                    term.features.forEach { feature ->
                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                            Text(
                                text = "•",
                                fontSize = 16.sp,
                                color = IosColors.Blue
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = feature,
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                color = IosColors.Label
                            )
                        }
                    }
                }
            }
        }
        }
        if (term.uses.isNotBlank()) {
            item { DetailCard(title = "常见用途", body = term.uses) }
        }
        if (term.confusion.isNotBlank()) {
            item { DetailCard(title = "易混淆对比", body = term.confusion) }
        }
        if (term.exampleEn.isNotBlank()) {
        item {
            IosCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DetailTitle("英文例句")
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(IosColors.Background)
                                .clickable { speaker.speak(term.exampleEn) }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "朗读例句",
                                tint = IosColors.Blue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = term.exampleEn,
                        fontSize = 17.sp,
                        lineHeight = 25.sp,
                        color = IosColors.Label
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = term.exampleZh,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = IosColors.SecondaryLabel
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun DetailTitle(title: String) {
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = IosColors.SecondaryLabel
    )
}

@Composable
private fun DetailCard(title: String, body: String) {
    IosCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailTitle(title)
            Spacer(Modifier.height(10.dp))
            Text(
                text = body,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = IosColors.Label
            )
        }
    }
}
