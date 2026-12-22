package dev.kkoejumeoni

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class StoreTest {
    @get:Rule val dir = TemporaryFolder()
    private val file by lazy { File(dir.root, "book.json") }

    @Test fun `싼 주머니와 기록이 다시 켜도 남는다`() {
        val first = Store(file) { 1000 }
        val id = first.tie(null, " 발표를 망쳤을 때 ", "걸어서 집에 간다", "", 2)
        val opening = first.open(builtInPouches[0])
        first.writeNote(opening, "라면 먹고 잠 ")

        val book = Store(file).book.value
        assertEquals("발표를 망쳤을 때", book.own.single().whenText)
        assertEquals(id, book.own.single().id)
        assertEquals("라면 먹고 잠", book.openings.single().note)
        assertEquals("떨어졌을 때", book.openings.single().title)
    }

    @Test fun `고쳐 싸면 개수는 그대로고 내용만 바뀐다`() {
        val store = Store(file) { 1 }
        val id = store.tie(null, "가", "나", "", 0)
        store.tie(null, "다", "라", "", 1)
        store.tie(id, "가", "바뀐 꾀", "", 3)
        assertEquals(listOf("바뀐 꾀", "라"), store.book.value.own.map { it.line })
    }

    @Test fun `주머니를 버려도 풀어 본 기록은 남는다`() {
        val store = Store(file) { 1 }
        val id = store.tie(null, "가", "나", "", 4)
        store.open(builtInPouches[0].copy(id = id, whenText = "가"))
        store.discard(id)
        assertTrue(store.book.value.own.isEmpty())
        assertEquals(4, store.book.value.openings.single().cloth)
    }

    @Test fun `깨진 파일은 지우지 않고 치워 둔 뒤 새로 시작한다`() {
        file.writeText("{ 깨진 파일")
        val store = Store(file) { 7 }
        assertTrue(store.book.value.own.isEmpty())
        store.tie(null, "가", "나", "", 0)
        assertEquals("{ 깨진 파일", File(dir.root, "book.json.broken-7").readText())
    }

    @Test fun `저장에 실패하면 알린다`() {
        val store = Store(File(dir.root, "없는폴더/book.json"))
        store.tie(null, "가", "나", "", 0)
        assertTrue(store.saveFailed.value)
    }
}
