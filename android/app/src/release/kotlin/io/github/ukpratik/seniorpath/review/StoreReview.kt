package io.github.ukpratik.seniorpath.review

import android.app.Activity
import androidx.compose.runtime.Composable

// No Google code outside the Play build (src/play): no rating prompt and no "Rate on Google Play" row here.

const val STORE_REVIEW_AVAILABLE = false

/** Nothing to prepare outside the Play build. */
@Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
suspend fun requestStoreReview(activity: Activity): Any = Unit

@Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
suspend fun showStoreReview(activity: Activity, ticket: Any) = Unit

@Suppress("UNUSED_PARAMETER")
@Composable
fun RateOnPlayRow(onTapped: () -> Unit) = Unit
