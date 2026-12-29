package com.nguonc

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import com.lagradost.cloudstream3.utils.AppUtils.parseJson
import com.lagradost.cloudstream3.utils.AppUtils.toJson
import java.net.URLEncoder

class NguonCProvider : MainAPI() {
    override var mainUrl = "https://phim.nguonc.com"
    private val apiUrl = "$mainUrl/api"
    override var name = "NguonC"
    override var lang = "vi"
    override val hasMainPage = true
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries, TvType.Anime)

    override val mainPage = mainPageOf(
        "$apiUrl/films/phim-moi-cap-nhat?page=" to "Phim Mới Cập Nhật",
        "$apiUrl/films/danh-sach/phim-le?page=" to "Phim Lẻ",
        "$apiUrl/films/danh-sach/phim-bo?page=" to "Phim Bộ",
        "$apiUrl/films/danh-sach/tv-shows?page=" to "TV Shows",
        "$apiUrl/films/ngon-ngu/vietsub?page=" to "Vietsub",
        "$apiUrl/films/ngon-ngu/thuyet-minh?page=" to "Thuyết Minh",
        "$apiUrl/films/ngon-ngu/long-tieng?page=" to "Lồng Tiếng",
        "$apiUrl/films/the-loai/hanh-dong?page=" to "Hành Động",
        "$apiUrl/films/quoc-gia/viet-nam?page=" to "Phim Việt Nam",
        "$apiUrl/films/nam-phat-hanh/2026?page=" to "Phim 2026"
    )

    private fun FilmSummary.toSearchResponse(): SearchResponse? {
        val title = this.name ?: return null
        val slug = this.slug ?: return null
        val isSeries = this.tmdb?.type == "tv" || (this.totalEpisodes ?: 1) > 1
        val type = if (isSeries) TvType.TvSeries else TvType.Movie

        return newMovieSearchResponse(title, "$apiUrl/film/$slug", type) {
            this.posterUrl = this@toSearchResponse.thumbUrl ?: this@toSearchResponse.posterUrl
            this.quality = getQualityFromString(this@toSearchResponse.quality)
        }
    }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val response = app.get("${request.data}$page", headers = mapOf("Accept" to "application/json"))
            .parsedSafe<FilmListResponse>()

        val items = response?.items?.mapNotNull { it.toSearchResponse() } ?: emptyList()
        val hasNext = (response?.paginate?.currentPage ?: page) < (response?.paginate?.totalPage ?: page)

        return newHomePageResponse(
            list = HomePageList(request.name, items),
            hasNext = hasNext
        )
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val response = app.get(
            "$apiUrl/films/search?keyword=$encoded&page=1",
            headers = mapOf("Accept" to "application/json")
        ).parsedSafe<FilmListResponse>()

        return response?.items?.mapNotNull { it.toSearchResponse() } ?: emptyList()
    }

    override suspend fun load(url: String): LoadResponse? {
        val response = app.get(url, headers = mapOf("Accept" to "application/json"))
            .parsedSafe<FilmDetailResponse>()
        val movie = response?.movie ?: return null

        val title = movie.name ?: return null
        val poster = movie.posterUrl ?: movie.thumbUrl
        val tags = movie.category?.values
            ?.flatMap { it.list.orEmpty() }
            ?.mapNotNull { it.name }
            ?.distinct()
        val year = movie.category?.values
            ?.firstOrNull { it.group?.name?.contains("Năm", ignoreCase = true) == true }
            ?.list?.firstOrNull()?.name?.toIntOrNull()

        val episodeMap = linkedMapOf<String, MutableList<EpisodeLinkPayload>>()
        movie.episodes?.forEach { server ->
            val serverLabel = server.serverName ?: "Default"
            server.items?.forEach { ep ->
                val epKey = ep.name ?: ep.slug ?: "Full"
                val list = episodeMap.getOrPut(epKey) { mutableListOf() }
                list.add(
                    EpisodeLinkPayload(
                        serverName = serverLabel,
                        m3u8 = ep.m3u8,
                        embed = ep.embed
                    )
                )
            }
        }

        val isSeries = movie.tmdb?.type == "tv" || episodeMap.size > 1

        return if (isSeries) {
            val episodes = episodeMap.entries.mapIndexed { index, (epName, links) ->
                newEpisode(links.toJson()) {
                    this.name = "Tập $epName"
                    this.episode = epName.filter { it.isDigit() }.toIntOrNull() ?: (index + 1)
                    this.season = movie.tmdb?.season?.takeIf { it > 0 } ?: 1
                }
            }
            newTvSeriesLoadResponse(title, url, TvType.TvSeries, episodes) {
                this.posterUrl = poster
                this.plot = movie.description
                this.year = year
                this.tags = tags
            }
        } else {
            val movieLinks = episodeMap.values.firstOrNull().orEmpty()
            newMovieLoadResponse(title, url, TvType.Movie, movieLinks.toJson()) {
                this.posterUrl = poster
                this.plot = movie.description
                this.year = year
                this.tags = tags
            }
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val payloads = parseJson<List<EpisodeLinkPayload>>(data)
        var foundAny = false

        payloads.forEach { payload ->
            val m3u8Url = payload.m3u8?.takeIf { it.isNotBlank() }
            if (m3u8Url != null) {
                M3u8Helper.generateM3u8(
                    source = "$name - ${payload.serverName}",
                    streamUrl = m3u8Url,
                    referer = "$mainUrl/"
                ).forEach { link ->
                    callback.invoke(link)
                    foundAny = true
                }
            }

            val embedUrl = payload.embed?.takeIf { it.isNotBlank() }
            if (embedUrl != null) {
                val loaded = loadExtractor(embedUrl, "$mainUrl/", subtitleCallback, callback)
                if (loaded) foundAny = true
            }
        }

        return foundAny
    }
}
