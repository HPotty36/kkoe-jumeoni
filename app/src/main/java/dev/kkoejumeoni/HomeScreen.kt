package dev.kkoejumeoni

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kkoejumeoni.update.UpdateLine
import dev.kkoejumeoni.update.UpdateState
import dev.kkoejumeoni.update.release
import kotlin.math.roundToInt

internal const val OPENING_WORDS = "급하지 않으면\n열지 말고,\n급하면 열라."

/** 화면 가장자리에서 글과 종이까지. 쪽지 화면과 같다. */
private val Edge = 20.dp

/** 이보다 넓은 조각에는 주머니를 크게 놓는다. */
private val Wide = 300.dp

/** 조각의 쪽지 한 줄에 들어가는 글자 수. */
private const val LABEL_MAX = 9

/** 한 줄에 놓을 조각 수. 글자를 키우면 조각도 넓어지도록 칸을 줄인다. 조금 키운 정도로는 바꾸지 않는다. */
internal fun patchColumns(width: Dp, fontScale: Float): Int =
    (width / (156.dp * (fontScale * .85f).coerceAtLeast(1f))).toInt().coerceIn(1, 5)

/** 조각보처럼 줄마다 조각 수를 하나씩 달리해서, 몇 개든 빈칸 없이 채운다. */
internal fun <T> patchRows(patches: List<T>, columns: Int): List<List<T>> {
    val n = patches.size
    val fewest = (n + columns - 1) / columns
    val rows = if (columns == 1) n else maxOf(fewest, (n / (columns - 1 / 3f)).roundToInt())
    return List(rows) { patches.subList(it * n / rows, (it + 1) * n / rows) }
}

/** 이름표 [label]이 차지하고 남은 자리에 맞춘 주머니 크기. 이름표가 아주 넓으면 주머니를 조금 가린다. */
internal fun pouchSize(width: Dp, label: Dp): Dp {
    val largest = if (width >= Wide) 156.dp else minOf(width * .6f, 150.dp)
    return minOf(largest, width - label - labelEnd(width) - 8.dp).coerceAtLeast(76.dp)
}

private fun labelEnd(width: Dp) = if (width >= Wide) Edge else 10.dp

/** 첫 화면. 보자기 위에 쪽지 한 장과, 주머니마다 제 안감 색 조각을 이어 붙인 조각보. */
@Composable
fun HomeScreen(own: List<Pouch>, lastOpened: Map<String, Long>, onOpen: (Pouch) -> Unit, onWrap: () -> Unit, onRecord: () -> Unit, onAbout: () -> Unit, update: UpdateState) {
    val on = onCloth(Wrapper)
    CompositionLocalProvider(LocalContentColor provides on) {
        Column(Modifier.fillMaxSize().background(Wrapper).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            TopBar(null, on, "꾀주머니") { TextAction("기록", on, onClick = onRecord) }
            BoxWithConstraints(Modifier.weight(1f)) {
                val width = maxWidth
                val flat = maxHeight < 480.dp && width >= 480.dp
                val columns = patchColumns(width, LocalDensity.current.fontScale)

                fun LazyListScope.patchwork(pouches: List<Pouch>) {
                    val rows = patchRows(pouches, columns)
                    itemsIndexed(rows, key = { _, row -> row.first().id }) { i, row ->
                        val dated = row.any { it.id in lastOpened }
                        Row(Modifier.height(IntrinsicSize.Min).seams(row.size, last = i == rows.lastIndex)) {
                            for (pouch in row) Patch(pouch, lastOpened[pouch.id], dated, width / row.size, { onOpen(pouch) }, Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }

                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                ) {
                    item { OpeningSlip(width, flat) }
                    if (update.release != null) item { UpdateLine(update, on, onAbout, Modifier.padding(top = 12.dp)) }
                    item { Section("내가 싼 주머니", on) { if (own.isNotEmpty()) TextAction("새로 싸기", on, onClick = onWrap) } }
                    if (own.isEmpty()) item { FirstPouch(on, onWrap) } else patchwork(own)
                    item { Section("미리 싸 둔 주머니", on) }
                    patchwork(builtInPouches)
                    item { HelpLines(on, on.copy(alpha = .82f), Modifier.widthIn(max = 600.dp).padding(start = Edge, end = Edge, top = 36.dp)) }
                    item { TextAction("이 앱에 대해", on.copy(alpha = .82f), Modifier.padding(start = Edge).offset(x = (-14).dp), onAbout) }
                }
            }
        }
    }
}

/** 주머니에 든 쪽지와 같은 종이에 적은 첫 문장. [flat]이면 낱말마다 줄을 바꿔 낮게 적는다. */
@Composable
private fun OpeningSlip(width: Dp, flat: Boolean) {
    val paper = Modifier.padding(start = Edge, end = Edge, top = 8.dp).widthIn(max = 560.dp).fillMaxWidth().paper().padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 22.dp)
    val words = @Composable { modifier: Modifier ->
        // 출처가 왼쪽에 있어도 문장을 먼저 읽는다
        VerticalLine(if (flat) OPENING_WORDS.replace(' ', '\n') else OPENING_WORDS, PaperInk, modifier.semantics { heading(); traversalIndex = -1f }) { 28.dp }
    }
    val source = @Composable { modifier: Modifier ->
        Text("조조가 봉한 계책을\n맡기며 한 말.\n삼국지연의 50회".keepWords(), modifier, style = Type.small, color = PaperQuiet)
    }
    // 글자를 많이 키우거나 창이 좁으면 문장 옆에 출처가 들어갈 자리가 없다. 208dp는 여백과 문장, 104dp는 출처의 가장 긴 줄
    if (width < 208.dp + 104.dp * LocalDensity.current.fontScale) Column(paper.semantics { isTraversalGroup = true }) {
        words(Modifier.align(Alignment.End))
        source(Modifier.padding(top = 18.dp))
    } else Row(paper.semantics { isTraversalGroup = true }, verticalAlignment = Alignment.Bottom) {
        source(Modifier.weight(1f).padding(end = 16.dp))
        words(Modifier)
    }
}

@Composable
private fun Section(text: String, color: Color, action: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = Edge, end = 6.dp, top = 18.dp).heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f).semantics { heading() }, style = Type.section, color = color)
        action()
    }
}

