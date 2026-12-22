package dev.kkoejumeoni

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class Palette(
    /** 박물관 도록의 회색 배경지. 어두운 모드에서는 완전한 검정. */
    val backdrop: Color,
    val ink: Color,
    val quiet: Color,
    val field: Color,
    val line: Color,
    val dark: Boolean,
)

private val Light = Palette(Color(0xFFDFDEE4), Color(0xFF17161A), Color(0xFF5B5963), Color.White, Color(0xFFC6C4CE), false)
private val Dark = Palette(Color.Black, Color(0xFFF2F1F4), Color(0xFF9F9DA8), Color(0xFF1D1C21), Color(0xFF34323A), true)

/** 첫 화면 전체를 싼 보자기. 조각은 이 천 위에 이어 붙이므로 어느 안감과도 같으면 안 된다. */
val Wrapper = Color(0xFF1B2F66)

/** 쪽지. 종이는 어두운 모드에서도 희다. */
val Paper = Color(0xFFFBFBFA)
val PaperInk = Color(0xFF17161A)
val PaperQuiet = Color(0xFF5B5963)

/** 조각과 조각을 이은 솔기. 비슷한 색끼리 붙어도 경계가 보인다. */
val Seam = Paper.copy(alpha = .45f)

val LocalPalette = staticCompositionLocalOf { Light }

val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold),
)
val SongMyung = FontFamily(Font(R.font.songmyung))

private fun type(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Pretendard, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

object Type {
    val hero = type(27, 38, FontWeight.Bold)
    val title = type(24, 32, FontWeight.Bold)
    val section = type(17, 24, FontWeight.Bold)
    val body = type(17, 28)
    val button = type(17, 24, FontWeight.SemiBold)
    val small = type(14, 21)
}

@Composable
fun KkoeTheme(content: @Composable () -> Unit) {
    val palette = if (isSystemInDarkTheme()) Dark else Light
    val scheme = if (palette.dark) {
        darkColorScheme(primary = palette.ink, onPrimary = palette.backdrop, surface = palette.field, onSurface = palette.ink, surfaceContainerHigh = palette.field)
    } else {
        lightColorScheme(primary = palette.ink, onPrimary = Color.White, surface = palette.field, onSurface = palette.ink, surfaceContainerHigh = palette.field)
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(
            LocalPalette provides palette,
            LocalTextStyle provides Type.body.copy(color = palette.ink),
            LocalTextSelectionColors provides TextSelectionColors(palette.ink, palette.ink.copy(alpha = .2f)),
            content = content,
        )
    }
}

/** 안감 색 위에 올릴 글자색. */
fun onCloth(cloth: Color): Color = if (cloth.luminance() > .28f) PaperInk else Color.White

/**
 * 안드로이드는 한글을 낱말 중간에서 줄바꿈한다. 글자 사이에 보이지 않는 이음표를 넣어 띄어쓰기에서만 끊기게 한다.
 * 아주 긴 낱말은 화면 밖으로 나가지 않도록 그대로 둔다.
 */
fun String.keepWords(): String = split('\n').joinToString("\n") { line ->
    line.split(' ').joinToString(" ") { word ->
        if (word.length > 12 || word.any { it.isSurrogate() }) word else word.toList().joinToString("\u2060")
    }
}
