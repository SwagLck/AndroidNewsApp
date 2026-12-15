package com.newsapp.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsapp.app.data.NewsRepository
import com.newsapp.app.data.local.FavoritesRepository
import com.newsapp.app.data.model.Article
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ArticleDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val repository = NewsRepository
    private val favoritesRepository = FavoritesRepository

    private val articleUrl: String = savedStateHandle["url"] ?: ""

    val article: Article? = repository.getArticle(articleUrl)

    val isFavorite: StateFlow<Boolean> = favoritesRepository.favorites
        .map { list -> list.any { it.url == articleUrl } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun onFavoriteClick() {
        val current = article ?: return
        viewModelScope.launch{
            favoritesRepository.toggleFavorite(current)
        }
    }
}