package com.capstone.kabarkini.core.utils

import android.text.format.DateUtils
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {
    private val detailFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

    private fun toEpochMillis(isoDate: String): Long? =
        runCatching { OffsetDateTime.parse(isoDate).toInstant().toEpochMilli() }.getOrNull()

    fun toRelative(isoDate: String): String {
        val millis = toEpochMillis(isoDate) ?: return ""
        return DateUtils.getRelativeTimeSpanString(
            millis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        )?.toString().orEmpty()
    }

    fun toFullDate(isoDate: String): String = runCatching {
        OffsetDateTime.parse(isoDate)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(detailFormatter)
    }.getOrDefault("")
}
