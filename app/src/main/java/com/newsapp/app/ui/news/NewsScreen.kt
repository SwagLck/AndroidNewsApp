package com.newsapp.app.ui.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.newsapp.app.data.model.Article
import com.newsapp.app.ui.components.ArticleCard
import com.newsapp.app.ui.components.ErrorView
import com.newsapp.app.ui.components.LoadingView

@Composable
fun NewsScreen(
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is NewsUiState.Loading -> LoadingView(modifier)
        is NewsUiState.Error -> ErrorView(
            message = state.message,
            onRetry = viewModel::loadNews,
            modifier = modifier
        )
        is NewsUiState.Success -> ArticleList(
            articles = state.articles,
            onArticleClick = onArticleClick,
            modifier = modifier
        )
    }
}

@Composable
fun ArticleList(
    articles: List<Article>,
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(articles, key = { it.url }) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article )}
            )
        }
    }
}