package kuchihige.utils.extensionfactory

import android.util.Log
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import kuchihige.utils.launchIO
import kuchihige.utils.runOnMain
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger

class ExtensionListTexts(
    val loading: String = "Loading…",
    val noExtensions: String = "No extensions found",
    val noMatches: String = "No extensions match selected filters",
    val loadFailed: String = "Failed to load",
    val orphanedTitle: String = "Orphaned extensions",
    val orphanedSummary: String = "Enable all repos to determine which are truly obsolete.",
)

/**
 * Renders one category per enabled repo, loading them in parallel.
 * Format-specific behaviour comes entirely from the [adapter].
 *
 * Every [render] call invalidates in-flight requests of previous calls.
 */
class ExtensionListRenderer<T>(
    private val adapter: ExtensionListAdapter<T>,
    private val logTag: String,
    private val texts: ExtensionListTexts = ExtensionListTexts(),
) {
    private val requestGeneration = AtomicInteger(0)

    fun render(screen: PreferenceScreen, filters: ExtensionListFilters) {
        val context = screen.context
        val generation = requestGeneration.incrementAndGet()
        fun isStale() = generation != requestGeneration.get()

        (0 until screen.preferenceCount)
            .mapNotNull { screen.getPreference(it) }
            .filter { it.key?.startsWith(CATEGORY_PREFIX) == true }
            .forEach { screen.removePreference(it) }

        val repos = filters.repos
        val latch = CountDownLatch(repos.size)

        repos.forEachIndexed { index, repoUrl ->
            val category = PreferenceCategory(context).apply {
                key = "$CATEGORY_PREFIX$index"
                title = tryParseRepoName(repoUrl)
                summary = repoUrl
                initialExpandedChildrenCount = 3
            }.also(screen::addPreference)

            category.addPreference(messagePreference(context, texts.loading))

            launchIO {
                try {
                    val loaded = adapter.load(repoUrl)
                    val visible = loaded.items.filter {
                        filters.matches(adapter.nameOf(it), adapter.langOf(it)) &&
                            adapter.accepts(it, filters)
                    }

                    runOnMain {
                        if (isStale()) return@runOnMain

                        category.removeAll()
                        if (visible.isEmpty()) {
                            val message = if (loaded.items.isEmpty()) texts.noExtensions else texts.noMatches
                            category.addPreference(messagePreference(context, message))
                        } else {
                            visible.sortedWith(adapter.sortComparator()).forEach { ext ->
                                category.addPreference(adapter.createPreference(context, ext, repoUrl, filters))
                            }
                        }
                    }

                    loaded.afterRender()
                } catch (e: Exception) {
                    Log.e(logTag, "Failed to load $repoUrl", e)
                    runOnMain {
                        if (isStale()) return@runOnMain

                        category.removeAll()
                        category.addPreference(messagePreference(context, texts.loadFailed, e.message))
                    }
                } finally {
                    latch.countDown()
                }
            }
        }

        launchIO {
            latch.await()

            runOnMain {
                if (isStale()) return@runOnMain

                val orphans = adapter.orphaned()
                if (orphans.isNotEmpty()) {
                    val orphanedCategory = PreferenceCategory(context).apply {
                        key = "${CATEGORY_PREFIX}unknown"
                        title = texts.orphanedTitle
                        summary = texts.orphanedSummary
                        initialExpandedChildrenCount = 3
                    }.also(screen::addPreference)

                    orphans.forEach { ext ->
                        orphanedCategory.addPreference(
                            adapter.createPreference(context, ext, ORPHANED_REPO_URL, filters),
                        )
                    }
                }
            }
        }
    }

    private companion object {
        /** Keys with this prefix are removed on every render. */
        const val CATEGORY_PREFIX = "REPO_"
    }
}
