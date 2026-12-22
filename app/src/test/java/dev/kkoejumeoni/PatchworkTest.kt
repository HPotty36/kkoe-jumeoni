package dev.kkoejumeoni

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow
import kotlin.math.sqrt

class PatchworkTest {
    private fun sizes(count: Int, columns: Int) = patchRows(List(count) { it }, columns).map { it.size }

    @Test fun `두 칸이면 넓은 조각 하나와 두 조각 줄이 번갈아 나온다`() {
        assertEquals(listOf(1, 2, 2, 1, 2, 2, 1, 2, 2), sizes(15, 2))
        assertEquals(listOf(2), sizes(2, 2))
        assertEquals(listOf(1, 2), sizes(3, 2))
    }

    @Test fun `조각은 빠지거나 순서가 바뀌지 않고 빈칸 없이 채워진다`() {
        for (count in 0..40) for (columns in 1..5) {
            val rows = patchRows(List(count) { it }, columns)
            assertEquals("$count/$columns", List(count) { it }, rows.flatten())
            assertTrue("$count/$columns: ${rows.map { it.size }}", rows.all { it.size in 1..columns })
        }
    }

    @Test fun `글자를 키우면 칸이 줄고 넓은 화면에서도 다섯 칸을 넘지 않는다`() {
        assertEquals(2, patchColumns(360.dp, 1f))
        assertEquals(2, patchColumns(360.dp, 1.3f))
        assertEquals(1, patchColumns(360.dp, 1.5f))
        assertEquals(1, patchColumns(120.dp, 2f))
        assertEquals(5, patchColumns(1280.dp, 1f))
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + .05f) / (dark + .05f)
    }

    @Test fun `안감 위에서 주머니와 끈과 글자가 모두 보인다`() {
        val looks = builtInPouches.map { it.title to it.look } + Looks.cloths
        for ((name, look) in looks) {
            assertTrue("$name 겉감과 안감 ${contrast(look.silk, look.lining)}", contrast(look.silk, look.lining) >= 1.7f)
            assertTrue("$name 끈과 겉감 ${contrast(look.cord, look.silk)}", contrast(look.cord, look.silk) >= 1.7f)
            assertTrue("$name 끈과 안감 ${contrast(look.cord, look.lining)}", contrast(look.cord, look.lining) >= 2f)
            assertTrue("$name 안감과 보자기 ${contrast(look.lining, Wrapper)}", contrast(look.lining, Wrapper) >= 1.2f)
            assertTrue("$name 글자와 안감", contrast(onCloth(look.lining), look.lining) >= 4.5f)
        }
        assertTrue(contrast(onCloth(Wrapper), Wrapper) >= 4.5f)
    }

    /** 사람 눈에 보이는 색 차이. CIELAB 거리. */
    private fun difference(a: Color, b: Color): Float {
        val (x, y) = listOf(a, b).map { it.convert(ColorSpaces.CieLab) }
        return sqrt((x.red - y.red).pow(2) + (x.green - y.green).pow(2) + (x.blue - y.blue).pow(2))
    }

    @Test fun `폰에서는 비슷한 색 조각이 이웃하지 않는다`() {
        fun check(a: Pouch, b: Pouch) = difference(a.look.lining, b.look.lining).let { assertTrue("${a.title} / ${b.title} $it", it >= 20f) }
        for (columns in 1..2) {
            val rows = patchRows(builtInPouches, columns)
            for (row in rows) row.zipWithNext(::check)
            for ((above, below) in rows.zipWithNext()) for ((i, a) in above.withIndex()) for ((j, b) in below.withIndex()) {
                val touching = i * below.size < (j + 1) * above.size && j * above.size < (i + 1) * below.size
                if (touching) check(a, b)
            }
        }
    }

    @Test fun `두 줄 이름표까지는 주머니를 가리지 않는다`() {
        for (width in listOf(156.dp, 180.dp, 196.dp, 360.dp, 393.dp, 600.dp)) for (lines in 1..2) {
            val label = verticalWidth(lines, 20.dp) + 12.dp
            val pouch = pouchSize(width, label)
            assertTrue("$width, ${lines}줄: $pouch", pouch >= 76.dp && pouch + label + 10.dp <= width)
        }
        for (p in builtInPouches) assertTrue(p.title, verticalColumns(p.whenText, 9).size <= 2)
    }
}
