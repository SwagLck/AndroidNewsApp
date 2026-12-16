package com.newsapp.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.newsapp.app.data.model.Article
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.favoritesDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "favorites")

object FavoritesRepository {
    private val FAVORITES_KEY = stringPreferencesKey("favorite_articles")
    private val gson = Gson()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private lateinit var dataStore: DataStore<Preferences>

    //Listens to newly added favorites
    private val _favorites = MutableStateFlow<List<Article>>(emptyList())
    val favorites: StateFlow<List<Article>> = _favorites.asStateFlow()

    fun init(context: Context) {
        dataStore = context.applicationContext.favoritesDataStore

        scope.launch {
            dataStore.data
                .map { prefs -> decode(prefs[FAVORITES_KEY]) }
                .collect { list -> _favorites.value = list}
        }
    }

    suspend fun toggleFavorite(article: Article){
        dataStore.edit { prefs ->
            val current = decode(prefs[FAVORITES_KEY])
            val updated = if (current.any { it.url == article.url }) {
                current.filterNot { it.url == article.url }
            } else {
                listOf(article) + current
            }
            prefs[FAVORITES_KEY] = gson.toJson(updated)
        }
    }

    fun getFavorite(url: String): Article? =
        _favorites.value.find { it.url == url }

    private fun decode(json: String?): List<Article> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<Article>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
}