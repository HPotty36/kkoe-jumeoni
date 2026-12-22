package dev.kkoejumeoni.update

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.InetSocketAddress
import java.security.MessageDigest

class UpdaterTest {
    @get:Rule val folder = TemporaryFolder()
    private lateinit var server: HttpServer
    private val apk = ByteArray(200_000) { (it * 31).toByte() }
    private var served = apk
    private var tag = "v0.3.0"
    private var status = 200
    private var checks = 0
    private var last = 0L
    private var installedFile: File? = null
    private val base get() = "http://127.0.0.1:${server.address.port}"

    @Before fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/latest") { x ->
            checks++
            val sha = MessageDigest.getInstance("SHA-256").digest(apk).joinToString("") { "%02x".format(it) }
            val body = """{"tag_name":"$tag","body":"## 바뀐 점\r\n- **주머니** 그림\r\n\r\n---\r\n설치 안내","assets":[{"name":"readme.txt","browser_download_url":"$base/x"},{"name":"kkoe.apk","size":${apk.size},"digest":"sha256:$sha","browser_download_url":"$base/dl/kkoe.apk"}]}""".toByteArray()
            x.sendResponseHeaders(status, body.size.toLong()); x.responseBody.use { it.write(body) }
        }
        server.createContext("/dl/") { x -> x.sendResponseHeaders(200, served.size.toLong()); x.responseBody.use { it.write(served) } }
        server.start()
    }

    @After fun stop() = server.stop(0)

    private fun updater(installed: String = "0.2.0", verify: (File) -> Unit = {}, install: suspend (File) -> Unit = { installedFile = it }) =
        Updater(installed, true, File(folder.root, "update"), verify, install, { last }, { last = it }, "$base/latest", "$base/dl/")

    @Test fun `새 버전을 찾아 받고 설치 화면에 넘긴다`() = runBlocking {
        val u = updater()
        u.check()
        assertEquals("바뀐 점\n• 주머니 그림", (u.state.value as UpdateState.Available).release.notes)
        u.downloadAndInstall()
        assertTrue(u.state.value is UpdateState.Installing)
        assertArrayEquals(apk, installedFile!!.readBytes())
    }

    @Test fun `같은 버전이면 최신이라고 한다`() = runBlocking {
        val u = updater("0.3.0").apply { check() }
        assertEquals(UpdateState.Latest, u.state.value)
    }

    @Test fun `내용이 바뀐 파일은 설치하지 않고 지운다`() = runBlocking {
        served = apk.copyOf().also { it[100] = 0 }
        val u = updater().apply { check(); downloadAndInstall() }
        assertEquals(Trouble.Mismatch, (u.state.value as UpdateState.Failed).trouble)
        assertNull(installedFile)
        assertEquals(0, File(folder.root, "update").listFiles()!!.size)
    }

    @Test fun `더 큰 파일은 끝까지 받지 않는다`() = runBlocking {
        served = apk + ByteArray(500_000)
        val u = updater().apply { check(); downloadAndInstall() }
        assertEquals(Trouble.Mismatch, (u.state.value as UpdateState.Failed).trouble)
    }

    @Test fun `서명 검사에 걸리면 설치하지 않는다`() = runBlocking {
        val u = updater(verify = { throw MismatchException("다른 키") }).apply { check(); downloadAndInstall() }
        assertEquals(Trouble.Mismatch, (u.state.value as UpdateState.Failed).trouble)
        assertNull(installedFile)
    }

    @Test fun `설치 화면에서 취소하면 다시 설치할 수 있다`() = runBlocking {
        val u = updater().apply { check(); downloadAndInstall(); installEnded(cancelled = true) }
        assertTrue(u.state.value is UpdateState.Available)
        u.downloadAndInstall()
        assertTrue(u.state.value is UpdateState.Installing)
    }

    @Test fun `하루에 한 번만 조용히 확인하고 실패는 알리지 않는다`() = runBlocking {
        val day = 24 * 60 * 60 * 1000L
        val u = updater("0.3.0")
        u.checkIfDue(10 * day); u.checkIfDue(10 * day + 1000)
        assertEquals(1, checks)
        status = 500
        u.checkIfDue(11 * day + 1)
        assertEquals(UpdateState.Latest, u.state.value)
        u.check()
        assertEquals(Trouble.Check, (u.state.value as UpdateState.Failed).trouble)
    }

    @Test fun `찾아 둔 새 버전은 앱을 다시 켜도 알린다`() = runBlocking {
        updater("0.1.0").checkIfDue(now = 1_000_000_000_000)
        val reopened = updater("0.1.0")
        reopened.checkIfDue(now = 1_000_000_060_000)
        assertTrue(reopened.state.value is UpdateState.Available)
    }

    @Test fun `해시가 없거나 다른 곳의 파일이면 쓰지 않는다`() {
        fun json(url: String, digest: String) = """{"tag_name":"v9","assets":[{"name":"a.apk","size":1,$digest"browser_download_url":"$url"}]}"""
        val good = "https://github.com/$REPO/releases/download/"
        assertNull(parseRelease(json("${good}v9/a.apk", ""), good))
        assertNull(parseRelease(json("https://example.com/a.apk", "\"digest\":\"sha256:ab\","), good))
        assertEquals("9", parseRelease(json("${good}v9/a.apk", "\"digest\":\"sha256:ab\","), good)!!.version)
    }

    @Test fun `버전은 숫자로 견준다`() {
        assertTrue(isNewer("0.10.0", "0.9.9")); assertTrue(isNewer("1.0", "0.9.9")); assertTrue(isNewer("0.2.1", "0.2"))
        assertFalse(isNewer("0.2.0", "0.2")); assertFalse(isNewer("0.1.9", "0.2.0"))
    }
}
