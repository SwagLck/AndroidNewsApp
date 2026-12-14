package com.newsapp.app.data.remote

import com.newsapp.app.data.model.Article

data class NewsResponseDto(
    val status : String?,
    val totalResults: Int?,
    val articles: List<ArticleDto>?
)

data class ArticleDto(
    val source: SourceDto?,
    val author: String?,
    val title: String?,
    val description: String?,
    val url: String?,
    val urlToImage: String?,
    val publishedAt: String?,
    val content: String?
)

data class SourceDto(
    val id: String?,
    val name: String?
)

fun ArticleDto.toArticle(): Article? {
    if(title.isNullOrBlank() || url.isNullOrBlank()) return null
    if(title == "[Removed]") return null

    return Article(
        url = url,
        title = title,
        description = description.orEmpty(),
        content = content.orEmpty(),
        author = author,
        sourceName = source?.name ?: "Unknown source",
        imageUrl = urlToImage,
        publishedAt = publishedAt.orEmpty()
    )
}