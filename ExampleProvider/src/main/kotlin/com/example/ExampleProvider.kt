package com.example

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*

class ExampleProvider : MainAPI() {
    override var mainUrl = "https://example.com"
    override var name = "Example Provider"
    override val hasMainPage = true
    override var lang = "id"
    override val supportedTypes = setOf(TvType.Movie, TvType.Live)

    data class FilmItem(
        val id: String,
        val judul: String,
        val tahun: Int,
        val poster: String,
        val videoUrl: String
    )

    private val daftarFilm = listOf(
        FilmItem("1", "Big Buck Bunny", 2008, "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Big_buck_bunny_poster_big.jpg/800px-Big_buck_bunny_poster_big.jpg", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
        FilmItem("2", "Sintel", 2010, "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Sintel_poster.jpg/800px-Sintel_poster.jpg", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"),
        FilmItem("3", "Tears of Steel", 2012, "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6e/Tears_of_Steel_poster.jpg/800px-Tears_of_Steel_poster.jpg", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4")
    )

    private suspend fun daftarLive(): List<SearchResponse> {
        val teks = app.get("https://www.free-codecs.com/tv/sports.m3u").text
        val hasil = mutableListOf<SearchResponse>()
        var nama = ""
        for (baris in teks.lines()) {
            val b = baris.trim()
            if (b.startsWith("#EXTINF")) {
                nama = b.substringAfterLast(",").trim()
            } else if (b.startsWith("http") && nama.isNotEmpty()) {
                hasil.add(newMovieSearchResponse(nama, "live|$nama|$b", TvType.Live))
                nama = ""
            }
        }
        return hasil.take(100)
    }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val film = daftarFilm.map {
            newMovieSearchResponse(it.judul, "film|${it.id}", TvType.Movie) {
                posterUrl = it.poster
                year = it.tahun
            }
        }
        return newHomePageResponse(
            listOf(
                HomePageList("Film Contoh", film),
                HomePageList("Live Sports", daftarLive())
            )
        )
    }

    override suspend fun search(query: String): List<SearchResponse> {
        return daftarFilm.filter { it.judul.contains(query, true) }.map {
            newMovieSearchResponse(it.judul, "film|${it.id}", TvType.Movie) {
                posterUrl = it.poster
                year = it.tahun
            }
        }
    }

    override suspend fun load(url: String): LoadResponse {
        if (url.startsWith("live|")) {
            val bagian = url.split("|", limit = 3)
            return newMovieLoadResponse(bagian[1], url, TvType.Live, url) {
                plot = "Live streaming"
            }
        }
        val film = daftarFilm.first { it.id == url.removePrefix("film|") }
        return newMovieLoadResponse(film.judul, url, TvType.Movie, url) {
            posterUrl = film.poster
            year = film.tahun
            plot = "Film contoh"
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val link = if (data.startsWith("live|")) {
            data.split("|", limit = 3)[2]
        } else {
            daftarFilm.first { it.id == data.removePrefix("film|") }.videoUrl
        }
        callback(
            ExtractorLink(
                source = name,
                name = name,
                url = link,
                referer = "",
                quality = Qualities.Unknown.value,
                type = if (link.contains(".m3u8")) ExtractorLinkType.M3U8 else ExtractorLinkType.VIDEO
            )
        )
        return true
    }
}
