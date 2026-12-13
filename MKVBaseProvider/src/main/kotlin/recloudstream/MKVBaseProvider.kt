package recloudstream

import com.fasterxml.jackson.annotation.JsonProperty
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.SearchResponseList
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.newMovieLoadResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.newSearchResponseList
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor
import com.lagradost.cloudstream3.utils.AppUtils.tryParseJson
import java.net.URLEncoder

class MKVBaseProvider : MainAPI() {

    data class MKVBaseResult(
        @JsonProperty("id")
        val id: Long = 0,

        @JsonProperty("title")
        val title: String = "",

        @JsonProperty("url")
        val url: String = "",

        @JsonProperty("created_at")
        val createdAt: String = "",

        @JsonProperty("status")
        val status: String = ""
    ) {
        val host: String
            get() = url.substringAfter("://", "")
                .substringBefore("/")
                .lowercase()

        val isActive: Boolean
            get() = status.equals("active", true) || status == "1"
    }

    data class MKVBaseSearchResponse(
        @JsonProperty("results")
        val results: List<MKVBaseResult> = emptyList(),

        @JsonProperty("count")
        val count: Int = 0,

        @JsonProperty("fuzzy")
        val fuzzy: Boolean = false,

        @JsonProperty("challenge")
        val challenge: String? = null,

        @JsonProperty("difficulty")
        val difficulty: Int = 0
    )

    override var mainUrl = "https://mkvbase.site"
    override var name = "MKVBase"
    override var lang = "en"
    override val hasMainPage = false
    override val supportedTypes = setOf(TvType.Others)

    fun parseSearchResponse(json: String): MKVBaseSearchResponse? {
        return tryParseJson<MKVBaseSearchResponse>(json)
    }

    override suspend fun search(
        query: String,
        page: Int
    ): SearchResponseList? {
        if (query.isBlank()) {
            return newSearchResponseList(emptyList(), false)
        }

        if (page > 1) {
            return newSearchResponseList(emptyList(), false)
        }

        return try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val response = app.get(
                "$mainUrl/api/links?q=$encodedQuery"
            ).text

            val parsed = parseSearchResponse(response)
                ?: return null

            val results = parsed.results.mapNotNull { item ->
                if (item.title.isBlank() || item.url.isBlank()) {
                    return@mapNotNull null
                }

                val date = item.createdAt.take(10)
                val status = if (item.isActive) "Active" else "Inactive"

                val cardTitle = buildString {
                    append(item.title)
                    if (item.host.isNotBlank()) append(" • ${item.host}")
                    if (date.isNotBlank()) append(" • $date")
                    append(" • $status")
                }

                newMovieSearchResponse(
                    cardTitle,
                    item.url,
                    TvType.Others,
                    fix = false
                )
            }

            newSearchResponseList(results, false)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun load(url: String): LoadResponse? {
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            return null
        }

        return newMovieLoadResponse(
            name = "MKVBase link",
            url = url,
            type = TvType.Others,
            dataUrl = url
        )
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        return loadExtractor(
            data,
            mainUrl,
            subtitleCallback,
            callback
        )
    }
}
