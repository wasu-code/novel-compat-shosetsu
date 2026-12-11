package kuchihige.extensionfactory

import android.app.AlertDialog
import android.content.Context
import android.util.Log
import android.widget.EditText
import androidx.preference.CheckBoxPreference
import androidx.preference.EditTextPreference
import androidx.preference.MultiSelectListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceScreen
import java.util.Locale

private const val TAG = "FactorySettings"

/**
 * Builds the settings screen and keeps [filters] in sync with the preferences.
 *
 * Every `add...` method creates a preference, attaches it, and (for filters) binds it to a
 * [FilterKey]. Formats pick only the ones they need, in the order they want, and can bind
 * anything custom with [bindFilter]. Nothing is added unless you ask for it.
 *
 * Call [start] last: it reads the initial preference values and triggers the first render.
 */
class FactorySettingsScreen(
    val screen: PreferenceScreen,
    private val onFiltersChanged: (ExtensionListFilters) -> Unit,
) {
    val context: Context get() = screen.context

    var filters = ExtensionListFilters()
        private set

    /** Category created by [addFilterCategory]; filter preferences go into it by default. */
    var filterCategory: PreferenceCategory? = null
        private set

    private var reposField: EditTextPreference? = null
    private var enabledReposPref: MultiSelectListPreference? = null
    private val initializers = mutableListOf<() -> Unit>()

    // ---- generic building blocks -------------------------------------------------------------

    /**
     * Binds [pref] to [key]: [read] gives the stored value on [start], [parse] converts the
     * new value on change. Set [refresh] = false to update the filters without re-rendering.
     * [onChanged] runs after the filters were updated and before the re-render.
     */
    fun <P : Preference, T> bindFilter(
        pref: P,
        key: FilterKey<T>,
        read: (P) -> T,
        parse: (Any?) -> T,
        refresh: Boolean = true,
        onChanged: (T) -> Unit = {},
    ): P {
        initializers.add { filters = filters.with(key, read(pref)) }
        pref.setOnPreferenceChangeListener { _, newValue ->
            val value = parse(newValue)
            filters = filters.with(key, value)
            onChanged(value)
            if (refresh) onFiltersChanged(filters)
            true
        }
        return pref
    }

    fun addCheckBoxFilter(
        key: FilterKey<Boolean>,
        prefKey: String,
        title: String,
        summary: String,
        default: Boolean = false,
        into: PreferenceGroup = filterCategory ?: screen,
    ): CheckBoxPreference {
        val pref = CheckBoxPreference(context).apply {
            this.key = prefKey
            this.title = title
            this.summary = summary
            setDefaultValue(default)
        }.also(into::addPreference)
        return bindFilter(pref, key, read = { it.isChecked }, parse = { it as Boolean })
    }

    fun addMultiSelectFilter(
        key: FilterKey<Set<String>>,
        prefKey: String,
        title: String,
        summary: String,
        options: List<Pair<String, String>>, // value to label
        default: Set<String>,
        into: PreferenceGroup = filterCategory ?: screen,
    ): MultiSelectListPreference {
        val pref = MultiSelectListPreference(context).apply {
            this.key = prefKey
            this.title = title
            this.summary = summary
            entries = options.map { it.second }.toTypedArray()
            entryValues = options.map { it.first }.toTypedArray()
            setDefaultValue(default)
        }.also(into::addPreference)
        return bindFilter(pref, key, read = { it.values }, parse = ::asStringSet)
    }

    /** Static info row, optionally with a dialog shown on click. */
    fun addInfo(
        summary: String,
        iconRes: Int = android.R.drawable.ic_menu_info_details,
        into: PreferenceGroup = screen,
        onClick: ((Context) -> Unit)? = null,
    ): Preference {
        val ctx = context
        return Preference(ctx).apply {
            this.summary = summary
            setIcon(iconRes)
            if (onClick != null) {
                setOnPreferenceClickListener {
                    onClick(ctx)
                    false
                }
            }
        }.also(into::addPreference)
    }

    fun addFilterCategory(summary: String): PreferenceCategory =
        PreferenceCategory(context).apply {
            this.summary = summary
        }.also(screen::addPreference).also { filterCategory = it }

    // ---- standard filters --------------------------------------------------------------------

    /** Multi-line text field with repo URLs. Keeps the "Select repositories" list in sync. */
    fun addReposField(
        summary: String,
        dialogMessage: String,
        prefKey: String = "REPOS",
        title: String = "Repositories",
        dialogTitle: String = "Repositories URLs",
        into: PreferenceGroup = screen,
    ): EditTextPreference {
        val pref = EditTextPreference(context).apply {
            this.key = prefKey
            this.title = title
            this.summary = summary
            this.dialogTitle = dialogTitle
            this.dialogMessage = dialogMessage
        }.also(into::addPreference)
        reposField = pref

        // Changing the list of repos doesn't re-render: the user picks what to show next.
        return bindFilter(
            pref,
            ExtensionFilters.AllRepos,
            read = { parseRepos(it.text ?: "") },
            parse = { parseRepos(it as String) },
            refresh = false,
            onChanged = ::syncEnabledRepos,
        )
    }

    /** "Select repositories". Without it, every repo from the repos field is shown. */
    fun addEnabledRepos(
        summary: String,
        into: PreferenceGroup = filterCategory ?: screen,
    ): MultiSelectListPreference {
        val pref = MultiSelectListPreference(context).apply {
            this.key = "ENABLED_REPOS"
            this.title = "Select repositories"
            this.summary = summary
            val repos = parseRepos(reposField?.text.orEmpty())
            setRepoEntries(repos)
            values = values.intersect(repos)
            setDefaultValue(repos)
        }.also(into::addPreference)
        enabledReposPref = pref
        return bindFilter(pref, ExtensionFilters.Repos, read = { it.values }, parse = ::asStringSet)
    }

    fun addLanguageFilter(
        summary: String = "Initialized with your local language and multilingual extensions",
        into: PreferenceGroup = filterCategory ?: screen,
    ): MultiSelectListPreference = addMultiSelectFilter(
        key = ExtensionFilters.Languages,
        prefKey = "LANG_FILTER",
        title = "Filter by language",
        summary = summary,
        options = buildLanguageOptions(),
        default = setOf("all", Locale.getDefault().language),
        into = into,
    )

    /** Search row with Search / Global search / Clear. */
    fun addSearch(into: PreferenceGroup = screen): Preference =
        Preference(context).apply {
            setIcon(android.R.drawable.ic_menu_search)
            setOnPreferenceClickListener {
                showSearchDialog(this)
                false
            }
        }.also(into::addPreference)

    /** For formats with a fixed set of repos instead of a user-editable field. */
    fun useFixedRepos(repos: Set<String>) {
        initializers.add {
            filters = filters
                .with(ExtensionFilters.AllRepos, repos)
                .with(ExtensionFilters.Repos, repos)
        }
    }

    // ---- lifecycle ---------------------------------------------------------------------------

    /** Reads the initial values from the preferences and renders the list. Call last. */
    fun start() {
        warnAboutBadKeys()
        initializers.forEach { it() }
        if (enabledReposPref == null && reposField != null) {
            filters = filters.with(ExtensionFilters.Repos, filters.allRepos)
        }
        refresh()
    }

    /** Re-renders the current filter snapshot after an external settings change. */
    fun refresh() {
        onFiltersChanged(filters)
    }

    // ---- internals ---------------------------------------------------------------------------

    private fun showSearchDialog(pref: Preference) {
        val currentQuery = filters.query
        val input = EditText(context).apply { setText(currentQuery) }

        AlertDialog.Builder(context)
            .setTitle("Search")
            .setMessage("Use global search to search across all languages and repos")
            .setPositiveButton("Search") { _, _ ->
                val query = input.text.toString()
                filters = filters.with(ExtensionFilters.Query, query)
                onFiltersChanged(filters)
                pref.summary = query
            }
            .setNeutralButton("Global search") { _, _ ->
                val query = input.text.toString()
                filters = filters.with(ExtensionFilters.Query, query)
                // search across all repos and ignore language for this search only
                onFiltersChanged(filters.forGlobalSearch())
                pref.summary = query
            }
            .setNegativeButton("Clear") { _, _ ->
                filters = filters.with(ExtensionFilters.Query, "")
                onFiltersChanged(filters)
                pref.summary = ""
            }
            .setView(input)
            .show()
    }

    /** Refreshes "Select repositories" after the repos field changed and drops stale selections. */
    private fun syncEnabledRepos(repos: Set<String>) {
        enabledReposPref?.apply {
            setRepoEntries(repos)

            val current = values ?: emptySet()
            val valid = current.intersect(repos)
            if (valid != current) {
                values = valid
                filters = filters.with(ExtensionFilters.Repos, valid)
            }
        }
    }

    private fun MultiSelectListPreference.setRepoEntries(repos: Set<String>) {
        entries = repos.map { tryParseRepoName(it) }.toTypedArray()
        entryValues = repos.toTypedArray()
    }

    private fun warnAboutBadKeys() {
        val seen = mutableSetOf<String>()

        fun visit(group: PreferenceGroup) {
            for (i in 0 until group.preferenceCount) {
                val pref = group.getPreference(i)
                pref.key?.let { key ->
                    if (!seen.add(key)) {
                        Log.w(TAG, "Preference key \"$key\" is used more than once; they will share one stored value")
                    }
                    if (key.startsWith(ExtensionListRenderer.CATEGORY_PREFIX)) {
                        Log.w(TAG, "Preference key \"$key\" starts with reserved prefix \"${ExtensionListRenderer.CATEGORY_PREFIX}\"; the list renderer will remove it")
                    }
                }
                if (pref is PreferenceGroup) visit(pref)
            }
        }
        visit(screen)
    }
}

@Suppress("UNCHECKED_CAST")
private fun asStringSet(value: Any?): Set<String> = value as Set<String>
