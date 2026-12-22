package dev.kkoejumeoni

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class TextTest {
    @Test fun `세로줄은 낱말을 자르지 않고 고르게 나눈다`() {
        assertEquals(listOf("울기는 성에", "들어가서"), verticalColumns("울기는 성에 들어가서", 8))
        assertEquals(emptyList<String>(), verticalColumns("   ", 8))
    }

    @Test fun `글에 넣어 둔 줄바꿈에서는 세로줄도 바꾼다`() {
        assertEquals(listOf("할 일이", "너무 많을 때"), verticalColumns("할 일이\n너무 많을 때", 8))
        assertEquals(listOf("급하지 않으면", "열지 말고,", "급하면 열라."), verticalColumns(OPENING_WORDS, 8))
    }

    @Test fun `긴 낱말은 줄 길이에서 끊고 이모지는 한 칸으로 센다`() {
        assertEquals(listOf("가나다라", "마바"), verticalColumns("가나다라마바", 4))
        assertEquals(listOf("👍🏽"), glyphs("👍🏽"))
    }

    @Test fun `모든 세로줄은 정한 칸을 넘지 않는다`() {
        for (p in builtInPouches) for (c in verticalColumns(p.line, 8) + verticalColumns(p.whenText, 8)) {
            assertTrue("${p.id}: $c", glyphs(c).sumOf { if (it == " ") 1L else 2L } <= 16)
        }
    }

    @Test fun `미리 싼 주머니는 빈칸 없이 채워져 있다`() {
        assertEquals(15, builtInPouches.map { it.id }.toSet().size)
        for (p in builtInPouches) {
            assertTrue(p.id, listOf(p.whenText, p.line, p.story, p.now, p.source).all { it.isNotBlank() })
            assertTrue(p.id, p.title.endsWith("때") || p.title.endsWith("직전"))
        }
    }

    @Test fun `이음표를 빼면 원래 글과 같다`() {
        for (p in builtInPouches) assertEquals(p.story, p.story.keepWords().replace("\u2060", ""))
    }

    @Test fun `지난해 날짜에는 연도를 붙인다`() {
        val seoul = ZoneId.of("Asia/Seoul")
        val time = LocalDate.of(2026, 12, 23).atTime(0, 25).atZone(seoul).toInstant().toEpochMilli()
        assertEquals("12월 23일", shortDate(time, seoul, LocalDate.of(2026, 12, 31)))
        assertEquals("2026년 12월 23일", shortDate(time, seoul, LocalDate.of(2027, 1, 1)))
    }
}
