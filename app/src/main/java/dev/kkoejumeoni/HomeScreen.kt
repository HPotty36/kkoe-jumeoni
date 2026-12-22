package dev.kkoejumeoni

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kkoejumeoni.update.UpdateLine
import dev.kkoejumeoni.update.UpdateState
import dev.kkoejumeoni.update.release

@Composable
fun HomeScreen(own: List<Pouch>, lastOpened: Map<String, Long>, onOpen: (Pouch) -> Unit, onWrap: () -> Unit, onRecord: () -> Unit, onAbout: () -> Unit, update: UpdateState) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxSize().background(p.backdrop), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(null, p.ink, "꾀주머니") { TextAction("기록", p.ink, onClick = onRecord) }
        LazyVerticalGrid(
            GridCells.Adaptive(104.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.6f)), Modifier.widthIn(max = 720.dp).fillMaxSize(), rememberLazyGridState(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 32.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val whole: (androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope.() -> GridItemSpan) = { GridItemSpan(maxLineSpan) }
            item(span = whole) {
                Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 12.dp)) {
                    Text("급하지 않으면 열지 말고,\n급하면 열라.", Modifier.semantics { heading() }, style = Type.hero, color = p.ink)
                    Text("조조가 봉한 계책을 맡기며 한 말. 삼국지연의 50회".keepWords(), Modifier.padding(top = 8.dp), style = Type.small, color = p.quiet)
                }
            }
            if (update.release != null) item(span = whole) { UpdateLine(update, onAbout, Modifier.padding(top = 10.dp)) }
            item(span = whole) { Section("내가 싼 주머니") }
            items(own, key = { it.id }) { Hanging(it, lastOpened[it.id], onOpen) }
            item { NewPouch(onWrap) }
            if (own.isEmpty()) item(span = { GridItemSpan(maxCurrentLineSpan) }) {
                Text(
                    "멀쩡한 날에 하나 싸 두세요.\n급할 때는 꾀가 잘 안 떠오릅니다.",
                    Modifier.padding(start = 12.dp, end = 10.dp, top = 46.dp), style = Type.small, color = p.quiet,
                )
            }
            item(span = whole) { Section("미리 싸 둔 주머니") }
            items(builtInPouches, key = { it.id }) { Hanging(it, lastOpened[it.id], onOpen) }
            item(span = whole) { HelpLines(p.ink, p.quiet, Modifier.padding(start = 10.dp, end = 10.dp, top = 28.dp)) }
            item(span = whole) { Box { TextAction("이 앱에 대해", p.quiet, Modifier.align(Alignment.CenterStart).offset(x = (-4).dp), onAbout) } }
        }
    }
}

@Composable
private fun Section(text: String) {
    Text(text, Modifier.padding(start = 10.dp, top = 22.dp).semantics { heading() }, style = Type.section, color = LocalPalette.current.ink)
}

@Composable
private fun Hanging(pouch: Pouch, last: Long?, onOpen: (Pouch) -> Unit) {
    val p = LocalPalette.current
    Tile("열어 보기", { onOpen(pouch) }) {
        PouchPicture(pouch.look, 104.dp)
        Text(pouch.whenText.keepWords(), Modifier.fillMaxWidth(), style = Type.label, color = p.ink, textAlign = TextAlign.Center)
        if (last != null) Text("${shortDate(last)}에 열었음".keepWords(), Modifier.fillMaxWidth().padding(top = 2.dp), style = Type.small, color = p.quiet, textAlign = TextAlign.Center)
    }
}

@Composable
private fun NewPouch(onClick: () -> Unit) {
    val p = LocalPalette.current
    Tile("새 주머니 싸기", onClick) {
        Canvas(Modifier.size(104.dp)) {
            pouchSpace(size.width) {
                drawPouchOutline(p.quiet, Stroke(1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4.5f))))
                drawLine(p.quiet, Offset(100f, 114f), Offset(100f, 142f), 2.4f)
                drawLine(p.quiet, Offset(86f, 128f), Offset(114f, 128f), 2.4f)
            }
        }
        Text("새로 싸기", Modifier.fillMaxWidth(), style = Type.label, color = p.ink, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Tile(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClickLabel = label, role = Role.Button, onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}
