package com.hengqi.textile.ui

import android.graphics.BitmapFactory
import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hengqi.textile.data.Category
import com.hengqi.textile.data.Term
import com.hengqi.textile.ui.theme.IosColors
import java.util.Locale

/** 从 assets/images 加载配图；加载失败时显示浅灰占位。 */
@Composable
fun AssetImage(imageName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap = remember(imageName) {
        runCatching {
            context.assets.open("images/$imageName.b64").use { input ->
                val encoded = input.readBytes().toString(Charsets.US_ASCII)
                val bytes = android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(Color(0xFFE9EDE8)))
    }
}

/**
 * 词条配图：联网词条用 imageUrl（Coil 加载，失败显示浅灰占位），
 * 本地词条用 assets 配图，什么都没有时显示浅灰占位。
 */
@Composable
fun TermImage(term: Term, modifier: Modifier = Modifier) {
    val imageUrl = term.imageUrl
    if (!imageUrl.isNullOrBlank()) {
        var failed by remember(term.id) { mutableStateOf(false) }
        if (failed) {
            Box(modifier = modifier.background(Color(0xFFE9EDE8)))
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier,
                onError = { failed = true }
            )
        }
    } else if (term.image.isNotBlank()) {
        AssetImage(imageName = term.image, modifier = modifier)
    } else {
        Box(modifier = modifier.background(Color(0xFFE9EDE8)))
    }
}

/** iOS 风格白色圆角卡片，点按时轻微缩放。 */
@Composable
fun IosCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        label = "cardScale"
    )
    var cardModifier = modifier
        .scale(scale)
        .clip(RoundedCornerShape(24.dp))
        .background(IosColors.Card)
    if (onClick != null) {
        cardModifier = cardModifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    }
    Box(modifier = cardModifier) { content() }
}

/** 分类线性图标（Canvas 自绘，与效果图一致的细线条风格）。 */
@Composable
fun CategoryIcon(category: Category, modifier: Modifier = Modifier) {
    val tint = when (category) {
        Category.FIBER -> Color(0xFFE3EDF5)
        Category.FABRIC -> Color(0xFFF5EEDD)
        Category.CRAFT -> Color(0xFFE4F0E2)
        Category.TESTING -> Color(0xFFECE7F7)
        Category.OTHER -> Color(0xFFE9EDE8)
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.62f)) {
            val stroke = Stroke(width = size.minDimension * 0.045f, cap = StrokeCap.Round)
            val ink = Color(0xFF2C2C3A)
            val w = size.width
            val h = size.height
            when (category) {
                Category.FIBER -> {
                    // 三根飘动的纤维丝
                    for (i in 0..2) {
                        val y0 = h * (0.28f + i * 0.2f)
                        val path = Path().apply {
                            moveTo(w * 0.08f, y0)
                            cubicTo(w * 0.35f, y0 - h * 0.22f, w * 0.6f, y0 + h * 0.22f, w * 0.92f, y0 - h * 0.12f)
                        }
                        drawPath(path, ink, style = stroke)
                    }
                }
                Category.FABRIC -> {
                    // 飘动的布面
                    val path = Path().apply {
                        moveTo(w * 0.15f, h * 0.25f)
                        cubicTo(w * 0.4f, h * 0.1f, w * 0.6f, h * 0.35f, w * 0.85f, h * 0.2f)
                        lineTo(w * 0.85f, h * 0.65f)
                        cubicTo(w * 0.6f, h * 0.8f, w * 0.4f, h * 0.55f, w * 0.15f, h * 0.7f)
                        close()
                    }
                    drawPath(path, ink, style = stroke)
                    val wave = Path().apply {
                        moveTo(w * 0.15f, h * 0.48f)
                        cubicTo(w * 0.4f, h * 0.35f, w * 0.6f, h * 0.58f, w * 0.85f, h * 0.43f)
                    }
                    drawPath(wave, ink, style = stroke)
                }
                Category.CRAFT -> {
                    // 线轴
                    drawLine(ink, Offset(w * 0.3f, h * 0.15f), Offset(w * 0.7f, h * 0.15f), stroke.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.3f, h * 0.85f), Offset(w * 0.7f, h * 0.85f), stroke.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.38f, h * 0.15f), Offset(w * 0.38f, h * 0.85f), stroke.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.62f, h * 0.15f), Offset(w * 0.62f, h * 0.85f), stroke.width, StrokeCap.Round)
                    for (i in 0..3) {
                        val y = h * (0.32f + i * 0.12f)
                        drawLine(ink, Offset(w * 0.38f, y), Offset(w * 0.62f, y), stroke.width * 0.8f, StrokeCap.Round)
                    }
                    // 垂下的线头
                    val thread = Path().apply {
                        moveTo(w * 0.62f, h * 0.55f)
                        cubicTo(w * 0.85f, h * 0.6f, w * 0.8f, h * 0.85f, w * 0.92f, h * 0.9f)
                    }
                    drawPath(thread, ink, style = stroke)
                }
                Category.TESTING -> {
                    // 放大镜看织物
                    drawCircle(
                        color = ink,
                        radius = w * 0.3f,
                        center = Offset(w * 0.42f, h * 0.42f),
                        style = stroke
                    )
                    drawLine(
                        ink,
                        Offset(w * 0.64f, h * 0.64f),
                        Offset(w * 0.88f, h * 0.88f),
                        stroke.width * 1.6f,
                        StrokeCap.Round
                    )
                    // 镜内经纬线
                    drawLine(ink, Offset(w * 0.3f, h * 0.42f), Offset(w * 0.54f, h * 0.42f), stroke.width * 0.8f, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.42f, h * 0.3f), Offset(w * 0.42f, h * 0.54f), stroke.width * 0.8f, StrokeCap.Round)
                }
                Category.OTHER -> {
                    // 地球（联网来源）
                    drawCircle(
                        color = ink,
                        radius = w * 0.3f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = stroke
                    )
                    drawLine(ink, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.8f, h * 0.5f), stroke.width * 0.8f, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.5f, h * 0.2f), Offset(w * 0.5f, h * 0.8f), stroke.width * 0.8f, StrokeCap.Round)
                }
            }
        }
    }
}

/** 词条列表行：缩略图 + 中英文名 + 分类标签 + 箭头。 */
@Composable
fun TermRow(term: Term, onClick: () -> Unit) {
    IosCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TermImage(
                term = term,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = term.nameZh,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IosColors.Label
                )
                Text(
                    text = "${term.nameEn} · ${term.pinyin}",
                    fontSize = 14.sp,
                    color = IosColors.SecondaryLabel
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(IosColors.Background)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = term.category.nameZh,
                    fontSize = 12.sp,
                    color = IosColors.SecondaryLabel
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = IosColors.TertiaryLabel,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/** 英文朗读（系统 TTS）。 */
class Speaker(context: android.content.Context) {
    private var engine: TextToSpeech? = null
    private var ready = false

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = engine?.setLanguage(Locale.US)
                ready = result != null &&
                    result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    fun speak(text: String) {
        if (ready) {
            engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "textile-tts")
        }
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    DisposableEffect(speaker) {
        onDispose { speaker.shutdown() }
    }
    return speaker
}
