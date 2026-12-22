package dev.kkoejumeoni

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/*
 * 접힌 면으로 그리는 주머니. 쪽지의 접힌 자국처럼, 그라데이션 없이 한 톤 어두운 면만 겹쳐 주름을 만든다.
 * 200x200 좌표에 그리고 바깥에서 크기를 맞춘다. open 은 0(묶임)에서 1(풀림)까지.
 * 모양을 바꾸면 README 그림을 그리는 tools/pouch.js 도 함께 바꾼다.
 */

private const val HALF_PI = (PI / 2).toFloat()
private const val BOTTOM = 188f

/** 입구를 부채처럼 접은 수. */
private const val PLEATS = 7

/** 주머니가 실제로 차지하는 칸. 이 네모를 화면 크기에 맞춘다. */
const val POUCH_BOX = 184f
const val POUCH_LEFT = 8f
const val POUCH_TOP = 14f

/** 높이마다의 반폭으로 나타낸 실루엣. */
class PouchShape(open: Float, private val eared: Boolean, pleated: Boolean = true) {
    val neckY = lerp(60f, 58f, open)
    val neck = lerp(if (eared) 17f else 15f, 46f, open)
    val topY = lerp(27f, 41f, open)
    val top = if (eared) lerp(37f, 52f, open) else lerp(40f, 53f, open)
    /** 입구가 앞으로 처진 깊이. 뒷자락은 이만큼 솟는다. */
    val arc = lerp(5f, 9f, open)
    /** 입구 주름의 높낮이. 다 풀리면 펴진다. */
    private val frill = if (pleated) lerp(3.4f, 0f, open) else 0f

    fun halfWidth(y: Float): Float {
        if (y <= neckY) {
            val t = ((neckY - y) / (neckY - topY)).coerceIn(0f, 1f)
            return lerp(neck, top, if (eared) t else 1 - (1 - t).pow(1.35f))
        }
        val t = ((y - neckY) / (BOTTOM - neckY)).coerceIn(0f, 1f)
        if (eared) return if (t < .4f) lerp(neck, 84f, (t / .4f).pow(.82f)) else lerp(84f, 68f, (t - .4f) / .6f)
        val widest = 82f
        val at = .57f
        return if (t < at) lerp(neck, widest, (1 - (1 - t / at).pow(1.9f)).pow(.82f))
        else widest * (1 - ((t - at) / (1 - at)).pow(2.25f)).coerceAtLeast(0f).pow(.52f)
    }

    /** 높이 [y]에서 가로 [u](-1..1)의 자리. 둥근 면이라 가장자리로 갈수록 촘촘하다. */
    private fun x(y: Float, u: Float) = 100 + halfWidth(y) * sin(u.coerceIn(-1f, 1f) * HALF_PI)

    /** 폭이 급하게 바뀌는 아래쪽을 촘촘하게 나눈다. */
    private fun height(from: Float, to: Float, t: Float) = lerp(from, to, sin(t * HALF_PI))

    /** 앞자락 입구의 꼭짓점. 부채처럼 접혀 들쭉날쭉하다. */
    private val lipPoints = List(PLEATS * 2 + 1) { i ->
        val u = i / PLEATS.toFloat() - 1
        Offset(100 + top * u, topY + arc * (1 - u * u) + if (i % 2 == 1) frill else -frill / 2)
    }

    val lip: Path = Path().apply {
        moveTo(lipPoints.first().x, lipPoints.first().y)
        for (p in lipPoints.drop(1)) lineTo(p.x, p.y)
    }

    val outline: Path = Path().apply {
        val steps = 140
        fun y(i: Int) = height(topY, BOTTOM, i / steps.toFloat())
        moveTo(lipPoints.first().x, lipPoints.first().y)
        for (i in 1..steps) lineTo(100 - halfWidth(y(i)), y(i))
        for (i in steps downTo 1) lineTo(100 + halfWidth(y(i)), y(i))
        for (p in lipPoints.asReversed()) lineTo(p.x, p.y)
        close()
    }

    /** 입구로 들여다보이는 안쪽. 아래는 앞자락에 가려지도록 넉넉하게 그린다. */
    val mouth: Path = Path().apply {
        moveTo(100 - top, topY)
        quadraticTo(100f, topY - arc * 2, 100 + top, topY)
        // 아래 모서리는 앞자락 뒤에 숨는다
        val y = topY + arc + 4
        val hidden = halfWidth(y) - 2
        lineTo(100 + hidden, y)
        lineTo(100 - hidden, y)
        close()
    }

