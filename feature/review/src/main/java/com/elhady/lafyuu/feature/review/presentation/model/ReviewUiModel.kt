package com.elhady.lafyuu.feature.review.presentation.model

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.feature.review.domain.model.ProductReview
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

const val MAX_RATING = 5

@Immutable
data class ReviewUiModel(
    val userName: String,
    val avatarUrl: String?,
    val rating: Int,
    val comment: String,
    val date: String
)

fun ProductReview.toUiModel() = ReviewUiModel(
    userName = userName,
    avatarUrl = userPicture,
    rating = rating.coerceIn(0, MAX_RATING),
    comment = comment,
    date = formatReviewDate(createdAt)
)

/**
 * Formats the server timestamp for display. Falls back to the raw text when it cannot be parsed.
 * Assumption: a timestamp without an offset is UTC.
 */
fun formatReviewDate(
    raw: String,
    locale: Locale = Locale.getDefault(),
    zone: ZoneId = ZoneId.systemDefault()
): String {
    val instant = parseInstantOrNull(raw) ?: return raw
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
        .withLocale(locale)
        .withZone(zone)
        .format(instant)
}

private fun parseInstantOrNull(raw: String): Instant? =
    runCatching { OffsetDateTime.parse(raw).toInstant() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(raw).toInstant(ZoneOffset.UTC) }.getOrNull()