package kuchihige.utils.extensionfactory

import java.util.Locale

/** Parses text as a list of repo URLs separated by new lines. */
fun parseRepos(text: String): Set<String> = text
    .split("\n")
    .map { it.trim().trimEnd('/') }
    .filter { it.isNotEmpty() }
    .toSet()

/** Human-readable name for a repo URL; falls back to the URL itself. */
fun tryParseRepoName(repoUrl: String): String = try {
    val cleaned = repoUrl
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .trim('/')

    val path = cleaned.substringAfter('/', "")
    val parts = path.split("/").filter { it.isNotBlank() }

    when {
        // <domain>/<owner>/<repo> (GitHub, Gitlab)
        setOf(
            "raw.githubusercontent.com",
            "gitlab.com"
        ).any {cleaned.startsWith(it)}
            && parts.size >= 2
        -> "${parts[1].replaceFirstChar { it.uppercase() }} by ${parts[0]}"

        else -> repoUrl
    }
} catch (_: Exception) {
    repoUrl
}

/** (code, display name) pairs: "all" first, then every ISO language sorted by display name. */
fun buildLanguageOptions(): List<Pair<String, String>> =
    listOf("all" to "Multilingual") +
        Locale.getISOLanguages()
            .map { code ->
                val locale = Locale(code)
                code to locale.getDisplayLanguage(locale)
            }
            .sortedBy { it.second.lowercase(Locale.getDefault()) }
