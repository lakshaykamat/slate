package com.example.slate.presentation.notes

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Reusable formatting rules for note summaries in the presentation layer. */
object NoteDisplayFormatting {
    private val whitespace = Regex("\\s+")

    fun preview(body: String): String = body.trim().replace(whitespace, " ")

    fun section(updatedAt: Long, today: LocalDate = LocalDate.now()): String {
        val date = dateOf(updatedAt)
        return when {
            date == today -> "Today"
            date == today.minusDays(1) -> "Yesterday"
            date.isAfter(today) -> "Future dates"
            !date.isBefore(today.minusDays(7)) -> "Previous 7 days"
            else -> "Older"
        }
    }

    fun dateLabel(updatedAt: Long, today: LocalDate = LocalDate.now()): String {
        val date = dateOf(updatedAt)
        return when (date) {
            today -> "today"
            today.minusDays(1) -> "yesterday"
            else -> date.format(
                DateTimeFormatter.ofPattern(if (date.year == today.year) "MMM d" else "MMM d, yyyy")
            )
        }
    }

    private fun dateOf(time: Long): LocalDate =
        Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate()
}
