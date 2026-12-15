package com.newsapp.app.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsapp.app.data.local.FavoritesRepository
import com.newsapp.app.data.model.Article
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {
    private val favoritesRepository = FavoritesRepository

    val favorites: StateFlow<List<Article>> = favoritesRepository.favorites

    fun onFavoriteClick(article: Article) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(article)
        }
    }
}