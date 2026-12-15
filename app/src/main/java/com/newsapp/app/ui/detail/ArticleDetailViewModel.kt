package com.newsapp.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.newsapp.app.data.NewsRepository
import com.newsapp.app.data.model.Article

class ArticleDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val repository = NewsRepository

    private val articleUrl: String = savedStateHandle["url"] ?: ""

    val article: Article? = repository.getArticle(articleUrl)
}