package com.newsapp.app.ui.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.newsapp.app.R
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
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val favoriteUrls by viewModel.favoriteUrls.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {

        SearchField(
            query = searchQuery,
            onQueryChange = viewModel::onSearchQueryChange,
            onSearch = viewModel::onSearch,
            onClear = viewModel::onClearSearch
        )

        CategoryRow(
            selected = selectedCategory,
            onSelect = viewModel::onCategorySelected
        )

        Box(modifier = Modifier.weight(1f)) {
            when (val state = uiState) {
                is NewsUiState.Loading -> LoadingView(modifier)
                is NewsUiState.Error -> ErrorView(
                    message = if (state.formatArg != null) {
                        stringResource(state.messageRes, state.formatArg)
                    } else {
                        stringResource(state.messageRes)
                    },
                    onRetry = viewModel::loadNews
                )

                is NewsUiState.Success -> ArticleList(
                    articles = state.articles,
                    favoriteUrls = favoriteUrls,
                    onArticleClick = onArticleClick,
                    onFavoriteClick = viewModel::onFavoriteClick
                )
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    //doesn't hold text, once new text is entered we call onValueChange
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        singleLine = true,
        leadingIcon = {
            Icon(
                painterResource(R.drawable.ic_search),
                contentDescription = stringResource(R.string.clear_search))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(painterResource(R.drawable.ic_close), contentDescription = "Close")
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
                keyboardController?.hide()
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
private fun CategoryRow(
    selected: NewsCategory?,
    onSelect: (NewsCategory) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(NewsCategory.entries) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category.labelRes())) }
            )
        }
    }
}

@Composable
fun ArticleList(
    articles: List<Article>,
    //Set lets us find the url in an instant, List would have to search for it by going through all the elements
    favoriteUrls: Set<String>,
    onArticleClick: (Article) -> Unit,
    onFavoriteClick: (Article) -> Unit,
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
                isFavorite = article.url in favoriteUrls,
                onClick = onArticleClick,
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}