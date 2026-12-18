package io.github.ukpratik.seniorpath

import android.content.Context
import io.github.ukpratik.seniorpath.content.ContentRepository
import io.github.ukpratik.seniorpath.data.ProgressRepository
import io.github.ukpratik.seniorpath.feature.diagram.DiagramRenderer
import io.github.ukpratik.seniorpath.data.SettingsRepository
import io.github.ukpratik.seniorpath.review.ReviewPrompter

/** Manual wiring (architecture.md §4): the app is small enough not to need a DI framework. */
class AppContainer(context: Context) {
    private val assets = context.applicationContext.assets

    /** The bundled export (`assets/content/`, from `npm run export:app`). */
    val content = ContentRepository({ path -> assets.open("content/$path").bufferedReader().use { it.readText() } })

    val settings = SettingsRepository(context.applicationContext)

    val progress = ProgressRepository(context.applicationContext)

    /** The Google Play rating prompt after a lesson is done (a no-op outside the Play build). One per process = session. */
    val review = ReviewPrompter(settings)

    /** Draws diagram steps. First use reads `diagram-style.json`, so touch it off the main thread. */
    val diagrams by lazy { DiagramRenderer(context.applicationContext, content.diagramStyle) }
}
