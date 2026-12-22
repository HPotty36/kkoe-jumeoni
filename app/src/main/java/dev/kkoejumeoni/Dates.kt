package dev.kkoejumeoni

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun at(millis: Long, zone: ZoneId) = Instant.ofEpochMilli(millis).atZone(zone)

/** 올해면 "12월 23일", 지난해면 "2025년 12월 23일". */
fun shortDate(millis: Long, zone: ZoneId = ZoneId.systemDefault(), today: LocalDate = LocalDate.now(zone)): String {
    val time = at(millis, zone)
    return time.format(DateTimeFormatter.ofPattern(if (time.year == today.year) "M월 d일" else "yyyy년 M월 d일", Locale.KOREAN))
}

fun fullDate(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    at(millis, zone).format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE a h:mm", Locale.KOREAN))
