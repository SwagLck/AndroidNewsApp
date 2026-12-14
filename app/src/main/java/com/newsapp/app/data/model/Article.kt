package com.newsapp.app.data.model

data class Article (
    val url: String,
    val title: String,
    val description: String,
    val content: String,
    val author: String?,
    val sourceName: String,
    val imageUrl: String?,
    val publishedAt: String
)