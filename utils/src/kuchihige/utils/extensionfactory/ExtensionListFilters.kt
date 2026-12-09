package kuchihige.utils.extensionfactory

/**
 * Identity-based key for one filter value.
 *
 * Declare keys as constants wherever they make sense (shared ones below, format-specific ones in
 * the format's own class). Two keys are never equal unless they are the same instance, so there
 * is no risk of string-name collisions between formats.
 */
class FilterKey<T>(val default: T)

/** Filters every format has. Formats add their own keys next to these. */
object ExtensionFilters {
    val AllRepos = FilterKey<Set<String>>(emptySet())
    val Repos = FilterKey<Set<String>>(emptySet())
    val Query = FilterKey("")
    val Languages = FilterKey<Set<String>>(emptySet())
}

/**
 * Immutable, typed bag of filter values.
 *
 * Because it is immutable, the renderer can safely keep a snapshot for the duration of a request,
 * and "temporary" filters (e.g. global search) are just another instance.
 */
class ExtensionListFilters private constructor(
    private val values: Map<FilterKey<*>, Any?>,
) {
    constructor() : this(emptyMap())

    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(key: FilterKey<T>): T =
        if (values.containsKey(key)) values[key] as T else key.default

    fun <T> with(key: FilterKey<T>, value: T): ExtensionListFilters =
        ExtensionListFilters(values + (key to value))

    // Convenience accessors for the shared filters
    val allRepos: Set<String> get() = this[ExtensionFilters.AllRepos]
    val repos: Set<String> get() = this[ExtensionFilters.Repos]
    val query: String get() = this[ExtensionFilters.Query]
    val languages: Set<String> get() = this[ExtensionFilters.Languages]

    /** Shared name + language predicate. Format-specific filters go in [ExtensionListAdapter.accepts]. */
    fun matches(name: String, lang: String): Boolean =
        (query.isBlank() || name.contains(query, ignoreCase = true)) &&
            (languages.isEmpty() || lang in languages)

    /** Same filters, but searching every repo and ignoring language. Used for "Global search". */
    fun forGlobalSearch(): ExtensionListFilters =
        with(ExtensionFilters.Repos, allRepos).with(ExtensionFilters.Languages, emptySet())
}
