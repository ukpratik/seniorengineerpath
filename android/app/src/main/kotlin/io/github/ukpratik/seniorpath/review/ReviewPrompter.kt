package io.github.ukpratik.seniorpath.review

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import io.github.ukpratik.seniorpath.data.SettingsRepository
import kotlinx.coroutines.CancellationException

/**
 * Asks for a rating at the lesson-complete moment, when [ReviewPromptPolicy] allows it. One per process, so
 * "this session" means this run of the app. [launch] is the Play build's in-app review flow and a no-op elsewhere
 * (see `src/play`, `src/release`, `src/debug`). Every failure is silent: the reader never sees an error for this.
 */
class ReviewPrompter(
    private val settings: SettingsRepository,
    private val policy: ReviewPromptPolicy = ReviewPromptPolicy(),
    private val enabled: Boolean = STORE_REVIEW_AVAILABLE,
    private val launch: suspend (Activity) -> Unit = ::launchStoreReview,
) {
    @Volatile private var askedThisSession = false

    suspend fun onLessonCompleted(activity: Activity?, lessonsCompleted: Int) {
        if (!enabled || activity == null) return
        try {
            val state = settings.reviewState()
            if (!policy.shouldAsk(state, lessonsCompleted, askedThisSession)) return
            askedThisSession = true
            settings.setReviewState(policy.afterAsk(state))
            launch(activity)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Silent on failure (no Play Store, no quota, broken storage): the reader is mid-learning, not mid-error.
        }
    }

    /** The reader used "Rate on Google Play" themselves: never ask again. */
    suspend fun onRateTapped() {
        runCatching { settings.setReviewState(settings.reviewState().copy(rateTappedManually = true)) }
    }
}

/** The Activity behind a Compose [Context], which is often a wrapper. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
