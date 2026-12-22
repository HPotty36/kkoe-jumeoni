package dev.kkoejumeoni

import android.app.Application
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kkoejumeoni.update.Updater
import dev.kkoejumeoni.update.installApk
import dev.kkoejumeoni.update.verifyUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

class KkoeApp : Application() {
    val store by lazy { Store(File(filesDir, "book.json")) }

    /** 화면을 돌리거나 나가도 받던 업데이트가 이어지도록 앱과 함께 산다. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val updater by lazy {
        val prefs = getSharedPreferences("update", MODE_PRIVATE)
        Updater(
            BuildConfig.VERSION_NAME, enabled = !BuildConfig.DEBUG, dir = File(cacheDir, "update"),
            verify = { verifyUpdate(this, it) }, install = { installApk(this, it) },
            lastCheck = { prefs.getLong("lastCheck", 0) }, saveLastCheck = { prefs.edit().putLong("lastCheck", it).apply() },
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as KkoeApp
        if (savedInstanceState == null) app.scope.launch { app.updater.checkIfDue() }
        setContent { KkoeTheme { App(app.store, app.updater, app.scope) } }
    }
}

private fun OwnPouch.toPouch() = Pouch(id, whenText, line, more, "", "${shortDate(tiedAt)}에 내가 싼 주머니", Looks.cloth(cloth), own = true)

/** 화면 이름을 '|'로 이은 뒤로 가기 목록. 화면 회전과 프로세스 종료 뒤에도 그대로 돌아온다. */
@Composable
private fun App(store: Store, updater: Updater, scope: CoroutineScope) {
    val book by store.book.collectAsStateWithLifecycle()
    val update by updater.state.collectAsStateWithLifecycle()
    val saveFailed by store.saveFailed.collectAsStateWithLifecycle()
    var path by rememberSaveable { mutableStateOf("home") }
    val screens = rememberSaveableStateHolder()
    val context = LocalContext.current

    fun go(screen: String) { path = "$path|$screen" }
    fun back() {
        val gone = path.substringAfterLast('|')
        path = path.substringBeforeLast('|', "home")
        screens.removeState(gone)
    }
    fun home() {
        path.split('|').filter { it != "home" }.forEach(screens::removeState)
        path = "home"
    }

    LaunchedEffect(saveFailed) {
        if (saveFailed) {
            Toast.makeText(context, "저장하지 못했습니다. 기기에 남은 저장 공간을 확인하세요.", Toast.LENGTH_LONG).show()
            store.saveFailureShown()
        }
    }

    AnimatedContent(path.substringAfterLast('|'), transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) }, label = "screen") { screen ->
        screens.SaveableStateProvider(screen) {
            val id = screen.substringAfter('/', "")
            val dark = LocalPalette.current.dark
            val bars = rememberBars()
            // 사라지던 화면으로 곧바로 돌아와도 다시 맞추도록, 앞에 나와 있을 때만 건다
            val front = path.substringAfterLast('|') == screen
            when (screen.substringBefore('/')) {
                "open" -> {
                    // 버린 뒤 사라지는 전환 동안에도 그릴 수 있게 처음 받은 주머니를 쥐고 있는다
                    val pouch = remember { builtInPouches.find { it.id == id } ?: book.own.find { it.id == id }?.toPouch() }
                    if (pouch != null && front) LaunchedEffect(Unit) { bars(onCloth(pouch.look.lining) == Color.White) }
                    if (pouch == null) LaunchedEffect(Unit) { home() } else OpenScreen(
                        pouch,
                        earlier = { except -> store.book.value.openings.filter { it.pouchId == id && it.id != except && it.note.isNotEmpty() }.takeLast(3).asReversed() },
                        onUntie = { store.open(pouch) },
                        onNote = store::writeNote,
                        onLeave = ::home,
                        onRewrap = { go("wrap/$id") },
                        onDiscard = { store.discard(id); home() },
                    )
                }
                "wrap" -> {
                    if (front) LaunchedEffect(dark) { bars(dark) }
                    WrapScreen(
                        remember { book.own.find { it.id == id } },
                        onTie = { whenText, line, more, cloth -> store.tie(id.ifEmpty { null }, whenText, line, more, cloth); home() },
                        onLeave = { if (id.isEmpty()) home() else back() },
                    )
                }
                "record" -> { if (front) LaunchedEffect(dark) { bars(dark) }; BackHandler { home() }; RecordScreen(book.openings, store::clearOpenings, ::home) }
                "about" -> { if (front) LaunchedEffect(dark) { bars(dark) }; BackHandler { home() }; AboutScreen(update, { scope.launch { updater.check() } }, { scope.launch { updater.downloadAndInstall() } }, ::home) }
                else -> {
                    if (front) LaunchedEffect(Unit) { bars(onCloth(Wrapper) == Color.White) }
                    HomeScreen(
                        remember(book.own) { book.own.map { it.toPouch() } },
                        remember(book.openings) { book.openings.associate { it.pouchId to it.at } },
                        onOpen = { go("open/${it.id}") }, onWrap = { go("wrap") }, onRecord = { go("record") }, onAbout = { go("about") },
                        update = update,
                    )
                }
            }
        }
    }
}

/** 상태 표시줄 글자색을 화면 바탕에 맞춘다. 인자는 바탕이 어두운지. */
@Composable
private fun rememberBars(): (Boolean) -> Unit {
    val activity = LocalActivity.current as? ComponentActivity
    return remember(activity) {
        { dark ->
            val style = if (dark) SystemBarStyle.dark(TRANSPARENT) else SystemBarStyle.light(TRANSPARENT, TRANSPARENT)
            activity?.enableEdgeToEdge(style, style)
        }
    }
}
