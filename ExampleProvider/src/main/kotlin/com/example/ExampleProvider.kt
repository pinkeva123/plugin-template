package com.example

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*

class ExampleProvider : MainAPI() {
    override var mainUrl = "https://example.com"
    override var name = "Example Provider"
    override val hasMainPage = true
    override var lang = "id"
    override val supportedTypes = setOf(TvType.Movie)

    // 1. DATA FILM (Pengganti daftarFilm versi Kotlin)
    data class FilmItem(
        val id: String,
        val judul: String,
        val tahun: Int,
        val poster: String,
        val videoUrl: String
    )

    private val daftarFilm = listOf(
        FilmItem(
            id = "1",
            judul = "Big Buck Bunny",
            tahun = 2008,
            poster = "https://wikimedia.org",
            videoUrl = "https://googleapis.com"
        ),
        FilmItem(
            id = "2",
            judul = "Sintel",
            tahun = 2010,
            poster = "https://wikimedia.org",
            videoUrl = "https://googleapis.com"
        ),
        FilmItem(
            id = "3",
            judul = "Tears of Steel",
            tahun = 2012,
            poster = "https://wikimedia.org",
            videoUrl = "https://googleapis.com"
        )
    )
