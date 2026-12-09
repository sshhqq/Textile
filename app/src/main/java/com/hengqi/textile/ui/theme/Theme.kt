package com.hengqi.textile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** iOS 设计语言配色：浅灰背景、白卡片、系统蓝点缀。 */
object IosColors {
    val Background = Color(0xFFF2F2F7)
    val Card = Color(0xFFFFFFFF)
    val SearchField = Color(0xFFE3E3E8)
    val Label = Color(0xFF1C1C1E)
    val SecondaryLabel = Color(0xFF8E8E93)
    val TertiaryLabel = Color(0xFFC7C7CC)
    val Blue = Color(0xFF007AFF)
    val Red = Color(0xFFFF3B30)
    val Separator = Color(0xFFE5E5EA)
    val TabBar = Color(0xE6F9F9F9)
}

private val LightScheme = lightColorScheme(
    primary = IosColors.Blue,
    onPrimary = Color.White,
    background = IosColors.Background,
    onBackground = IosColors.Label,
    surface = IosColors.Card,
    onSurface = IosColors.Label,
    onSurfaceVariant = IosColors.SecondaryLabel,
    outline = IosColors.Separator
)

@Composable
fun TextileTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightScheme, content = content)
}
