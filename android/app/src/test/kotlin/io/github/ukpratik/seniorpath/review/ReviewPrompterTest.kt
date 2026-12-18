package io.github.ukpratik.seniorpath.review

import android.app.Activity
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import io.github.ukpratik.seniorpath.SeniorPathApp
import io.github.ukpratik.seniorpath.data.SettingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

/** The prompter with a fake launcher: what it stores, when it launches, and that failures stay silent. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReviewPrompterTest {
    private val settings = SettingsRepository(ApplicationProvider.getApplicationContext<SeniorPathApp>())
    private val activity: Activity = Robolectric.buildActivity(Activity::class.java).get()
    private var now = Instant.parse("2026-12-18T10:00:00Z")
    private val policy get() = ReviewPromptPolicy(Clock.fixed(now, ZoneOffset.UTC))
    private var launches = 0

    private fun prompter(fail: Boolean = false) = ReviewPrompter(settings, policy, enabled = true) {
        launches++
        if (fail) error("Play Store missing")
    }

    @Before
    fun clean() = runBlocking { settings.setReviewState(ReviewState()) }

    @Test
    fun `asks once a session, from the second lesson, and stores the ask`() = runBlocking {
        val p = prompter()
        p.onLessonCompleted(activity, 1)
        assertThat(launches).isEqualTo(0)
        p.onLessonCompleted(activity, 2)
        p.onLessonCompleted(activity, 3)
        assertThat(launches).isEqualTo(1)
        assertThat(settings.reviewState().askCount).isEqualTo(1)
        assertThat(settings.reviewState().lastAskEpochDay).isEqualTo(policy.today())
    }

    @Test
    fun `a new session the same day does not ask, the next day does`() = runBlocking {
        prompter().onLessonCompleted(activity, 2)
        prompter().onLessonCompleted(activity, 3)
        assertThat(launches).isEqualTo(1)
        now = now.plusSeconds(86_400)
        prompter().onLessonCompleted(activity, 4)
        assertThat(launches).isEqualTo(2)
    }

    @Test
    fun `failures are silent`() = runBlocking {
        prompter(fail = true).onLessonCompleted(activity, 2)
        assertThat(launches).isEqualTo(1)
    }

    @Test
    fun `tapping Rate on Google Play stops the prompts`() = runBlocking {
        val p = prompter()
        p.onRateTapped()
        p.onLessonCompleted(activity, 5)
        assertThat(launches).isEqualTo(0)
        assertThat(settings.reviewState().rateTappedManually).isTrue()
    }

    @Test
    fun `does nothing outside the Play build`() = runBlocking {
        ReviewPrompter(settings, policy, enabled = false) { launches++ }.onLessonCompleted(activity, 5)
        assertThat(launches).isEqualTo(0)
        assertThat(STORE_REVIEW_AVAILABLE).isFalse() // unit tests run on debug, which has the no-op
    }
}
