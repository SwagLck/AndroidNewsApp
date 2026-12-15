package com.newsapp.app.data

import com.newsapp.app.data.model.Article
import com.newsapp.app.data.remote.NetworkModule
import com.newsapp.app.data.remote.NewsApi
import com.newsapp.app.data.remote.toArticle
import kotlin.coroutines.cancellation.CancellationException

object NewsRepository {
    private val api: NewsApi = NetworkModule.newsApi

    private val articleCache = mutableMapOf<String, Article>()

    suspend fun getTopHeadlines(
        category: String? = null,
        query: String? = null
    ): Result<List<Article>> {
        return try {
            val response = api.getTopHeadlines(category = category, query = query)
            val articles = response.articles.orEmpty()
                .mapNotNull { it.toArticle() }
                .distinctBy { it.url }

            articles.forEach { articleCache[it.url] = it }

            Result.success(articles)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    fun getArticle(url: String): Article? = articleCache[url]
}