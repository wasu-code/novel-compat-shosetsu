package org.example.extension.all.testfactory

import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.model.FilterList
import eu.kanade.tachiyomi.source.model.MangasPage
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.source.model.SChapter
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.model.SMangaUpdate

/** Dummy source to ship overriding functions with [UnsupportedOperationException] for every test */
abstract class Dummy : Source {
    override val name: String = this::class.simpleName ?: "DummyName"
    override fun toString(): String = name // necessary when extending Source directly
    override val supportsLatest: Boolean = false

    override suspend fun getPopularManga(page: Int): MangasPage = throw UnsupportedOperationException()
    override suspend fun getLatestUpdates(page: Int): MangasPage = throw UnsupportedOperationException()
    override suspend fun getSearchManga(
        page: Int,
        query: String,
        filters: FilterList,
    ): MangasPage = throw UnsupportedOperationException()
    override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean,
    ): SMangaUpdate = throw UnsupportedOperationException()
    override suspend fun getPageList(chapter: SChapter): List<Page> = throw UnsupportedOperationException()
}
