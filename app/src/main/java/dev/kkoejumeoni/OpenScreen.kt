package dev.kkoejumeoni

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch

/** 주머니 하나를 여는 화면. 바탕은 처음부터 안감 색이고, 끈을 당겨 풀면 쪽지가 올라와 펼쳐진다. */
@Composable
fun OpenScreen(
    pouch: Pouch,
    earlier: (exceptOpening: String?) -> List<Opening>,
    onUntie: () -> String,
    onNote: (openingId: String, note: String) -> Unit,
    onLeave: () -> Unit,
    onRewrap: () -> Unit,
    onDiscard: () -> Unit,
) {
    var openingId by rememberSaveable { mutableStateOf<String?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    val spread = remember { Animatable(if (openingId == null) 0f else 1f) }
    /** 입구로 올라온 접힌 쪽지의 자리. 여기서부터 펼쳐진다 */
    var folded by remember { mutableStateOf(Rect.Zero) }
    val scope = rememberCoroutineScope()
    val cloth = pouch.look.lining

    fun keepNote() { openingId?.let { onNote(it, note) } }
    val leave = { keepNote(); onLeave() }
    BackHandler { leave() }

    /** 펼치는 동안 [from]에서 [to]까지를 0..1로 나타낸 것 */
    fun phase(from: Float, to: Float) = ((spread.value - from) / (to - from)).coerceIn(0f, 1f)

    Box(Modifier.fillMaxSize().background(cloth)) {
        if (spread.value < 1f) Tied(pouch, { 1 - phase(0f, .3f) }, leave) { slip ->
            folded = slip
            openingId = onUntie()
            scope.launch { spread.animateTo(1f, tween(560, easing = FastOutSlowInEasing)) }
        }
        openingId?.let { id ->
            Box(Modifier.fillMaxSize().drawWithContent {
                val s = spread.value
                val seen = lerp(folded, Rect(Offset.Zero, size), s)
                if (s >= 1f) drawContent() else clipRect(seen.left, seen.top, seen.right, seen.bottom) {
                    this@drawWithContent.drawContent()
                    // 다 펼쳐질 때까지는 빈 종이로 덮어, 잘린 글과 종이 아래의 입력칸이 비치지 않게 한다
                    drawRect(Paper, seen.topLeft, seen.size, alpha = 1 - phase(.45f, .9f))
                }
            }) {
                Slip(
                    pouch, remember(id) { earlier(id) }, note, { note = it }, leave,
                    onRewrap = { keepNote(); onRewrap() }, onDiscard = onDiscard,
                )
            }
        }
    }
}

private const val ENOUGH = .62f

@Composable
private fun Tied(pouch: Pouch, words: () -> Float, onBack: () -> Unit, onUntied: (slip: Rect) -> Unit) {
    val on = onCloth(pouch.look.lining)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val travel = with(LocalDensity.current) { 150.dp.toPx() }
    /** 끈을 당긴 정도 0..1, 입구가 벌어진 정도 0..1, 쪽지가 올라온 정도 0..1 */
    val pull = remember { Animatable(0f) }
    val open = remember { Animatable(0f) }
    val rise = remember { Animatable(0f) }
    var done by remember { mutableStateOf(false) }
    var slip by remember { mutableStateOf(Rect.Zero) }

    // 들어왔을 때 끈이 한 번 까딱여 당기는 곳을 알려 준다
    LaunchedEffect(Unit) {
        pull.animateTo(.13f, tween(420, delayMillis = 480, easing = FastOutSlowInEasing))
        pull.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }

    fun untie() {
        if (done) return
        done = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            launch { pull.animateTo(1f, tween(260)) }
            open.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            rise.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
            onUntied(slip)
        }
    }

    Column(
        Modifier.fillMaxSize()
            .draggable(
                rememberDraggableState { delta ->
                    if (!done) scope.launch {
                        val next = (pull.value + delta / travel).coerceIn(0f, 1f)
                        pull.snapTo(next)
                        open.snapTo(next * .45f)
                        if (next >= ENOUGH) untie()
                    }
                },
                Orientation.Vertical, enabled = !done,
                onDragStopped = {
                    if (!done) {
                        scope.launch { open.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                        scope.launch { pull.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) }
                    }
                },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TopBar(onBack, on)
        Text(
            pouch.title.keepWords(), Modifier.graphicsLayer { alpha = words() }.padding(start = 28.dp, end = 28.dp, top = 20.dp).semantics { heading() },
            style = Type.hero, color = on, textAlign = TextAlign.Center,
        )
        Text("지금이 이때라면 끈을 아래로 당기세요.".keepWords(), Modifier.graphicsLayer { alpha = words() }.padding(start = 28.dp, end = 28.dp, top = 10.dp), style = Type.body, color = on.copy(alpha = .9f), textAlign = TextAlign.Center)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(), Alignment.Center) {
            val look = pouch.look
            val px = with(LocalDensity.current) { minOf(maxWidth * .84f, maxHeight * .72f, 380.dp).toPx() }
            fun corner(width: Float, height: Float) = Offset(width / 2 - px / 2, height * .42f - px / 2)
            Canvas(
                Modifier.fillMaxSize().onPlaced {
                    val loose = PouchShape(1f, look.eared)
                    val up = slipAt(loose, 1f).copy(bottom = loose.topY + loose.arc)
                    val at = it.positionInRoot() + corner(it.size.width.toFloat(), it.size.height.toFloat())
                    slip = Rect(at + inPouch(up.topLeft, px), at + inPouch(up.bottomRight, px))
                }.clickable(
                    remember { MutableInteractionSource() }, null, enabled = !done, onClickLabel = "끈 풀기", role = Role.Button,
                ) { untie() }.semantics { contentDescription = "${pouch.title} 주머니. 묶여 있음" },
            ) {
                val shape = PouchShape(open.value, look.eared)
                val at = corner(size.width, size.height)
                translate(at.x, at.y) {
                    pouchSpace(px) {
                        drawPouchBack(look, shape)
                        slipRising(shape, rise.value)
                        drawPouchFront(look, shape)
                        drawCord(look, shape, open.value, 200f + pull.value * 72f)
                    }
                }
            }
        }
    }
}

