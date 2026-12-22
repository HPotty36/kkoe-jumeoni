package dev.kkoejumeoni

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val drawn = HashMap<Pair<Look, Int>, ImageBitmap>()

/** 멈춰 있는 주머니. 획이 많아서 크기마다 한 번만 그려 두고 다시 쓴다. */
@Composable
fun PouchPicture(cloth: Look, size: Dp, modifier: Modifier = Modifier) {
    val look = if (LocalPalette.current.dark) cloth.onBlack() else cloth
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bitmap = remember(look, px) {
        drawn.getOrPut(look to px) {
            ImageBitmap(px, px).also { image ->
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(px.toFloat(), px.toFloat())) {
                    pouchSpace(px.toFloat()) { drawPouch(look, px.toFloat()) }
                }
            }
        }
    }
    Image(bitmap, null, modifier.size(size))
}

@Composable
fun TopBar(onBack: (() -> Unit)?, color: Color, title: String = "", trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.windowInsetsPadding(WindowInsets.statusBars).fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) IconButton(onBack) { Icon(painterResource(R.drawable.ic_back), "뒤로", tint = color) }
        if (title.isNotEmpty()) Text(title, Modifier.padding(start = if (onBack == null) 16.dp else 4.dp), style = Type.section, color = color)
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun TextAction(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(48.dp, 48.dp).padding(horizontal = 14.dp),
        Alignment.Center,
    ) { Text(text, style = Type.button, color = color) }
}

@Composable
fun BigButton(text: String, container: Color, content: Color, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (enabled) container else container.copy(alpha = .28f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 56.dp).padding(16.dp),
        Alignment.Center,
    ) { Text(text, style = Type.button, color = content) }
}

@Composable
fun Field(
    value: String, onChange: (String) -> Unit, hint: String, container: Color, content: Color,
    label: String, modifier: Modifier = Modifier, lines: Int = 1, max: Int = 1000,
) {
    BasicTextField(
        value, { onChange(it.take(max).let { t -> if (lines == 1) t.replace('\n', ' ') else t }) },
        modifier.fillMaxWidth().semantics { contentDescription = label },
        textStyle = Type.body.copy(color = content), singleLine = lines == 1, minLines = lines,
        cursorBrush = SolidColor(content),
        decorationBox = { inner ->
            Box(Modifier.clip(RoundedCornerShape(14.dp)).background(container).padding(horizontal = 16.dp, vertical = 14.dp)) {
                if (value.isEmpty()) Text(hint, style = Type.body, color = content.copy(alpha = .52f))
                inner()
            }
        },
    )
}

private data class Line(val number: String, val name: String)

private val helpLines = listOf(Line("109", "자살예방 상담전화"), Line("1577-0199", "정신건강 위기상담전화"))

/** 꾀로 넘길 수 없는 날을 위한 전화번호. 걸이 화면 끝과 모든 쪽지 끝에 둔다. */
@Composable
fun HelpLines(color: Color, quiet: Color, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier.fillMaxWidth()) {
        Text("꾀로 안 되는 날에는 사람에게 전화하세요.".keepWords(), style = Type.section, color = color)
        Text("두 곳 모두 24시간 받습니다.".keepWords(), Modifier.padding(top = 2.dp, bottom = 6.dp), style = Type.small, color = quiet)
        for (line in helpLines) Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = "전화 걸기", role = Role.Button) { dial(context, line.number) }
                .defaultMinSize(minHeight = 52.dp).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(line.name, Modifier.weight(1f), style = Type.body, color = color)
            Text(line.number, style = Type.button, color = color)
        }
    }
}

private fun dial(context: Context, number: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "이 기기에서는 전화를 걸 수 없습니다. 다른 전화로 ${number}번에 걸어 주세요.", Toast.LENGTH_LONG).show()
    }
}
