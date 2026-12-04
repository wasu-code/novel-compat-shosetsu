package eu.kanade.tachiyomi.novelextension.all.ireader

import androidx.preference.ListPreference
import androidx.preference.PreferenceScreen
import eu.kanade.tachiyomi.source.CatalogueSource
import eu.kanade.tachiyomi.source.ConfigurableSource
import eu.kanade.tachiyomi.source.NovelSource
import eu.kanade.tachiyomi.source.model.FilterList
import eu.kanade.tachiyomi.source.model.MangasPage
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.source.model.SChapter
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.model.SMangaUpdate
import eu.kanade.tachiyomi.source.online.HttpSource
import ireader.core.source.model.ChapterInfo
import keiyoushi.utils.getPreferences
import ireader.core.source.CatalogSource as IReaderCatalogueSource
import ireader.core.source.HttpSource as IReaderHttpSource

open class CatalogueSourceAdapter(private val ext: IReaderCatalogueSource) :
    CatalogueSource,
    ConfigurableSource,
    NovelSource {
    override val id: Long = ext.id
    override val name: String = ext.name
    override val lang: String = ext.lang
    override val supportsLatest: Boolean = ext.supportsLatest()
    override fun toString(): String = name

    val preferences = getPreferences(id)

    /**
     * Retrieve index of desired listing from shared preferences
     *
     * @param key The listing type to fetch. Can be either:
     * - `PRIMARY` - always available
     * - `SECONDARY` - may not exist
     *
     * @return index of desired listing or `null`
     * @throws IllegalArgumentException if wrong key is provided
     */
    private fun getListingIndex(key: String = "PRIMARY"): Int? {
        val defaultIndex = when (key) {
            "PRIMARY" -> 0
            "SECONDARY" -> 1
            else -> throw IllegalArgumentException("Invalid listing key: $key")
        }

        val desiredListingIndex = preferences
            .getString("LISTING_$key", null)
            ?.toIntOrNull()
            ?: defaultIndex

        return desiredListingIndex.takeIf { it in ext.getListings().indices }
    }

    override suspend fun getPopularManga(page: Int): MangasPage {
        val listingIndex = getListingIndex("PRIMARY") ?: throw UnsupportedOperationException("No primary listing")
        val listing = ext.getListings()[listingIndex]
        return ext.getMangaList(listing, page).toMangasPage()
    }

    override suspend fun getLatestUpdates(page: Int): MangasPage {
        val listingIndex = getListingIndex("SECONDARY") ?: throw UnsupportedOperationException("No secondary listing")
        val listing = ext.getListings()[listingIndex]
        return ext.getMangaList(listing, page).toMangasPage()
    }

    override suspend fun getSearchManga(page: Int, query: String, filters: FilterList): MangasPage {
        val smth = ext.getMangaList(filters.toFilterList(), page)
        return smth.toMangasPage()
    }

    override fun getFilterList(): FilterList = ext.getFilters().toFilterList()

    override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean
    ): SMangaUpdate = SMangaUpdate(
        manga = ext.getMangaDetails(manga.toMangaInfo(), emptyList()).toSManga(),
        chapters = ext.getChapterList(manga.toMangaInfo(), emptyList()).map { it.toSChapter() }.reversed()
    )

    override suspend fun getPageList(chapter: SChapter): List<Page> {
        return listOf(Page(index = 0, url = chapter.url))
    }

    override suspend fun fetchPageText(page: Page): String {
        val chapterInfo = ChapterInfo(key = page.url, name = "")

        val pages = ext.getPageList(chapterInfo, emptyList())
        val chapterContent = pages.map { it.toPage() }.joinToString("") { "<p>" + it.url + "</p>" }

        return chapterContent
    }

    override fun setupPreferenceScreen(screen: PreferenceScreen) {
        val listings = ext.getListings()
        if (listings.size > 1) {
            ListPreference(screen.context).apply {
                key = "LISTING_PRIMARY"
                title = "Primary listing"
                entries = listings.map { it.name }.toTypedArray()
                entryValues = Array(listings.size) { it.toString() }
                setDefaultValue("0")
                summary = """
                Listing to be used when browsing Popular page
                Selected: %s
                """.trimIndent()
            }.also(screen::addPreference)

            ListPreference(screen.context).apply {
                key = "LISTING_SECONDARY"
                title = "Secondary listing"
                entries = listings.map { it.name }.toTypedArray()
                entryValues = Array(listings.size) { it.toString() }
                setDefaultValue("1")
                summary = """
                    Listing to be used when browsing Latest page
                    Selected: %s
                """.trimIndent()
            }.also(screen::addPreference)
        }
    }
}

class HttpSourceAdapter(
    ext: IReaderHttpSource,
) : HttpSource(),
    NovelSource {

    private val c = CatalogueSourceAdapter(ext)

    override val id: Long = c.id
    override val name: String = c.name
    override val lang: String = c.lang
    override val supportsLatest: Boolean = c.supportsLatest

    override val baseUrl: String = ext.baseUrl

    private fun getUrl(url: String): String = if (url.startsWith("http")) {
        url
    } else {
        baseUrl.trimEnd('/') + "/" + url.trimStart('/')
    }

    override fun getMangaUrl(manga: SManga): String = getUrl(manga.url)

    override fun getChapterUrl(chapter: SChapter): String = getUrl(chapter.url)

    override suspend fun getPopularManga(page: Int): MangasPage = c.getPopularManga(page)

    override suspend fun getLatestUpdates(page: Int): MangasPage = c.getLatestUpdates(page)

    override fun getFilterList(): FilterList = c.getFilterList()

    override suspend fun getSearchManga(page: Int, query: String, filters: FilterList): MangasPage = c.getSearchManga(page, query, filters)

    override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean
    ): SMangaUpdate = c.getMangaUpdate(manga, chapters, fetchDetails, fetchChapters)

    override suspend fun getPageList(chapter: SChapter): List<Page> = c.getPageList(chapter)

    override suspend fun fetchPageText(page: Page): String = c.fetchPageText(page)
}
