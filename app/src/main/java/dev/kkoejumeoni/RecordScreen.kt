package dev.kkoejumeoni

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.kkoejumeoni.update.UpdatePart
import dev.kkoejumeoni.update.UpdateState

@Composable
fun RecordScreen(openings: List<Opening>, onClear: () -> Unit, onBack: () -> Unit) {
    val p = LocalPalette.current
    var asking by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(p.backdrop), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(onBack, p.ink, "풀어 본 기록")
        if (openings.isEmpty()) {
            Text(
                "아직 푼 주머니가 없습니다. 주머니를 풀면 날짜와 그때 남긴 말이 여기에 모입니다.".keepWords(),
                Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), style = Type.body, color = p.quiet,
            )
        } else LazyColumn(
            Modifier.widthIn(max = 560.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 8.dp, bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            items(openings.asReversed(), key = { it.id }) { o ->
                Row {
                    PouchPicture(lookOf(o), 56.dp)
                    Column(Modifier.padding(start = 14.dp, top = 6.dp)) {
                        Text(o.title.keepWords(), style = Type.section, color = p.ink)
                        Text(fullDate(o.at), style = Type.small, color = p.quiet)
                        if (o.note.isNotEmpty()) Text(o.note.keepWords(), Modifier.padding(top = 6.dp), style = Type.body, color = p.ink)
                    }
                }
            }
            item { TextAction("기록 모두 지우기", p.quiet, Modifier.offset(x = (-10).dp)) { asking = true } }
        }
    }
    if (asking) Confirm(
        "기록을 모두 지울까요?", "날짜와 남긴 말이 모두 사라지고 되돌릴 수 없습니다. 주머니는 그대로 있습니다.", "지우기",
        onYes = { asking = false; onClear() }, onNo = { asking = false },
    )
}

private fun lookOf(o: Opening): Look =
    if (o.cloth >= 0) Looks.cloth(o.cloth) else builtInPouches.find { it.id == o.pouchId }?.look ?: Looks.cloth(0)

@Composable
fun AboutScreen(update: UpdateState, onCheck: () -> Unit, onInstall: () -> Unit, onBack: () -> Unit) {
    val p = LocalPalette.current
    val assets = LocalContext.current.assets
    val licenses = remember {
        listOf("pretendard_OFL.txt", "songmyung_OFL.txt").joinToString("\n\n\n") { name -> assets.open(name).bufferedReader().use { it.readText().trim() } }
    }
    var showLicenses by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(p.backdrop), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(onBack, p.ink, "이 앱에 대해")
        Column(Modifier.widthIn(max = 560.dp).weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).navigationBarsPadding()) {
            Text("업데이트", Modifier.padding(top = 8.dp, bottom = 6.dp).semantics { heading() }, style = Type.section, color = p.ink)
            UpdatePart(BuildConfig.VERSION_NAME, update, onCheck, onInstall)
            Spacer(Modifier.height(16.dp))
            Part("주머니 세 개", "제갈량은 오나라로 떠나는 조운에게 비단 주머니 세 개를 주며 언제 열지도 함께 일렀습니다. 도착하면 첫 번째, 연말이 되면 두 번째, 달아날 길이 없을 때 세 번째. 이 앱의 주머니에도 열 때가 적혀 있습니다.")
            Part("저장", "적은 글과 기록은 이 기기에만 저장됩니다. 인터넷은 GitHub에 새 버전이 있는지 확인하고 받을 때만 씁니다. 기기에서 백업을 켜 두었다면 안드로이드 백업에는 함께 들어갑니다.")
            Part("고사", "삼국지연의(나관중)와 정사 삼국지(진수) 원문에서 찾아 줄여 썼습니다. 연의에는 지어낸 이야기가 섞여 있습니다. 쪽지마다 출처를 적었습니다.")
            Part("그림", "첫 화면은 여러 색 천을 이어 붙인 조각보에서 가져왔습니다. 조각마다 그 주머니의 안감 색입니다. 둥근 것은 두루주머니, 직접 싸는 각진 것은 귀주머니입니다. 끈은 옷고름처럼 고 하나를 내어 묶었습니다.")
            Part("글꼴", "본문은 프리텐다드, 쪽지는 송명입니다. 둘 다 SIL 오픈 폰트 라이선스를 따릅니다.")
            TextAction(if (showLicenses) "라이선스 접기" else "라이선스 전문 보기", p.quiet, Modifier.offset(x = (-14).dp)) { showLicenses = !showLicenses }
            if (showLicenses) Text(licenses, style = Type.small, color = p.quiet)
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun Part(title: String, body: String) {
    val p = LocalPalette.current
    Text(title, Modifier.padding(top = 20.dp, bottom = 6.dp).semantics { heading() }, style = Type.section, color = p.ink)
    Text(body.keepWords(), style = Type.body, color = p.ink)
}
