package io.github.ukpratik.seniorpath.review

import java.time.Clock
import java.time.LocalDate

/** What this install remembers about rating prompts. Kept in DataStore, so it goes to Android backup. */
data class ReviewState(
    val lastAskEpochDay: Long? = null,
    val askCount: Int = 0,
    val rateTappedManually: Boolean = false,
)

/**
 * When to ask Google Play for the in-app rating dialog (Play build only). Pure: no Android, no Play code.
 *
 * Google never says whether the dialog showed or whether the reader rated, and it applies its own quota per Google
 * account, so this only keeps us polite: from the [MIN_LESSONS]th lesson marked done, at most once a calendar day and
 * once a session, at most [MAX_ASKS] times per install, and never again once the reader has used "Rate on Google Play".
 */
class ReviewPromptPolicy(private val clock: Clock = Clock.systemDefaultZone()) {

    /** Today as a day number in the phone's time zone, which is what "once a calendar day" means to the reader. */
    fun today(): Long = LocalDate.now(clock).toEpochDay()

    fun shouldAsk(state: ReviewState, lessonsCompleted: Int, askedThisSession: Boolean): Boolean = when {
        state.rateTappedManually -> false
        state.askCount >= MAX_ASKS -> false
        lessonsCompleted < MIN_LESSONS -> false
        askedThisSession -> false
        state.lastAskEpochDay == today() -> false
        else -> true
    }

    /** The state to save when we do ask. */
    fun afterAsk(state: ReviewState): ReviewState = state.copy(lastAskEpochDay = today(), askCount = state.askCount + 1)

    companion object {
        const val MIN_LESSONS = 2
        const val MAX_ASKS = 5
    }
}
