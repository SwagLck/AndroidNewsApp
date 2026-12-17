package com.newsapp.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.newsapp.app.R
import com.newsapp.app.data.model.Article
import com.newsapp.app.ui.components.FavoriteButton
import com.newsapp.app.util.formatPublishedTime
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource

@Composable
fun ArticleDetailScreen(
    onBack: () -> Unit,
    viewModel: ArticleDetailViewModel = viewModel()
) {
    val article = viewModel.article
    val isFavorite by viewModel.isFavorite.collectAsState()

    val title = when {
        article == null -> stringResource(R.string.article_title_fallback)
        article.sourceName.isBlank() -> stringResource(R.string.unknown_source)
        else -> article.sourceName
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (article != null) {
                        FavoriteButton(
                            isFavorite = isFavorite,
                            onClick = viewModel::onFavoriteClick
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (article == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.article_not_found))
            }
        } else {
            ArticleDetailContent(
                article = article,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ArticleDetailContent(
    article: Article,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AsyncImage(
            model = article.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(8.dp))

            val byline = listOfNotNull(
                article.sourceName.ifBlank { stringResource(R.string.unknown_source) },
                article.author?.takeIf { it.isNotBlank() }
            ).joinToString(" - ")

            Text(
                text = formatPublishedTime(article.publishedAt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            if (article.description.isNotBlank()){
               Text(
                   text = article.description,
                   style = MaterialTheme.typography.bodyLarge
               )
               Spacer(Modifier.height(12.dp))
            }

            //This just cleans up the content from NewsAPI, at the very end API response adds [+1234], so we remove it
            val cleanContent = article.content
                .replace(Regex("\\[\\+\\d+ chars]$"), "")
                .trim()

            if (cleanContent.isNotBlank() && cleanContent != article.description) {
                Text(
                    text = cleanContent,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
            } else {
                Text(
                    text = (stringResource(R.string.no_description_available)),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(16.dp))
            }

            Button(
                onClick = {uriHandler.openUri(article.url) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.read_full_article))
            }
        }
    }
}