    /** 목 위로 부채처럼 접힌 면. 한 칸 건너 하나씩 어둡다. */
    val fan: Path = Path().apply {
        for (i in 0 until PLEATS * 2 step 2) {
            moveTo(lipPoints[i].x, lipPoints[i].y)
            lineTo(lipPoints[i + 1].x, lipPoints[i + 1].y)
            lineTo(100 + neck * ((i + 1) / PLEATS.toFloat() - 1), neckY)
            lineTo(100 + neck * (i / PLEATS.toFloat() - 1), neckY)
            close()
        }
    }

    /** 목에서 시작해 아래로 갈수록 가늘어지는 주름. [length]는 목에서 바닥까지의 비율. */
    fun addFold(path: Path, u: Float, width: Float, length: Float) = with(path) {
        val steps = 40
        val end = lerp(neckY, BOTTOM, length)
        fun y(i: Int) = height(neckY, end, i / steps.toFloat())
        moveTo(x(neckY, u), neckY)
        for (i in 1..steps) lineTo(x(y(i), u), y(i))
        for (i in steps downTo 0) lineTo(x(y(i), u + width * (1 - (y(i) - neckY) / (end - neckY))), y(i))
        close()
    }

    /** 목에서 바닥까지 이어지는 색동 한 줄. */
    fun addBand(path: Path, from: Float, to: Float) = with(path) {
        val steps = 64
        fun y(i: Int) = height(neckY, BOTTOM, i / steps.toFloat())
        moveTo(x(neckY, from), neckY)
        for (i in 1..steps) lineTo(x(y(i), from), y(i))
        for (i in steps downTo 0) lineTo(x(y(i), to), y(i))
        close()
    }

    fun addSeam(path: Path, u: Float) = with(path) {
        val steps = 64
        for (i in 0..steps) {
            val y = height(neckY + 8, BOTTOM - 4, i / steps.toFloat())
            if (i == 0) moveTo(x(y, u), y) else lineTo(x(y, u), y)
        }
    }
}

private class Fold(val u: Float, val width: Float, val length: Float)

/** 일부러 고르지 않게 잡은 주름 다섯. */
private val folds = listOf(Fold(-.78f, .20f, .50f), Fold(-.42f, .21f, .86f), Fold(-.08f, .19f, .62f), Fold(.26f, .21f, .94f), Fold(.62f, .19f, .56f))
private val seams = listOf(-.62f, -.25f, .08f, .43f, .77f)

/** 안쪽이 보이는 뒷자락. 쪽지는 이 위에, 앞자락 아래에 그린다. 끈이 어두우면 입구 단이 묻히지 않게 덜 어둡게 한다. */
fun DrawScope.drawPouchBack(look: Look, shape: PouchShape) =
    drawPath(shape.mouth, lerp(look.lining, Color.Black, if (look.cord.luminance() < .05f) .2f else .42f))

fun DrawScope.drawPouchFront(look: Look, shape: PouchShape) {
    // 눈에 보이는 밝기. 어두운 천은 더 많이 어둡게 해야 주름이 보이고, 먹색은 밝혀야 보인다
    val tone = look.silk.run { .3f * red + .59f * green + .11f * blue }
    val shade = when {
        tone > .6f -> lerp(look.silk, Color.Black, .12f)
        tone > .25f -> lerp(look.silk, Color.Black, .16f)
        tone > .2f -> lerp(look.silk, Color.Black, .32f)
        else -> lerp(look.silk, Color.White, .12f)
    }
    drawPath(shape.outline, look.silk)
    clipPath(shape.outline) {
        if (look.weave == Weave.Band) {
            drawPath(Path().apply { for (i in 0..6 step 2) shape.addBand(this, (i - 3.5f) / 3.5f, (i - 2.5f) / 3.5f) }, shade)
        } else {
            if (look.weave == Weave.Hem) drawPath(Path().apply {
                val y = lerp(shape.neckY, BOTTOM, .62f)
                moveTo(0f, y); quadraticTo(100f, y + 26, 200f, y); lineTo(200f, 200f); lineTo(0f, 200f); close()
            }, shade)
            // 아랫단 위로도 주름이 지나가므로 단보다 조금 밝게 해서 둘을 구분한다
            drawPath(
                Path().apply { for (f in folds) shape.addFold(this, f.u, f.width, f.length) },
                if (look.weave == Weave.Hem) lerp(shade, look.silk, .25f) else shade,
            )
        }
        if (look.weave == Weave.Stitch) drawPath(
            Path().apply { for (u in seams) shape.addSeam(this, u) },
            if (tone > .6f) lerp(look.silk, Color.Black, .38f) else lerp(look.silk, Color.White, .55f),
            style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))),
        )
        drawPath(shape.fan, shade)
        // 끈과 같은 색으로 두른 입구 단
        drawPath(shape.lip, look.cord, style = Stroke(4.4f, join = StrokeJoin.Round))
    }
}

