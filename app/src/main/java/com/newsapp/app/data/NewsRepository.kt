package com.newsapp.app.data

import com.newsapp.app.data.local.FavoritesRepository
import com.newsapp.app.data.model.Article
import com.newsapp.app.data.remote.NetworkModule
import com.newsapp.app.data.remote.NewsApi
import com.newsapp.app.data.remote.NewsResponseDto
import com.newsapp.app.data.remote.toArticle
import kotlin.coroutines.cancellation.CancellationException

object NewsRepository {
    private const val CACHE_DURATION_MS = 5 * 60 * 1000L // 5 minutes
    private val api: NewsApi = NetworkModule.newsApi
    private val articleCache = mutableMapOf<String, Article>()

    private val listCache = mutableMapOf<String, CachedList>()

    private data class CachedList(
        val urls: List<String>,
        val savedAt: Long
    )

    suspend fun getTopHeadlines(category: String? = null): Result<List<Article>> =
        getArticles(cacheKey = "headlines:${category ?: "general"}") {
            api.getTopHeadlines(category = category)
        }

    suspend fun searchArticles(query: String): Result<List<Article>> =
        getArticles(cacheKey = "search:${query.lowercase()}") {
            api.searchEverything(query = query)
        }

    fun getArticle(url: String): Article? =
        articleCache[url] ?: FavoritesRepository.getFavorite(url)

    private suspend fun getArticles(
        cacheKey: String,
        request: suspend () -> NewsResponseDto
    ): Result<List<Article>> {
        //we check the cache
        val cached = getFromCache(cacheKey)
        if(cached != null) {
            return Result.success(cached)
        }

        //cache empty or already expired, we ask the API
        return try {
            val response = request()
            val articles = response.articles.orEmpty()
                .mapNotNull { it.toArticle() }
                .distinctBy { it.url }


            //save in cache
            articles.forEach { articleCache[it.url] = it }
            if(articles.isNotEmpty()) {
                listCache[cacheKey] = CachedList(
                    urls = articles.map { it.url },
                    savedAt = System.currentTimeMillis()
                )
            }

            Result.success(articles)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    private fun getFromCache(cacheKey: String): List<Article>? {
        val entry = listCache[cacheKey] ?: return null

        val isExpired = System.currentTimeMillis() - entry.savedAt > CACHE_DURATION_MS
        if(isExpired){
            listCache.remove(cacheKey)
            return null
        }

        return entry.urls.mapNotNull { articleCache[it] }
    }
}