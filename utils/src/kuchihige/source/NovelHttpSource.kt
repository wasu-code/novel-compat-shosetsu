package kuchihige.source

import eu.kanade.tachiyomi.source.NovelSource
import eu.kanade.tachiyomi.source.model.FilterList
import eu.kanade.tachiyomi.source.model.MangasPage
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.source.model.SChapter
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.model.SMangaUpdate
import eu.kanade.tachiyomi.source.online.HttpSource

abstract class NovelHttpSource :
    HttpSource(),
    NovelSource {
    typealias NovelsPage = MangasPage
    typealias SNovel = SManga

    class SNovelUpdate(
        val novel: SNovel,
        val chapters: List<SChapter>
    ) {
        fun toSMangaUpdate() = SMangaUpdate(
            manga = novel,
            chapters = chapters
        )
    }

    abstract override suspend fun fetchPageText(page: Page): String

    open fun getNovelUrl(novel: SNovel): String = super.getMangaUrl(novel)

    final override fun getMangaUrl(manga: SManga): String = getNovelUrl(manga)

    protected abstract suspend fun getNovelUpdate(
        novel: SNovel,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean
    ): SNovelUpdate

    final override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean
    ): SMangaUpdate = getNovelUpdate(manga, chapters, fetchDetails, fetchChapters).toSMangaUpdate()

    abstract suspend fun getPopularNovels(page: Int): NovelsPage

    final override suspend fun getPopularManga(page: Int): MangasPage = getPopularNovels(page)

    abstract suspend fun getSearchNovels(page: Int, query: String, filters: FilterList): NovelsPage

    final override suspend fun getSearchManga(page: Int, query: String, filters: FilterList): MangasPage = getSearchNovels(page, query, filters)
}
