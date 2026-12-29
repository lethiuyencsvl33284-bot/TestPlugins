package com.nguonc

import com.fasterxml.jackson.annotation.JsonProperty

data class FilmListResponse(
    @JsonProperty("status") val status: String? = null,
    @JsonProperty("paginate") val paginate: Paginate? = null,
    @JsonProperty("items") val items: List<FilmSummary>? = emptyList()
)

data class Paginate(
    @JsonProperty("current_page") val currentPage: Int? = 1,
    @JsonProperty("total_page") val totalPage: Int? = 1,
    @JsonProperty("total_items") val totalItems: Int? = 0,
    @JsonProperty("items_per_page") val itemsPerPage: Int? = 10
)

data class FilmSummary(
    @JsonProperty("name") val name: String? = null,
    @JsonProperty("slug") val slug: String? = null,
    @JsonProperty("original_name") val originalName: String? = null,
    @JsonProperty("thumb_url") val thumbUrl: String? = null,
    @JsonProperty("poster_url") val posterUrl: String? = null,
    @JsonProperty("total_episodes") val totalEpisodes: Int? = null,
    @JsonProperty("current_episode") val currentEpisode: String? = null,
    @JsonProperty("quality") val quality: String? = null,
    @JsonProperty("language") val language: String? = null,
    @JsonProperty("tmdb") val tmdb: TmdbInfo? = null,
    @JsonProperty("imdb") val imdb: ImdbInfo? = null
)

data class FilmDetailResponse(
    @JsonProperty("status") val status: String? = null,
    @JsonProperty("movie") val movie: FilmDetail? = null
)

data class FilmDetail(
    @JsonProperty("id") val id: String? = null,
    @JsonProperty("name") val name: String? = null,
    @JsonProperty("slug") val slug: String? = null,
    @JsonProperty("original_name") val originalName: String? = null,
    @JsonProperty("thumb_url") val thumbUrl: String? = null,
    @JsonProperty("poster_url") val posterUrl: String? = null,
    @JsonProperty("description") val description: String? = null,
    @JsonProperty("total_episodes") val totalEpisodes: Int? = null,
    @JsonProperty("current_episode") val currentEpisode: String? = null,
    @JsonProperty("quality") val quality: String? = null,
    @JsonProperty("language") val language: String? = null,
    @JsonProperty("director") val director: String? = null,
    @JsonProperty("casts") val casts: String? = null,
    @JsonProperty("category") val category: Map<String, CategoryGroup>? = null,
    @JsonProperty("episodes") val episodes: List<EpisodeServer>? = emptyList(),
    @JsonProperty("tmdb") val tmdb: TmdbInfo? = null,
    @JsonProperty("imdb") val imdb: ImdbInfo? = null
)

data class CategoryGroup(
    @JsonProperty("group") val group: GroupMeta? = null,
    @JsonProperty("list") val list: List<CategoryItem>? = emptyList()
)

data class GroupMeta(
    @JsonProperty("id") val id: String? = null,
    @JsonProperty("name") val name: String? = null
)

data class CategoryItem(
    @JsonProperty("id") val id: String? = null,
    @JsonProperty("name") val name: String? = null
)

data class EpisodeServer(
    @JsonProperty("server_name") val serverName: String? = null,
    @JsonProperty("items") val items: List<EpisodeItem>? = emptyList()
)

data class EpisodeItem(
    @JsonProperty("name") val name: String? = null,
    @JsonProperty("slug") val slug: String? = null,
    @JsonProperty("embed") val embed: String? = null,
    @JsonProperty("m3u8") val m3u8: String? = null
)

data class TmdbInfo(
    @JsonProperty("id") val id: Int? = null,
    @JsonProperty("type") val type: String? = null,
    @JsonProperty("season") val season: Int? = null,
    @JsonProperty("url") val url: String? = null
)

data class ImdbInfo(
    @JsonProperty("id") val id: String? = null,
    @JsonProperty("url") val url: String? = null
)

data class EpisodeLinkPayload(
    val serverName: String,
    val m3u8: String? = null,
    val embed: String? = null
)
