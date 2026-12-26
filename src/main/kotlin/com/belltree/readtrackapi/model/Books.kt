package com.belltree.readtrackapi.model

import kotlinx.serialization.Serializable

// ReadTrackアプリの BookLists / BookItem と同じ形にしている。
// Google Booksは情報のない項目を省略するため、id 以外は null を許す。

@Serializable
data class BookLists(
    val items: List<BookItem>? = null,
)

@Serializable
data class BookItem(
    val id: String,
    val selfLink: String? = null,
    val volumeInfo: VolumeInfo? = null,
)

@Serializable
data class VolumeInfo(
    val title: String? = null,
    val authors: List<String>? = null,
    val publisher: String? = null,
    val publishedDate: String? = null,
    val description: String? = null,
    val imageLinks: ImageLinks? = null,
    val pageCount: Int? = null,
    val categories: List<String>? = null,
)

@Serializable
data class ImageLinks(
    val smallThumbnail: String? = null,
    val thumbnail: String? = null,
)
