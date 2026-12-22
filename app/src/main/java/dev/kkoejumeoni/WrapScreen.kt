package dev.kkoejumeoni

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** 직접 주머니를 싸는 화면. [before]가 있으면 고쳐 싼다. */
@Composable
fun WrapScreen(before: OwnPouch?, onTie: (whenText: String, line: String, more: String, cloth: Int) -> Unit, onLeave: () -> Unit) {
    val p = LocalPalette.current
    var whenText by rememberSaveable { mutableStateOf(before?.whenText.orEmpty()) }
    var line by rememberSaveable { mutableStateOf(before?.line.orEmpty()) }
    var more by rememberSaveable { mutableStateOf(before?.more.orEmpty()) }
    var cloth by rememberSaveable { mutableIntStateOf(before?.cloth ?: 0) }
    var asking by remember { mutableStateOf(false) }

    val changed = whenText != before?.whenText.orEmpty() || line != before?.line.orEmpty() || more != before?.more.orEmpty()
    val leave = { if (changed) asking = true else onLeave() }
    BackHandler { leave() }

    Column(Modifier.fillMaxSize().background(p.backdrop).imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(leave, p.ink, if (before == null) "새로 싸기" else "고쳐 싸기")
        Column(Modifier.widthIn(max = 560.dp).weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).navigationBarsPadding()) {
            PouchPicture(Looks.cloth(cloth), 168.dp, Modifier.align(Alignment.CenterHorizontally))
            Row(
                Modifier.align(Alignment.CenterHorizontally).horizontalScroll(rememberScrollState()).padding(top = 8.dp).selectableGroup(),
                Arrangement.spacedBy(4.dp),
            ) {
                Looks.cloths.forEachIndexed { i, (name, look) ->
                    val chosen = i == cloth
                    Box(
                        Modifier.clip(RoundedCornerShape(12.dp))
                            .border(2.dp, if (chosen) p.ink else Color.Transparent, RoundedCornerShape(12.dp))
                            .selectable(chosen, role = Role.RadioButton) { cloth = i }
                            .semantics { contentDescription = "$name 천" }.padding(6.dp),
                    ) { PouchPicture(look, 50.dp) }
                }
            }

            Label("언제 열까요")
            Field(whenText, { whenText = it }, "발표를 망쳤을 때", p.field, p.ink, "언제 열까요", max = 24)
            Label("꾀 한 줄")
            Field(line, { line = it }, "버스 말고 걸어서 집에 간다", p.field, p.ink, "꾀 한 줄", max = 24)
            Label("덧붙일 말")
            Field(more, { more = it }, "안 적어도 됩니다", p.field, p.ink, "덧붙일 말", lines = 4, max = 1000)

            Text("묶고 나면 열기 전까지 안에 적은 글이 보이지 않습니다.".keepWords(), Modifier.padding(top = 20.dp, bottom = 12.dp), style = Type.small, color = p.quiet)
            BigButton("묶기", p.ink, p.backdrop, enabled = whenText.isNotBlank() && line.isNotBlank()) { onTie(whenText, line, more, cloth) }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (asking) Confirm(
        "쓰던 글을 두고 나갈까요?", "묶지 않은 글은 남지 않습니다.", "나가기", no = "계속 쓰기",
        onYes = { asking = false; onLeave() }, onNo = { asking = false },
    )
}

@Composable
private fun Label(text: String) = Text(text, Modifier.padding(top = 24.dp, bottom = 8.dp), style = Type.section, color = LocalPalette.current.ink)
