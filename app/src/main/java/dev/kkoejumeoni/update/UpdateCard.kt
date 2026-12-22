package dev.kkoejumeoni.update

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.kkoejumeoni.BigButton
import dev.kkoejumeoni.LocalPalette
import dev.kkoejumeoni.Type
import dev.kkoejumeoni.keepWords

/** 새 버전이 있을 때만 첫 화면에 나오는 한 줄. */
@Composable
fun UpdateLine(state: UpdateState, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val version = state.release?.version ?: return
    Row(
        modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 48.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("새 버전 $version", Modifier.weight(1f), style = Type.body, color = color)
        Text(if (state is UpdateState.Downloading) "${state.percent}%" else "업데이트", style = Type.button, color = color)
    }
}

/** '이 앱에 대해' 화면의 업데이트 칸. */
@Composable
fun UpdatePart(installed: String, state: UpdateState, onCheck: () -> Unit, onInstall: () -> Unit) {
    val p = LocalPalette.current
    val message = when (state) {
        UpdateState.Idle, UpdateState.Checking -> "지금 버전은 ${installed}입니다."
        UpdateState.Latest -> "지금 버전(${installed})이 가장 새 버전입니다."
        is UpdateState.Available -> "새 버전(${state.release.version})이 있습니다. 지금 버전은 ${installed}입니다."
        is UpdateState.Downloading -> "새 버전(${state.release.version})을 받고 있습니다."
        is UpdateState.Installing -> "설치 화면에서 확인을 눌러 주세요. 설치가 끝나면 앱이 닫힙니다. 기록은 그대로 남습니다."
        is UpdateState.Failed -> when (state.trouble) {
            Trouble.Check -> "확인하지 못했습니다. 인터넷 연결을 보고 다시 눌러 주세요."
            Trouble.Download -> "받다가 끊겼습니다. 인터넷 연결을 보고 다시 눌러 주세요."
            Trouble.Mismatch -> "받은 파일이 릴리스와 달라 설치하지 않았습니다. 다시 받아도 같으면 GitHub에서 직접 받으세요."
            Trouble.Install -> "설치하지 못했습니다. 저장 공간을 확인하고 다시 눌러 주세요."
        }
    }
    val release = state.release
    Column {
        Text(message.keepWords(), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = Type.body, color = p.ink)
        if (state is UpdateState.Available && state.release.notes.isNotEmpty()) {
            Text(state.release.notes.keepWords(), Modifier.padding(top = 10.dp), style = Type.small, color = p.quiet)
        }
        val label = when {
            state is UpdateState.Checking -> "확인하는 중"
            state is UpdateState.Downloading -> "받는 중 ${state.percent}%"
            state is UpdateState.Installing -> "설치 화면 기다리는 중"
            release != null -> "${release.version} 받아서 설치"
            else -> "업데이트 확인"
        }
        val idle = state !is UpdateState.Checking && state !is UpdateState.Downloading && state !is UpdateState.Installing
        BigButton(label, p.ink, p.backdrop, Modifier.padding(top = 14.dp), enabled = idle) { if (release != null) onInstall() else onCheck() }
    }
}
