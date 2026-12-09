package kuchihige.utils.extensionfactory

import android.content.Context
import androidx.preference.Preference

/** Repo URL passed to [ExtensionListAdapter.createPreference] for orphaned extensions. */
const val ORPHANED_REPO_URL = ""

/**
 * Result of loading one repo.
 *
 * @param afterRender work to do once the list has been shown (e.g. downloading libraries), so
 * slow follow-up work never delays the UI. Failures here are reported like load failures.
 */
class LoadedRepo<T>(
    val items: List<T>,
    val afterRender: suspend () -> Unit = {},
)

/**
 * Everything the shared list renderer needs to know about one extension format.
 * Implement this for a new format; only [load], [nameOf], [langOf] and [createPreference] are required.
 */
interface ExtensionListAdapter<T> {
    /** Fetches a repo. May block or suspend; called off the main thread. */
    suspend fun load(repoUrl: String): LoadedRepo<T>

    fun nameOf(ext: T): String
    fun langOf(ext: T): String

    /** Builds the row for [ext]. [repoUrl] is [ORPHANED_REPO_URL] for orphaned extensions. */
    fun createPreference(
        context: Context,
        ext: T,
        repoUrl: String,
        filters: ExtensionListFilters,
    ): Preference

    // ---- optional hooks ----------------------------------------------------------------------

    fun hasUpdate(ext: T): Boolean = false
    fun isInstalled(ext: T): Boolean = false

    /** Format-specific filters on top of query/language (e.g. "hide NSFW"). */
    fun accepts(ext: T, filters: ExtensionListFilters): Boolean = true

    /** Updates first, then installed, then alphabetical. Override for a different order. */
    fun sortComparator(): Comparator<T> =
        compareByDescending<T> { hasUpdate(it) }
            .thenByDescending { isInstalled(it) }
            .thenBy { nameOf(it) }

    /** Installed extensions that no enabled repo knows about. Rendered in their own category. */
    fun orphaned(): List<T> = emptyList()
}