/** 입구에서 올라온 접힌 쪽지의 자리. 주머니 좌표로 잰다. */
private fun slipAt(shape: PouchShape, rise: Float) =
    Rect(79f, lerp(shape.topY + 30f, shape.topY - 74f, rise), 121f, shape.topY + 34f)

/** 접힌 쪽지. 아래쪽은 앞자락에 가려진다. */
private fun DrawScope.slipRising(shape: PouchShape, rise: Float) {
    if (rise <= 0f) return
    val slip = slipAt(shape, rise)
    drawRect(Paper, slip.topLeft, slip.size)
    for (fold in 1..3) slip.top.plus(fold * 21f).let { drawLine(Color.Black.copy(.13f), Offset(slip.left, it), Offset(slip.right, it), .7f) }
}

@Composable
private fun Slip(
    pouch: Pouch, earlier: List<Opening>, note: String, onNote: (String) -> Unit, onLeave: () -> Unit,
    onRewrap: () -> Unit, onDiscard: () -> Unit,
) {
    val cloth = pouch.look.lining
    val on = onCloth(cloth)
    var asking by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(cloth).imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(onLeave, on, pouch.title)
        Column(
            Modifier.widthIn(max = 560.dp).weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth().paper().padding(horizontal = 24.dp)) {
                VerticalLine(pouch.line, PaperInk, Modifier.align(Alignment.End).padding(top = 36.dp, bottom = 40.dp))
                if (pouch.story.isNotEmpty()) Text(pouch.story.keepWords(), style = Type.body, color = PaperInk)
                if (pouch.now.isNotEmpty()) {
                    Text("지금 할 일", Modifier.padding(top = 26.dp, bottom = 6.dp).semantics { heading() }, style = Type.section, color = PaperInk)
                    Text(pouch.now.keepWords(), style = Type.body, color = PaperInk)
                }
                Text(pouch.source.keepWords(), Modifier.padding(top = 26.dp, bottom = 28.dp), style = Type.small, color = PaperQuiet)
            }

            if (earlier.isNotEmpty()) {
                Text("지난번에 남긴 말", Modifier.padding(top = 30.dp, bottom = 4.dp).semantics { heading() }, style = Type.section, color = on)
                for (o in earlier) Column(Modifier.padding(vertical = 8.dp)) {
                    Text(o.note.keepWords(), style = Type.body, color = on)
                    Text(shortDate(o.at), style = Type.small, color = on.copy(alpha = .9f))
                }
            }

            Text("다음에 열 나에게", Modifier.padding(top = 30.dp, bottom = 10.dp), style = Type.section, color = on)
            Field(note, onNote, "해 보니 어땠는지 한 줄", Paper, PaperInk, "다음에 열 나에게 남길 말", lines = 2, max = 300)
            Spacer(Modifier.height(12.dp))
            BigButton("다시 묶기", PaperInk, Color.White, onClick = onLeave)
            if (pouch.own) Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                TextAction("고쳐 싸기", on, Modifier.weight(1f), onRewrap)
                TextAction("버리기", on, Modifier.weight(1f)) { asking = true }
            }
            HelpLines(on, on.copy(alpha = .9f), Modifier.padding(top = 36.dp, bottom = 28.dp))
        }
    }

    if (asking) Confirm(
        "이 주머니를 버릴까요?", "안에 적은 글은 되돌릴 수 없습니다. 풀어 본 기록은 남습니다.", "버리기",
        onYes = { asking = false; onDiscard() }, onNo = { asking = false },
    )
}

@Composable
fun Confirm(title: String, body: String, yes: String, no: String = "그대로 두기", onYes: () -> Unit, onNo: () -> Unit) {
    val p = LocalPalette.current
    AlertDialog(
        onNo,
        confirmButton = { TextButton(onYes) { Text(yes, style = Type.button, color = p.ink) } },
        dismissButton = { TextButton(onNo) { Text(no, style = Type.button, color = p.quiet) } },
        title = { Text(title, style = Type.section, color = p.ink) },
        text = { Text(body.keepWords(), style = Type.body, color = p.ink) },
        containerColor = p.field,
    )
}