private fun round(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun diamond(y: Float, half: Float) = Path().apply {
    moveTo(100f, y - half); lineTo(100 + half, y); lineTo(100f, y + half); lineTo(100 - half, y); close()
}

/**
 * 목에 감아 네모 매듭으로 묶은 끈. 옷고름처럼 고 하나와 짧은 끝, 긴 끝을 남긴다.
 * [end]는 긴 끝이 닿는 높이. 풀릴수록 고가 줄어들고 긴 끝이 곧게 펴진다.
 */
fun DrawScope.drawCord(look: Look, shape: PouchShape, open: Float, end: Float) {
    val y = shape.neckY
    // 둥근 끝이 목 밖으로 조금만 나오게 한다
    val n = shape.neck - 1.5f
    drawPath(Path().apply { moveTo(100 - n, y - 2); quadraticTo(100f, y + 4 + open * 5, 100 + n, y - 2) }, look.cord, style = round(6.4f))

    val k = (1 - open / .5f).coerceIn(0f, 1f)
    val ky = y + 2
    if (k > 0f) drawPath(Path().apply {
        moveTo(100f, ky)
        cubicTo(100 - 10 * k, ky - 12 * k, 100 - 40 * k, ky - 4 * k, 100 - 39 * k, ky + 17 * k)
        cubicTo(100 - 38 * k, ky + 34 * k, 100 - 14 * k, ky + 22 * k, 100f, ky)
        cubicTo(100 + 12 * k, ky + 5 * k, 100 + 24 * k, ky + 22 * k, 100 + 27 * k, ky + 48 * k)
    }, look.cord, style = round(3.6f))

    drawPath(Path().apply {
        moveTo(100f, ky)
        cubicTo(100 - 5 * k, ky + 22, 100 + 4 * k, end - 24, 100f, end)
    }, look.cord, style = round(3.6f))
    drawPath(diamond(ky + 1.5f, 9.4f), look.cord)
    drawPath(diamond(end, 5.8f), look.cord)
    drawPath(Path().apply {
        moveTo(96.2f, end + 6.5f); lineTo(103.8f, end + 6.5f); lineTo(105.6f, end + 38); lineTo(94.4f, end + 38); close()
    }, look.cord)
}

/** 멈춰 있는 주머니 한 벌. 바깥에서 200 좌표로 맞춘 뒤 부른다. */
fun DrawScope.drawPouch(look: Look) {
    val shape = PouchShape(0f, look.eared)
    drawPouchBack(look, shape)
    drawPouchFront(look, shape)
    drawCord(look, shape, 0f, shape.neckY + 66)
}

/** 아직 싸지 않은 귀주머니의 윤곽. */
fun DrawScope.drawPouchOutline(color: Color, stroke: Stroke) = drawPath(PouchShape(0f, eared = true, pleated = false).outline, color, style = stroke)

/** 200 좌표의 주머니 칸을 [px] 크기의 네모에 맞춘다. */
inline fun DrawScope.pouchSpace(px: Float, crossinline block: DrawScope.() -> Unit) {
    val k = px / POUCH_BOX
    scale(k, Offset.Zero) { translate(-POUCH_LEFT, -POUCH_TOP) { block() } }
}

/** 주머니 좌표의 점이 한 변 [px]인 칸에서 놓이는 곳. [pouchSpace]와 같은 셈이다. */
fun inPouch(point: Offset, px: Float) = (point - Offset(POUCH_LEFT, POUCH_TOP)) * (px / POUCH_BOX)
