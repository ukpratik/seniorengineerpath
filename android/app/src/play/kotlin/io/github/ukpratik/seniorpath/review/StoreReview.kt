package io.github.ukpratik.seniorpath.review

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManagerFactory
import io.github.ukpratik.seniorpath.R

// Google Play build only. The F-Droid / GitHub build (src/release) and debug (src/debug) have no-ops, so no Google code.

const val STORE_REVIEW_AVAILABLE = true

/**
 * Google's in-app review flow, in two steps so [ReviewPrompter] can check the lesson is still on screen in between.
 * It never tells us whether a dialog showed or the reader rated, and completes the same either way, so there is nothing
 * to report back. Errors are thrown to [ReviewPrompter], which swallows them.
 */
suspend fun requestStoreReview(activity: Activity): Any = ReviewManagerFactory.create(activity).requestReview()

suspend fun showStoreReview(activity: Activity, ticket: Any) {
    ReviewManagerFactory.create(activity).launchReview(activity, ticket as ReviewInfo)
}

/** "Rate on Google Play" in Progress → About: the store page, in the Play Store app if there is one, else the web. */
@Composable
fun RateOnPlayRow(onTapped: () -> Unit) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clickable(role = Role.Button) {
                onTapped()
                if (!openInPlayStore(context)) uri.openUri("https://play.google.com/store/apps/details?id=${context.packageName}")
            }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_star), contentDescription = null, tint = scheme.onSurfaceVariant)
        Text(stringResource(R.string.rate_on_play), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(start = 16.dp))
        Icon(painterResource(R.drawable.ic_ext), contentDescription = null, tint = scheme.onSurfaceVariant)
    }
}

private fun openInPlayStore(context: Context): Boolean = try {
    context.startActivity(
        Intent(Intent.ACTION_VIEW, "market://details?id=${context.packageName}".toUri())
            .setPackage("com.android.vending")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
    true
} catch (_: ActivityNotFoundException) {
    false
}
