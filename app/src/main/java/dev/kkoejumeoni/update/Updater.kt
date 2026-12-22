package dev.kkoejumeoni.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

private const val DAY = 24 * 60 * 60 * 1000L

enum class Trouble { Check, Download, Mismatch, Install }

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object Latest : UpdateState
    data class Available(val release: Release) : UpdateState
    data class Downloading(val release: Release, val percent: Int) : UpdateState
    data class Installing(val release: Release) : UpdateState
    /** 새 버전을 찾은 뒤에 실패했으면 [release]가 있어 다시 확인하지 않고 이어서 시도할 수 있다. */
    data class Failed(val trouble: Trouble, val release: Release? = null) : UpdateState
}

/** 찾아 둔 새 버전. 없으면 null. */
val UpdateState.release: Release?
    get() = when (this) {
        is UpdateState.Available -> release
        is UpdateState.Downloading -> release
        is UpdateState.Installing -> release
        is UpdateState.Failed -> release
        else -> null
    }

/** 받은 파일이 릴리스에 적힌 것과 다르거나 이 앱의 업데이트가 아니다. */
class MismatchException(message: String) : IOException(message)

/**
 * GitHub 릴리스에서 새 버전을 찾아 받고, 크기와 SHA-256과 서명을 확인한 뒤 시스템 설치 화면에 넘긴다.
 * 안드로이드를 직접 부르지 않아서 전부 단위 테스트로 돌릴 수 있다.
 */
class Updater(
    private val installed: String,
    /** 디버그 빌드는 다른 앱으로 깔리므로 끈다. */
    val enabled: Boolean,
    /** 받은 파일을 두는 곳. 이 클래스가 비우고 쓴다. */
    private val dir: File,
    /** 이 앱의 업데이트가 맞는지 검사한다. 아니면 [MismatchException]. */
    private val verify: (File) -> Unit,
    private val install: suspend (File) -> Unit,
    private val lastCheck: () -> Long,
    private val saveLastCheck: (Long) -> Unit,
    private val latestUrl: String = "https://api.github.com/repos/$REPO/releases/latest",
    private val downloadPrefix: String = "https://github.com/$REPO/releases/download/",
) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val busy get() = _state.value.let { it is UpdateState.Checking || it is UpdateState.Downloading || it is UpdateState.Installing }

    /** 앱을 켤 때 조용히 확인한다. 최신이면 하루 동안 다시 묻지 않는다. 실패해도 알리지 않는다. */
    suspend fun checkIfDue(now: Long = System.currentTimeMillis()) {
        if (!enabled || busy || now - lastCheck() in 0 until DAY) return
        check(quiet = true, now = now)
    }

    suspend fun check(quiet: Boolean = false, now: Long = System.currentTimeMillis()) {
        if (!enabled || busy) return
        val before = _state.value
        _state.value = UpdateState.Checking
        try {
            val release = withContext(Dispatchers.IO) { latest() }
            val newer = release?.takeIf { isNewer(it.version, installed) }
            // 새 버전이 있으면 하루를 기다리지 않는다. 업데이트할 때까지 켤 때마다 알린다.
            saveLastCheck(if (newer == null) now else 0)
            _state.value = if (newer != null) UpdateState.Available(newer) else UpdateState.Latest
        } catch (e: CancellationException) {
            _state.value = before
            throw e
        } catch (_: Exception) {
            _state.value = if (quiet) before else UpdateState.Failed(Trouble.Check)
        }
    }

    suspend fun downloadAndInstall() {
        val release = when (val s = _state.value) {
            is UpdateState.Available -> s.release
            is UpdateState.Failed -> s.release ?: return
            else -> return
        }
        _state.value = UpdateState.Downloading(release, 0)
        try {
            val apk = withContext(Dispatchers.IO) { fetch(release).also(verify) }
            _state.value = UpdateState.Installing(release)
            install(apk)
        } catch (e: CancellationException) {
            _state.value = UpdateState.Available(release)
            throw e
        } catch (e: Exception) {
            val trouble = when {
                e is MismatchException -> Trouble.Mismatch
                _state.value is UpdateState.Installing -> Trouble.Install
                else -> Trouble.Download
            }
            _state.value = UpdateState.Failed(trouble, release)
        }
    }

    /** 시스템 설치 화면에서 온 답. 사용자가 취소했으면 다시 설치할 수 있는 상태로 돌린다. */
    fun installEnded(cancelled: Boolean) {
        val s = _state.value as? UpdateState.Installing ?: return
        _state.value = if (cancelled) UpdateState.Available(s.release) else UpdateState.Failed(Trouble.Install, s.release)
    }

    private fun connect(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "kkoe-jumeoni/$installed")
    }

    private fun latest(): Release? {
        val http = connect(latestUrl).apply { setRequestProperty("Accept", "application/vnd.github+json") }
        try {
            // 아직 릴리스가 없는 레포는 404를 준다
            if (http.responseCode == 404) return null
            if (http.responseCode != 200) throw IOException("HTTP ${http.responseCode}")
            return parseRelease(http.inputStream.bufferedReader().use { it.readText() }, downloadPrefix)
        } finally {
            http.disconnect()
        }
    }

    private suspend fun fetch(release: Release): File {
        val apk = File(dir, "kkoe-jumeoni-${release.version}.apk")
        val part = File(dir, "${apk.name}.part")
        dir.mkdirs()
        dir.listFiles()?.filter { it != apk }?.forEach { it.delete() }
        if (apk.isFile && apk.length() == release.size && sha256(apk) == release.sha256) return apk
        apk.delete()
        val http = connect(release.apkUrl)
        try {
            if (http.responseCode != 200) throw IOException("HTTP ${http.responseCode}")
            http.inputStream.use { input ->
                part.outputStream().use { out ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        kotlin.coroutines.coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > release.size) throw MismatchException("릴리스에 적힌 크기보다 크다")
                        out.write(buffer, 0, read)
                        _state.value = UpdateState.Downloading(release, (total * 100 / release.size).toInt())
                    }
                }
            }
            if (part.length() != release.size || sha256(part) != release.sha256) throw MismatchException("크기나 해시가 릴리스와 다르다")
            if (!part.renameTo(apk)) throw IOException("받은 파일을 옮기지 못했다")
            return apk
        } finally {
            http.disconnect()
            part.delete()
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
