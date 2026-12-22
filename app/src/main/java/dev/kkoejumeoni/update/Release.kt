package dev.kkoejumeoni.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

const val REPO = "HPotty36/kkoe-jumeoni"

data class Release(val version: String, val notes: String, val apkUrl: String, val size: Long, val sha256: String)

/**
 * GitHub의 releases/latest 응답에서 APK를 찾는다. 해시가 없거나 [downloadPrefix] 밖의 주소면 쓰지 않는다.
 * 쓸 만한 릴리스가 아니면 null.
 */
fun parseRelease(text: String, downloadPrefix: String): Release? {
    val root: JsonObject = Json.parseToJsonElement(text).jsonObject
    fun JsonObject.text(key: String) = get(key)?.jsonPrimitive?.takeIf { it.isString }?.content
    val version = root.text("tag_name")?.removePrefix("v") ?: return null
    if (!version.matches(Regex("\\d+(\\.\\d+)*"))) return null
    val apk = root["assets"]?.jsonArray?.map { it.jsonObject }?.firstOrNull { it.text("name")?.endsWith(".apk") == true } ?: return null
    val url = apk.text("browser_download_url")?.takeIf { it.startsWith(downloadPrefix) } ?: return null
    val sha = apk.text("digest")?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase() ?: return null
    val size = apk["size"]?.jsonPrimitive?.longOrNull?.takeIf { it > 0 } ?: return null
    return Release(version, plainNotes(root.text("body").orEmpty()), url, size, sha)
}

/** 릴리스 글에서 앱 안에 보여 줄 부분. 가로줄(---) 아래는 내려받는 사람을 위한 안내라 뺀다. */
internal fun plainNotes(body: String): String = body.replace("\r", "").substringBefore("\n---").lines()
    .map { it.trim().removePrefix("## ").replace("**", "").replace("`", "").replace(Regex("^[-*] "), "• ") }
    .filter { it.isNotEmpty() }.joinToString("\n")

fun isNewer(candidate: String, installed: String): Boolean {
    fun parts(v: String) = v.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
    val a = parts(candidate)
    val b = parts(installed)
    for (i in 0 until maxOf(a.size, b.size)) {
        val d = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
        if (d != 0) return d > 0
    }
    return false
}
