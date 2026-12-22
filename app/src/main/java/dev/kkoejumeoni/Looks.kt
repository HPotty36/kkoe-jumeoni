package dev.kkoejumeoni

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** 누비 바느질의 짜임. 색과 함께 주머니를 구분하는 유일한 무늬다. */
enum class Weave {
    /** 가는 줄 */ Fine,
    /** 두 줄씩 */ Pair,
    /** 땀이 보이는 줄 */ Stitch,
    /** 넓은 색동 줄 */ Band,
}

/** 주머니 한 벌의 천. 겉감과 끈 두 색으로 끝내고, 안감은 끈과 같은 계열의 색으로 쪽지 화면을 채운다. */
data class Look(
    val silk: Color,
    val cord: Color,
    val lining: Color = cord,
    val weave: Weave = Weave.Fine,
    /** 모서리가 각진 귀주머니. 직접 싼 주머니에 쓴다. */
    val eared: Boolean = false,
)

/** 검은 바탕에서는 어두운 끈이 묻히므로 어두운 만큼 밝힌다. */
fun Look.onBlack(): Look {
    val tone = .3f * cord.red + .59f * cord.green + .11f * cord.blue
    return copy(cord = lerp(cord, Color.White, ((.42f - tone) / .42f).coerceIn(0f, 1f) * .6f))
}

object Looks {
    // 전통 염색 이름을 그대로 쓴다: 쪽, 옥색, 소색, 다홍, 먹, 자주, 치자, 담홍, 초록, 벽색, 감색, 연두
    private val jjok = Color(0xFF1F3A73)
    private val ok = Color(0xFF7FA89C)
    private val so = Color(0xFFE7E4DC)
    private val hong = Color(0xFFB23A2B)
    private val meok = Color(0xFF29282D)
    private val jaju = Color(0xFF5B2140)
    private val chija = Color(0xFFD9A63A)
    private val cho = Color(0xFF2F6650)

    val jjokFine = Look(jjok, Color(0xFFCF4630), Color(0xFFB83A28))
    val okPair = Look(ok, Color(0xFF6B2A4B), Color(0xFF7A3A5C), Weave.Pair)
    val soStitch = Look(so, Color(0xFF2A4C97), weave = Weave.Stitch)
    val hongBand = Look(hong, Color(0xFF1E3A5C), Color(0xFF27478F), Weave.Band)
    val soFine = Look(so, Color(0xFF2E6A52), Color(0xFF1F6B52))
    val meokFine = Look(meok, Color(0xFFC03A28), Color(0xFFA92A20))
    val jajuStitch = Look(jaju, ok, Color(0xFF356F63), Weave.Stitch)
    val chijaPair = Look(chija, Color(0xFF7C2430), Color(0xFF8E2C2A), Weave.Pair)
    val damFine = Look(Color(0xFFD58A97), Color(0xFF2F5E4E), Color(0xFF2C5E4C))
    val choBand = Look(cho, chija, Color(0xFF8A5A12), Weave.Band)
    val byeokStitch = Look(Color(0xFF5C8DB8), Color(0xFF7A2F4A), Color(0xFF83324D), Weave.Stitch)
    val namFine = Look(Color(0xFF1E3A5C), chija, Color(0xFF7A5A14))
    val gamPair = Look(Color(0xFFC4692F), Color(0xFF1F3A73), Color(0xFF1F3F78), Weave.Pair)
    val yeonFine = Look(Color(0xFF8E9F4A), Color(0xFF8F2B49))
    val hongStitch = Look(Color(0xFF8C2F2A), Color(0xFFC9D2E4), Color(0xFF2B3F66), Weave.Stitch)

    /** 직접 쌀 때 고르는 천. 저장 파일에는 순번이 남으므로 순서를 바꾸지 말고 뒤에만 더한다. */
    val cloths: List<Pair<String, Look>> = listOf(
        "자주" to jajuStitch.copy(eared = true),
        "쪽빛" to jjokFine.copy(eared = true),
        "치자" to chijaPair.copy(eared = true),
        "옥색" to okPair.copy(eared = true),
        "다홍" to hongBand.copy(eared = true),
        "먹" to meokFine.copy(eared = true),
        "연두" to yeonFine.copy(eared = true),
        "소색" to soFine.copy(eared = true),
    )

    fun cloth(index: Int): Look = cloths[index.coerceIn(cloths.indices)].second
}
