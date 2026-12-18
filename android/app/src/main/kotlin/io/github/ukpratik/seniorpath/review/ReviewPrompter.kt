package io.github.ukpratik.seniorpath.review

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import io.github.ukpratik.seniorpath.data.SettingsRepository
import kotlinx.coroutines.CancellationException

/**
 * Asks for a rating at the lesson-complete moment, when [ReviewPromptPolicy] allows it. One per process, so
 * "this session" means this run of the app. [request] and [show] are the Play build's in-app review flow and no-ops
 * elsewhere (see `src/play`, `src/release`, `src/debug`). Every failure is silent: the reader never sees an error for this.
 *
 * [onLessonCompleted] takes `inForeground`: the dialog belongs on the lesson the reader just finished, so we ask only
 * while it is on screen, and look again after Play has prepared the dialog (that takes a moment), because by then the
 * reader may have pressed Home or opened a link. Otherwise Google's dialog could pop up over another app or a browser tab.
 */
class ReviewPrompter(
    private val settings: SettingsRepository,
    private val policy: ReviewPromptPolicy = ReviewPromptPolicy(),
    private val enabled: Boolean = STORE_REVIEW_AVAILABLE,
    private val request: suspend (Activity) -> Any = ::requestStoreReview,
    private val show: suspend (Activity, Any) -> Unit = ::showStoreReview,
) {
    @Volatile private var askedThisSession = false

    suspend fun onLessonCompleted(activity: Activity?, lessonsCompleted: Int, inForeground: () -> Boolean = { true }) {
        if (!enabled || activity == null) return
        try {
            // Not on screen (Home pressed, a link or the share sheet open): don't ask, and don't use up an ask.
            if (!inForeground()) return
            val state = settings.reviewState()
            if (!policy.shouldAsk(state, lessonsCompleted, askedThisSession)) return
            askedThisSession = true
            settings.setReviewState(policy.afterAsk(state))
            val ticket = request(activity)
            if (!inForeground()) return
            show(activity, ticket)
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
