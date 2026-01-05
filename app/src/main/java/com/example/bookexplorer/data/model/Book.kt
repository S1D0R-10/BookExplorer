package com.example.bookexplorer.data.model

import com.google.gson.annotations.SerializedName

data class BooksResponse(
    @SerializedName("works")
    val works: List<BookItem>,
    @SerializedName("name")
    val name: String
)

data class BookItem(
    @SerializedName("key")
    val key: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("authors")
    val authors: List<Author>? = null,
    @SerializedName("cover_id")
    val coverId: Int? = null,
    @SerializedName("first_publish_year")
    val firstPublishYear: Int? = null,
    @SerializedName("edition_count")
    val editionCount: Int? = null
) {
    val workId: String
        get() = key.removePrefix("/works/")

    val authorNames: String
        get() = authors?.joinToString(", ") { it.name } ?: "Unknown Author"

    fun getCoverUrl(size: String = "M"): String? {
        return coverId?.let { "https://covers.openlibrary.org/b/id/$it-$size.jpg" }
    }
}

data class Author(
    @SerializedName("name")
    val name: String,
    @SerializedName("key")
    val key: String? = null
)

data class BookDetail(
    @SerializedName("key")
    val key: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: Any? = null,
    @SerializedName("covers")
    val covers: List<Int>? = null,
    @SerializedName("subjects")
    val subjects: List<String>? = null,
    @SerializedName("first_publish_date")
    val firstPublishDate: String? = null,
    @SerializedName("authors")
    val authors: List<AuthorLink>? = null
) {
    fun getDescriptionText(): String {
        return when (description) {
            is String -> description
            is Map<*, *> -> (description as? Map<String, Any>)?.get("value") as? String ?: "No description available"
            else -> "No description available"
        }
    }
}

data class AuthorLink(
    @SerializedName("author")
    val author: AuthorKey
)

data class AuthorKey(
    @SerializedName("key")
    val key: String
)

