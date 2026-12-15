package com.newsapp.app.data

import com.newsapp.app.data.model.Article
import com.newsapp.app.data.remote.NetworkModule
import com.newsapp.app.data.remote.NewsApi
import com.newsapp.app.data.remote.NewsResponseDto
import com.newsapp.app.data.remote.toArticle
import kotlin.coroutines.cancellation.CancellationException

object NewsRepository {
    private val api: NewsApi = NetworkModule.newsApi
    private val articleCache = mutableMapOf<String, Article>()

    suspend fun getTopHeadlines(category: String? = null): Result<List<Article>> =
        fetchArticles { api.getTopHeadlines(category = category) }

    suspend fun searchArticles(query: String): Result<List<Article>> =
        fetchArticles { api.searchEverything(query = query)}

    fun getArticle(url: String): Article? = articleCache[url]

    private suspend fun fetchArticles(
        request: suspend () -> NewsResponseDto
    ): Result<List<Article>> {
        return try {
            val response = request()
            val articles = response.articles.orEmpty()
                .mapNotNull { it.toArticle() }
                .distinctBy { it.url }

            articles.forEach { articleCache[it.url] = it }

            val cachedArticles = articles.mapNotNull { articleCache[it.url] }
            Result.success(cachedArticles)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}