package eu.kanade.tachiyomi.novelextension.en.tsundoku

import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.source.model.FilterList
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.source.model.SChapter
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.model.UpdateStrategy
import eu.kanade.tachiyomi.util.asJsoup
import keiyoushi.utils.tryParse
import kuchihige.source.NovelHttpSource
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class TsundokuDocs : NovelHttpSource() {
    override val baseUrl: String = "https://tsundoku-otaku.github.io"
    override val lang: String = "en"
    override val supportsLatest: Boolean = false
    override val name: String = "Tsundoku Docs"

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    override suspend fun getPopularNovels(page: Int): NovelsPage {
        val response = client.newCall(GET("$baseUrl/docs/guides/getting-started", headers)).execute()

        val elems = response.asJsoup().select(".VPSidebarItem.is-link .VPLink")
        val novels = elems.map {
            SNovel.create().apply {
                title = it.text()
                setUrlWithoutDomain(it.absUrl("href"))
            }
        }
        return NovelsPage(novels, false)
    }

    override suspend fun getNovelUpdate(
        novel: SNovel,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean
    ): SNovelUpdate {
        var date: String? = null

        val n = if (!fetchDetails) novel else {
            val response = client.newCall(GET("$baseUrl${novel.url}", headers)).execute()

            val doc = response.asJsoup()
            date = doc.selectFirst(".VPLastUpdated time")?.attr("datetime")
            SNovel.create().apply {
                title = doc.selectFirst("meta[property=og:title]")?.attr("content")!!
                thumbnail_url = doc.selectFirst("meta[property=og:image]")?.attr("content")
                description = doc.selectFirst("meta[property=og:description]")?.attr("content")
                update_strategy = UpdateStrategy.ONLY_FETCH_ONCE
                status = SManga.COMPLETED
                initialized = true
            }
        }

        val ch = if (!fetchChapters) chapters else listOf(
            SChapter.create().apply {
                name = novel.title
                url = novel.url
                date?.let {
                    date_upload = dateFormat.tryParse(it)
                }
            },
        )

        return SNovelUpdate(n, ch)
    }

    override suspend fun fetchPageText(page: Page): String {
        val response = client.newCall(GET(baseUrl + page.url, headers)).execute()
        val doc = response.asJsoup()

        val main = doc.selectFirst(".main")!!

        main.prepend(
            """
            <style>
            svg {
                width: 1em;
                height: 1em;
            }
            img.avatar {
                height: 100px;
            }
            </style>
            """.trimIndent(),
        )

        return main.outerHtml()
    }

//  === Unused ================================================================
    override suspend fun getSearchNovels(page: Int, query: String, filters: FilterList): NovelsPage = throw UnsupportedOperationException("Not Used")
}
