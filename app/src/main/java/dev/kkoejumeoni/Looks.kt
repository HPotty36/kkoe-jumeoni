package dev.kkoejumeoni

import androidx.compose.ui.graphics.Color

/** 겉감의 짜임. 색과 함께 주머니를 구분하는 유일한 무늬다. */
enum class Weave {
    /** 주름만 잡은 민무늬 */ Plain,
    /** 아랫단을 덧댄 것 */ Hem,
    /** 땀이 보이는 누비 */ Stitch,
    /** 넓은 색동 줄 */ Band,
}

/**
 * 주머니 한 벌의 천. 안감은 첫 화면의 조각, 끈 푸는 화면, 쪽지 화면의 바탕이 된다.
 * 끈은 겉감과 안감 위에서 모두 보여야 한다.
 */
data class Look(
    val silk: Color,
    val cord: Color,
    val lining: Color,
    val weave: Weave = Weave.Plain,
    /** 모서리가 각진 귀주머니. 직접 싼 주머니에 쓴다. */
    val eared: Boolean = false,
)

object Looks {
    // 전통 염색 이름을 그대로 쓴다: 쪽, 옥색, 소색, 다홍, 먹, 자주, 치자, 담홍, 초록, 벽색, 감색, 연두, 백색
    private val jjok = Color(0xFF1F3A73)
    private val ok = Color(0xFF8FC0B0)
    private val so = Color(0xFFEDE8DC)
    private val hong = Color(0xFFD2452F)
    private val meok = Color(0xFF29282D)
    private val jaju = Color(0xFF5B2140)
    private val chija = Color(0xFFE0A72E)
    private val dam = Color(0xFFE39AA6)
    private val gam = Color(0xFFD9762F)
    private val baek = Color(0xFFFBFBFA)

    val jjokPlain = Look(jjok, chija, Color(0xFFB83A28))
    val okHem = Look(ok, baek, Color(0xFF7A3A5C), Weave.Hem)
    val soStitch = Look(so, gam, Color(0xFF2A4C97), Weave.Stitch)
    val hongBand = Look(hong, chija, Color(0xFF27478F), Weave.Band)
    val soPlain = Look(so, meok, Color(0xFF1F6B52))
    val meokPlain = Look(meok, chija, Color(0xFFA92A20))
    val jajuStitch = Look(jaju, dam, Color(0xFF356F63), Weave.Stitch)
    val chijaHem = Look(chija, baek, Color(0xFF8E2C2A), Weave.Hem)
    val damPlain = Look(dam, so, Color(0xFF2C5E4C))
    val choBand = Look(Color(0xFF1D4638), chija, Color(0xFF8A5A12), Weave.Band)
    val byeokStitch = Look(Color(0xFF5C97CC), so, Color(0xFF83324D), Weave.Stitch)
    val namBand = Look(Color(0xFF1E3A5C), so, Color(0xFF7A5A14), Weave.Band)
    val gamHem = Look(gam, so, Color(0xFF1F3F78), Weave.Hem)
    val yeonPlain = Look(Color(0xFFA3B44E), so, Color(0xFF8F2B49))
    val hongStitch = Look(Color(0xFFB33A33), so, Color(0xFF2B3F66), Weave.Stitch)

    /** 직접 쌀 때 고르는 천. 저장 파일에는 순번이 남으므로 순서를 바꾸지 말고 뒤에만 더한다. */
    val cloths: List<Pair<String, Look>> = listOf(
        "자주" to jajuStitch.copy(eared = true),
        "쪽빛" to jjokPlain.copy(eared = true),
        "치자" to chijaHem.copy(eared = true),
        "옥색" to okHem.copy(eared = true),
        "다홍" to hongBand.copy(eared = true),
        "먹" to meokPlain.copy(eared = true),
        "연두" to yeonPlain.copy(eared = true),
        "소색" to soPlain.copy(eared = true),
    )

    fun cloth(index: Int): Look = cloths[index.coerceIn(cloths.indices)].second
}
