package com.newsapp.app

import android.app.Application
import com.newsapp.app.data.local.FavoritesRepository

class NewsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FavoritesRepository.init(this)
    }
}