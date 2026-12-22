package dev.kkoejumeoni

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/*
 * 줄누비 주머니. 그라데이션이나 그림자 없이, 목에서 모였다가 퍼지는 바느질 선만으로 부피를 만든다.
 * 200x200 좌표에 그리고 바깥에서 크기를 맞춘다. open 은 0(묶임)에서 1(풀림)까지.
 */

private const val HALF_PI = (PI / 2).toFloat()
private const val BOTTOM = 182f

/** 주머니가 실제로 차지하는 칸. 이 네모를 화면 크기에 맞춘다. */
const val POUCH_BOX = 184f
const val POUCH_LEFT = 8f
const val POUCH_TOP = 14f

/** 높이마다의 반폭으로 나타낸 실루엣. */
class PouchShape(open: Float, private val eared: Boolean) {
    val neckY = lerp(60f, 56f, open)
    val neck = if (eared) lerp(17f, 44f, open) else lerp(12f, 42f, open)
    val topY = lerp(27f, 40f, open)
    val top = if (eared) lerp(33f, 49f, open) else lerp(36f, 50f, open)
    /** 입구 타원의 반높이. 앞자락은 이만큼 처지고 뒷자락은 이만큼 솟는다. */
    val arc = lerp(3.2f, 9f, open)
    private val shoulder = lerp(44f, 54f, open)

    fun halfWidth(y: Float): Float {
        if (y <= neckY) {
            val t = ((neckY - y) / (neckY - topY)).coerceIn(0f, 1f)
            return lerp(neck, top, if (eared) t else 1 - (1 - t).pow(1.5f))
        }
        val t = ((y - neckY) / (BOTTOM - neckY)).coerceIn(0f, 1f)
        if (eared) return when {
            t < .24f -> lerp(neck, shoulder, t / .24f)
            t < .5f -> lerp(shoulder, 82f, (t - .24f) / .26f)
            else -> lerp(82f, 60f, (t - .5f) / .5f)
        }
        val widest = 80f
        val at = .58f
        return if (t < at) lerp(neck, widest, sin(t / at * HALF_PI).pow(.88f))
        else widest * (1 - ((t - at) / (1 - at)).pow(2.3f)).coerceAtLeast(0f).pow(.5f)
    }

    /** 바닥은 폭이 급하게 줄어서, 아래로 갈수록 촘촘하게 나눈다. */
    private fun height(i: Int, steps: Int) = lerp(topY, BOTTOM, sin(i / steps.toFloat() * HALF_PI))

    val outline: Path = Path().apply {
        val steps = 140
        fun y(i: Int) = height(i, steps)
        moveTo(100 - top, topY)
        for (i in 1..steps) lineTo(100 - halfWidth(y(i)), y(i))
        for (i in steps downTo 0) lineTo(100 + halfWidth(y(i)), y(i))
        quadraticTo(100f, topY + arc * 2, 100 - top, topY)
        close()
    }

    /** 입구로 들여다보이는 안감. */
    val mouth: Path = Path().apply {
        moveTo(100 - top, topY)
        quadraticTo(100f, topY - arc * 2, 100 + top, topY)
        quadraticTo(100f, topY + arc * 2, 100 - top, topY)
        close()
    }

    /** 겉감 위의 세로줄 하나. [u]는 -1(왼쪽 끝)에서 1(오른쪽 끝). */
    fun addSeam(path: Path, u: Float) {
        val steps = 64
        for (i in 0..steps) {
            val y = height(i, steps)
            val sag = arc * (1 - u * u) * (1 - (y - topY) / 14f).coerceIn(0f, 1f)
            val x = 100 + halfWidth(y) * u
            if (i == 0) path.moveTo(x, y + sag) else path.lineTo(x, y + sag)
        }
    }

    fun addBand(path: Path, from: Float, to: Float) {
        val steps = 64
        fun y(i: Int) = height(i, steps)
        path.moveTo(100 + halfWidth(y(0)) * from, y(0))
        for (i in 1..steps) path.lineTo(100 + halfWidth(y(i)) * from, y(i))
        for (i in steps downTo 0) path.lineTo(100 + halfWidth(y(i)) * to, y(i))
        path.close()
    }
}

/** 둥근 면을 앞에서 본 것처럼 가장자리로 갈수록 촘촘해진다. */
private fun around(c: Float): Float = c.coerceIn(-1f, 1f).let { lerp(it, sin(it * HALF_PI), .82f) }

private fun seams(weave: Weave, px: Float): List<Float> {
    val n = when (weave) {
        Weave.Fine -> if (px > 600) 20 else if (px > 170) 12 else 7
        Weave.Pair -> if (px > 600) 13 else if (px > 170) 8 else 5
        Weave.Stitch -> if (px > 600) 14 else if (px > 170) 9 else 6
        Weave.Band -> 0
    }
    return (-n..n).flatMap { i ->
        val c = i / (n + .5f)
        if (weave == Weave.Pair) listOf(c - .16f / n, c + .16f / n) else listOf(c)
    }.map(::around)
}

/** 안감이 보이는 뒷자락. 쪽지는 이 위에, 앞자락 아래에 그린다. */
fun DrawScope.drawPouchBack(look: Look, shape: PouchShape) {
    drawPath(shape.mouth, look.lining)
    drawPath(shape.mouth, Color.Black.copy(.24f))
}