/** 아직 싼 것이 없을 때. 미리 싸 둔 주머니가 멀리 밀리지 않도록 낮게 둔다. */
@Composable
private fun FirstPouch(on: Color, onWrap: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = "새 주머니 싸기", role = Role.Button, onClick = onWrap).padding(horizontal = Edge, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 아직 천을 고르지 않아서 시침질한 윤곽뿐이다
        Canvas(Modifier.size(80.dp)) {
            pouchSpace(size.width) {
                drawPouchOutline(on, Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))))
                drawLine(on, Offset(100f, 112f), Offset(100f, 144f), 3f)
                drawLine(on, Offset(84f, 128f), Offset(116f, 128f), 3f)
            }
        }
        Column(Modifier.padding(start = 20.dp)) {
            Text("새로 싸기", style = Type.button, color = on)
            Text("멀쩡한 날에 하나 싸 두세요. 급할 때는 꾀가 잘 안 떠오릅니다.".keepWords(), Modifier.padding(top = 4.dp), style = Type.small, color = on.copy(alpha = .82f))
        }
    }
}

/**
 * 조각 하나. 누르면 이 안감 색이 화면이 된다. 언제 여는지는 솔기에 끼운 쪽지에 적는다.
 * [dated]는 같은 줄에 연 날짜를 적을 조각이 있는지. 있으면 모두 자리를 비워 주머니 높이를 맞춘다.
 */
@Composable
private fun Patch(pouch: Pouch, last: Long?, dated: Boolean, width: Dp, onClick: () -> Unit, modifier: Modifier) {
    val cloth = pouch.look.lining
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val focused by touch.collectIsFocusedAsState()
    val lines = remember(pouch.whenText) { verticalColumns(pouch.whenText, LABEL_MAX).size }
    // 글자 크기 설정을 따른다. 줄이 많으면 주머니를 다 가리지 않게 줄인다
    val glyph = with(LocalDensity.current) { if (lines <= 3) 20.sp.toDp() else 16.sp.toDp() }
    val label = verticalWidth(lines, glyph) + 12.dp
    val size = pouchSize(width, label)
    Column(
        modifier.background(cloth)
            .drawWithContent { drawContent(); if (pressed || focused) 3.dp.toPx().let { drawRect(Paper, Offset(it / 2, it / 2), Size(this.size.width - it, this.size.height - it), style = Stroke(it)) } }
            .clickable(touch, LocalIndication.current, onClickLabel = "열어 보기", role = Role.Button, onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 176.dp)) {
            // 이름표를 뺀 자리의 가운데
            PouchPicture(pouch.look, size, Modifier.align(Alignment.BottomStart).padding(start = ((width - labelEnd(width) - label - size) / 2).coerceAtLeast(6.dp)))
            Box(Modifier.align(Alignment.TopEnd).padding(end = labelEnd(width)).background(Paper).padding(start = 6.dp, end = 6.dp, top = 18.dp, bottom = 14.dp)) {
                VerticalLine(pouch.whenText, PaperInk, maxPerColumn = LABEL_MAX) { glyph }
            }
        }
        if (dated) Text(if (last == null) "" else "${shortDate(last)}에 열었음", Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 10.dp), style = Type.small, color = onCloth(cloth))
        else Spacer(Modifier.height(14.dp))
    }
}

/** 조각이 맞닿은 곳에만 긋는 솔기. 화면 가장자리에는 긋지 않는다. */
private fun Modifier.seams(patches: Int, last: Boolean) = drawWithContent {
    drawContent()
    val width = 1.dp.toPx()
    drawRect(Seam, Offset.Zero, Size(size.width, width))
    for (i in 1 until patches) drawRect(Seam, Offset(size.width * i / patches - width / 2, width), Size(width, size.height - width))
    if (last) drawRect(Seam, Offset(0f, size.height - width), Size(size.width, width))
}
