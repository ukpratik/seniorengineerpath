package io.github.ukpratik.seniorpath.review

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class ReviewPromptPolicyTest {
    private fun clockAt(iso: String, zone: ZoneId = ZoneOffset.UTC) = Clock.fixed(Instant.parse(iso), zone)
    private val policy = ReviewPromptPolicy(clockAt("2026-12-18T10:00:00Z"))
    private val today = LocalDate.of(2026, 12, 18).toEpochDay()

    @Test
    fun `not before the second lesson is done`() {
        assertThat(policy.shouldAsk(ReviewState(), lessonsCompleted = 0, askedThisSession = false)).isFalse()
        assertThat(policy.shouldAsk(ReviewState(), lessonsCompleted = 1, askedThisSession = false)).isFalse()
        assertThat(policy.shouldAsk(ReviewState(), lessonsCompleted = 2, askedThisSession = false)).isTrue()
        assertThat(policy.shouldAsk(ReviewState(), lessonsCompleted = 3, askedThisSession = false)).isTrue()
    }

    @Test
    fun `at most once a session`() {
        assertThat(policy.shouldAsk(ReviewState(), 4, askedThisSession = true)).isFalse()
    }

    @Test
    fun `at most once a calendar day`() {
        assertThat(policy.shouldAsk(ReviewState(lastAskEpochDay = today, askCount = 1), 4, false)).isFalse()
        assertThat(policy.shouldAsk(ReviewState(lastAskEpochDay = today - 1, askCount = 1), 4, false)).isTrue()
    }

    @Test
    fun `the calendar day is the phone's, not UTC`() {
        // 23:30 UTC on the 17th is already the 18th in India.
        val india = ReviewPromptPolicy(clockAt("2026-12-17T23:30:00Z", ZoneId.of("Asia/Kolkata")))
        assertThat(india.today()).isEqualTo(today)
        assertThat(india.shouldAsk(ReviewState(lastAskEpochDay = today, askCount = 1), 4, false)).isFalse()
    }

    @Test
    fun `stops after five asks`() {
        assertThat(policy.shouldAsk(ReviewState(lastAskEpochDay = today - 3, askCount = 4), 9, false)).isTrue()
        assertThat(policy.shouldAsk(ReviewState(lastAskEpochDay = today - 3, askCount = 5), 9, false)).isFalse()
        assertThat(policy.shouldAsk(ReviewState(lastAskEpochDay = today - 30, askCount = 6), 9, false)).isFalse()
    }

    @Test
    fun `never again once the reader tapped Rate on Google Play`() {
        assertThat(policy.shouldAsk(ReviewState(rateTappedManually = true), 9, false)).isFalse()
    }

    @Test
    fun `an ask records today and counts one more`() {
        assertThat(policy.afterAsk(ReviewState(lastAskEpochDay = 3, askCount = 2)))
            .isEqualTo(ReviewState(lastAskEpochDay = today, askCount = 3))
    }
}
