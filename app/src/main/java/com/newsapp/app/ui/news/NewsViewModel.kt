package com.newsapp.app.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsapp.app.data.NewsRepository
import com.newsapp.app.data.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NewsUiState {
    data object Loading : NewsUiState
    data class Success(val articles: List<Article>) : NewsUiState
    data class Error(val message: String) : NewsUiState
}

class NewsViewModel(
    private val repository: NewsRepository = NewsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    init {
        loadNews()
    }

    fun loadNews() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading

            repository.getTopHeadlines()
                .onSuccess { articles ->
                    _uiState.value = if (articles.isEmpty()) {
                        NewsUiState.Error("No articles found.")
                    } else {
                        NewsUiState.Success(articles)
                    }
                }
                .onFailure {
                    _uiState.value = NewsUiState.Error(
                        "Couldn't load news. \nPlease check you internet connection"
                    )
                }
        }
    }
}