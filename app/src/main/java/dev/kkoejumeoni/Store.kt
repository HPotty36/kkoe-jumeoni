package dev.kkoejumeoni

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.util.UUID

@Serializable
data class OwnPouch(
    val id: String,
    val whenText: String,
    val line: String,
    val more: String = "",
    val cloth: Int = 0,
    val tiedAt: Long,
)

/** 주머니를 한 번 푼 기록. 직접 싼 주머니를 버려도 기록은 남도록 이름과 천을 함께 적어 둔다. */
@Serializable
data class Opening(
    val id: String,
    val pouchId: String,
    val title: String,
    val at: Long,
    val note: String = "",
    val cloth: Int = -1,
)

@Serializable
data class Book(
    val own: List<OwnPouch> = emptyList(),
    val openings: List<Opening> = emptyList(),
)

/** 모든 기록을 앱 전용 저장소의 JSON 파일 하나에 둔다. */
class Store(private val file: File, private val now: () -> Long = System::currentTimeMillis) {
    private val json = Json { ignoreUnknownKeys = true }
    private val _book = MutableStateFlow(load())
    val book: StateFlow<Book> = _book.asStateFlow()

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun open(pouch: Pouch): String {
        val cloth = _book.value.own.find { it.id == pouch.id }?.cloth ?: -1
        val opening = Opening(newId(), pouch.id, pouch.title, now(), cloth = cloth)
        update { it.copy(openings = it.openings + opening) }
        return opening.id
    }

    fun writeNote(openingId: String, note: String) {
        val text = note.trim()
        if (_book.value.openings.find { it.id == openingId }?.note == text) return
        update { b -> b.copy(openings = b.openings.map { if (it.id == openingId) it.copy(note = text) else it }) }
    }

    /** [id]가 있으면 그 주머니를 고쳐 싸고, 없으면 새로 싼다. */
    fun tie(id: String?, whenText: String, line: String, more: String, cloth: Int): String {
        val pouch = OwnPouch(id ?: newId(), whenText.trim(), line.trim(), more.trim(), cloth, now())
        update { b ->
            if (b.own.any { it.id == pouch.id }) b.copy(own = b.own.map { if (it.id == pouch.id) pouch else it })
            else b.copy(own = b.own + pouch)
        }
        return pouch.id
    }

    fun discard(id: String) = update { b -> b.copy(own = b.own.filterNot { it.id == id }) }

    fun clearOpenings() = update { it.copy(openings = emptyList()) }

    fun saveFailureShown() { _saveFailed.value = false }

    private fun newId() = UUID.randomUUID().toString()

    private fun update(change: (Book) -> Book) {
        val next = change(_book.value)
        _book.value = next
        try {
            val temp = File(file.parentFile, file.name + ".tmp")
            temp.writeText(json.encodeToString(Book.serializer(), next))
            if (!temp.renameTo(file)) {
                temp.copyTo(file, overwrite = true)
                temp.delete()
            }
        } catch (_: IOException) {
            _saveFailed.value = true
        }
    }

    private fun load(): Book {
        if (!file.exists()) return Book()
        return try {
            json.decodeFromString(Book.serializer(), file.readText())
        } catch (_: Exception) {
            // 읽지 못한 파일은 지우지 않고 옆에 치워 둔다. 새로 저장할 때 덮어쓰지 않기 위해서다.
            file.renameTo(File(file.parentFile, "${file.name}.broken-${now()}"))
            Book()
        }
    }
}
