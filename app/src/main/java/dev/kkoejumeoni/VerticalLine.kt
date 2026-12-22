package dev.kkoejumeoni

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.text.BreakIterator

/** 이모지처럼 여러 코드로 된 글자도 한 칸으로 센다. */
internal fun glyphs(text: String): List<String> {
    val it = BreakIterator.getCharacterInstance()
    it.setText(text)
    val out = ArrayList<String>()
    var from = it.first()
    var to = it.next()
    while (to != BreakIterator.DONE) {
        out += text.substring(from, to)
        from = to
        to = it.next()
    }
    return out
}

/**
 * 세로쓰기 줄 나누기. 한 줄에 [max]칸까지, 띄어쓰기는 반 칸으로 세고 낱말은 되도록 자르지 않는다.
 * 마지막 줄에 한 글자만 남는 일이 없도록 줄 수를 먼저 정하고 고르게 나눈다. 글에 줄바꿈이 있으면 거기서는 꼭 바꾼다.
 */
internal fun verticalColumns(text: String, max: Int): List<String> = text.split('\n').flatMap { columnsOf(it, max) }

private fun columnsOf(text: String, max: Int): List<String> {
    val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .flatMap { word -> glyphs(word).chunked(max).map { it.joinToString("") } }
    if (words.isEmpty()) return emptyList()

    fun pack(limit: Float): List<String> {
        val columns = ArrayList<String>()
        var used = 0f
        for (word in words) {
            val size = glyphs(word).size.toFloat()
            if (columns.isNotEmpty() && used + .5f + size <= limit) {
                columns[columns.lastIndex] += " $word"
                used += .5f + size
            } else {
                columns += word
                used = size
            }
        }
        return columns
    }

    val fewest = pack(max.toFloat()).size
    var limit = max.toFloat()
    while (limit > 1f && pack(limit - .5f).size == fewest) limit -= .5f
    return pack(limit)
}

/** 쪽지에 크게 적을 때의 글자 크기. 글자 크기 설정과 무관하게 쪽지 폭에 맞춘다. */
private fun slipSize(columns: Int): Dp = when {
    columns <= 2 -> 42.dp
    columns == 3 -> 38.dp
    columns == 4 -> 32.dp
    else -> 24.dp
}

/** 줄 사이. 글자 크기에 대한 비율. */
private const val GAP = .36f

internal fun verticalWidth(columns: Int, size: Dp): Dp = size * (columns + (columns - 1) * GAP)

/** 오른쪽에서 왼쪽으로 읽는 세로쓰기. [sizeFor]는 줄 수에 맞는 글자 크기. */
@Composable
fun VerticalLine(text: String, color: Color, modifier: Modifier = Modifier, maxPerColumn: Int = 8, sizeFor: (columns: Int) -> Dp = ::slipSize) {
    val columns = remember(text, maxPerColumn) { verticalColumns(text, maxPerColumn) }
    val size = sizeFor(columns.size)
    val fontSize = with(LocalDensity.current) { size.toSp() }
    val style = TextStyle(
        fontFamily = SongMyung, fontSize = fontSize, lineHeight = fontSize, color = color, textAlign = TextAlign.Center,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )
    Row(
        modifier.clearAndSetSemantics { contentDescription = text.replace('\n', ' ') },
        horizontalArrangement = Arrangement.spacedBy(size * GAP),
        verticalAlignment = Alignment.Top,
    ) {
        for (column in columns.asReversed()) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            for (glyph in glyphs(column)) when (glyph) {
                " " -> Spacer(Modifier.height(size * .5f))
                // 쉼표와 마침표는 칸의 오른쪽 위에 놓는 것이 세로쓰기 관례다
                // 부호는 글자 상자의 아래쪽에 있으므로, 반 칸 안에 가두면 잘려서 보이지 않는다
                ",", "." -> Box(Modifier.height(size * .5f).width(size), Alignment.TopEnd) {
                    Text(glyph, Modifier.wrapContentHeight(Alignment.Top, unbounded = true).offset(y = -size * .5f), style = style)
                }
                else -> Box(Modifier.height(size * 1.1f).width(size), Alignment.Center) { Text(glyph, style = style, softWrap = false) }
            }
        }
    }
}
