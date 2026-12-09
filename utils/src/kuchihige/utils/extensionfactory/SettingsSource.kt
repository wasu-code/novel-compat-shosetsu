package kuchihige.utils.extensionfactory

import eu.kanade.tachiyomi.source.ConfigurableSource
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.model.FilterList
import eu.kanade.tachiyomi.source.model.MangasPage
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.source.model.SChapter
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.model.SMangaUpdate

/**
 * A source that only exists to host a settings screen. Subclasses provide [id], [name]
 * (prefix it with `!` to pin it to the top of the list) and [setupPreferenceScreen].
 */
abstract class SettingsSource :
    Source,
    ConfigurableSource {
    val lang: String = "all"
    override val supportsLatest: Boolean = false

    // display name
    override fun toString(): String = "Settings"

    private val info = "To use this extension open its settings"

    override suspend fun getPopularManga(page: Int): MangasPage = throw UnsupportedOperationException(info)
    override suspend fun getLatestUpdates(page: Int): MangasPage = throw UnsupportedOperationException("Not used")
    override suspend fun getSearchManga(page: Int, query: String, filters: FilterList): MangasPage = throw UnsupportedOperationException(info)
    override suspend fun getMangaUpdate(manga: SManga, chapters: List<SChapter>, fetchDetails: Boolean, fetchChapters: Boolean): SMangaUpdate = throw UnsupportedOperationException("Not used")
    override suspend fun getPageList(chapter: SChapter): List<Page> = throw UnsupportedOperationException("Not used")
}