/** [px]는 화면에서의 크기. 작을수록 줄을 덜 넣어 뭉개지지 않게 한다. */
fun DrawScope.drawPouchFront(look: Look, shape: PouchShape, px: Float) {
    drawPath(shape.outline, look.silk)
    // 눈에 보이는 밝기. 밝은 천에는 어두운 실, 어두운 천에는 밝은 실을 쓴다
    val tone = look.silk.run { .3f * red + .59f * green + .11f * blue }
    val bright = tone > .6f
    clipPath(shape.outline) {
        if (look.weave == Weave.Band) {
            val bands = Path()
            var i = -8.5f
            while (i < 8.5f) {
                shape.addBand(bands, sin(i / 8.5f * HALF_PI), sin(min(1f, (i + 1) / 8.5f) * HALF_PI))
                i += 2
            }
            drawPath(bands, if (bright) Color.Black.copy(.08f) else Color.White.copy(.10f))
        } else {
            val lines = Path()
            for (u in seams(look.weave, px)) shape.addSeam(lines, u)
            val thread = when {
                bright -> lerp(look.silk, Color.Black, .22f)
                tone < .2f -> lerp(look.silk, Color.White, .30f)
                else -> lerp(look.silk, Color.White, .36f)
            }
            drawPath(
                lines, thread,
                style = Stroke(
                    if (px > 600) .8f else if (px > 170) 1.05f else 1.5f, join = StrokeJoin.Round,
                    pathEffect = if (look.weave == Weave.Stitch) PathEffect.dashPathEffect(floatArrayOf(4.2f, 2.2f)) else null,
                ),
            )
        }
        // 끈과 같은 색으로 두른 입구 단
        drawPath(Path().apply {
            moveTo(98 - shape.top, shape.topY)
            quadraticTo(100f, shape.topY + shape.arc * 2, 102 + shape.top, shape.topY)
        }, look.cord, style = Stroke(5f))
    }
}

/**
 * 목에 두 번 감은 끈. 옷고름처럼 고 하나와 짧은 끝, 긴 끝을 남긴다.
 * [end]는 긴 끝이 닿는 높이. 풀릴수록 고가 줄어들고 긴 끝이 곧게 펴진다.
 */
fun DrawScope.drawCord(look: Look, shape: PouchShape, open: Float, end: Float, tasselScale: Float = 1.1f) {
    val y = shape.neckY
    val n = shape.neck + 1
    val sag = open * 4
    fun round(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(Path().apply {
        moveTo(100 - n, y - 2); quadraticTo(100f, y + 2.6f + sag, 100 + n, y - 2)
        moveTo(100 - n, y + 1.4f); quadraticTo(100f, y + 6 + sag, 100 + n, y + 1.4f)
    }, look.cord, style = round(2.3f))

    val k = (1 - open / .5f).coerceIn(0f, 1f)
    val ky = y + 2.6f + open * 2
    if (k > 0f) drawPath(Path().apply {
        moveTo(100f, ky)
        cubicTo(100 - 9 * k, ky - 5 * k, 100 - 25 * k, ky + k, 100 - 25 * k, ky + 12 * k)
        cubicTo(100 - 25 * k, ky + 22 * k, 100 - 10 * k, ky + 14 * k, 100f, ky)
        moveTo(100f, ky)
        cubicTo(100 + 6 * k, ky + 6 * k, 100 + 11 * k, ky + 16 * k, 100 + 12 * k, ky + 30 * k)
    }, look.cord, style = round(2f))

    drawPath(Path().apply {
        moveTo(100f, ky)
        cubicTo(100 - 4 * k, ky + 18, 100 + 3 * k, end - 20, 100f, end)
    }, look.cord, style = round(2f))
    drawOval(look.cord, Offset(95.8f, ky - 3.6f), Size(8.4f, 7.2f))
    translate(100f, end) {
        scale(tasselScale, Offset.Zero) {
            drawRoundRect(look.cord, Offset(-3f, 0f), Size(6f, 5.4f), androidx.compose.ui.geometry.CornerRadius(1.2f))
            for (i in -2..2) drawLine(look.cord, Offset(i * 1.2f, 5f), Offset(i * 1.62f, 24 - abs(i) * .6f), 1.15f, StrokeCap.Round)
        }
    }
}

/** 멈춰 있는 주머니 한 벌. 바깥에서 200 좌표로 맞춘 뒤 부른다. */
fun DrawScope.drawPouch(look: Look, px: Float) {
    val shape = PouchShape(0f, look.eared)
    drawPouchBack(look, shape)
    drawPouchFront(look, shape, px)
    drawCord(look, shape, 0f, shape.neckY + 66)
}

/** 아직 싸지 않은 귀주머니의 윤곽. */
fun DrawScope.drawPouchOutline(color: Color, stroke: Stroke) = drawPath(PouchShape(0f, true).outline, color, style = stroke)

/** 200 좌표의 주머니 칸을 [px] 크기의 네모에 맞춘다. */
inline fun DrawScope.pouchSpace(px: Float, crossinline block: DrawScope.() -> Unit) {
    val k = px / POUCH_BOX
    scale(k, Offset.Zero) { translate(-POUCH_LEFT, -POUCH_TOP) { block() } }
}
