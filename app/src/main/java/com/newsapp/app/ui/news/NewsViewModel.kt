package com.newsapp.app.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsapp.app.data.NewsRepository
import com.newsapp.app.data.local.FavoritesRepository
import com.newsapp.app.data.model.Article
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NewsUiState {
    data object Loading : NewsUiState
    data class Success(val articles: List<Article>) : NewsUiState
    data class Error(val message: String) : NewsUiState
}

class NewsViewModel : ViewModel() {

    private val repository = NewsRepository

    //StateFlow - listens to changes in the UI
    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    //listens to changes in the selected category
    private val _selectedCategory = MutableStateFlow<NewsCategory?>(NewsCategory.GENERAL)
    val selectedCategory: StateFlow<NewsCategory?> = _selectedCategory.asStateFlow()

    //listens to text that has been entered in search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var activeQuery = ""

    private var loadJob: Job? = null

    private val favoritesRepository = FavoritesRepository

    val favoriteUrls: StateFlow<Set<String>> = favoritesRepository.favorites
        .map { list -> list.map { it.url }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun onFavoriteClick(article: Article){
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(article)
        }
    }

    init {
        loadNews()
    }

    fun onCategorySelected(category: NewsCategory) {
        _searchQuery.value = ""
        activeQuery = ""
        _selectedCategory.value = category
        loadNews()
    }

    fun onSearchQueryChange(text: String) {
        _searchQuery.value = text
    }

    fun onSearch() {
        val query = _searchQuery.value.trim()
        if(query.isEmpty()) {
            onCategorySelected(NewsCategory.GENERAL)
            return
        }
        activeQuery = query
        _selectedCategory.value = null
        loadNews()
    }

    fun onClearSearch() {
        onCategorySelected(NewsCategory.GENERAL)
    }

    fun loadNews() {
        val query = activeQuery
        val category = _selectedCategory.value

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = NewsUiState.Loading

            val result = if (query.isNotEmpty()) {
                repository.searchArticles(query)
            } else {
                repository.getTopHeadlines(category?.apiValue)
            }

            result
                .onSuccess { articles ->
                    _uiState.value = if (articles.isEmpty()) {
                        val message = if(query.isNotEmpty()) {
                            "No articles found for \"$query\""
                        } else {
                            "No articles in this category right now"
                        }
                        NewsUiState.Error(message)
                    } else {
                        NewsUiState.Success(articles)
                    }
                }
                .onFailure {
                    _uiState.value = NewsUiState.Error(
                        "Couldn't load news. \nPlease check your connection"
                    )
                }
        }
    }
}