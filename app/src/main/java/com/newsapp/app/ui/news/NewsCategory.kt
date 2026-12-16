package com.newsapp.app.ui.news

import androidx.annotation.StringRes
import com.newsapp.app.R

enum class NewsCategory(val apiValue: String, @StringRes val labelRes: Int) {
    GENERAL("general", R.string.category_general),
    BUSINESS("business", R.string.category_business),
    TECHNOLOGY("technology", R.string.category_technology),
    SPORTS("sports", R.string.category_sports),
    SCIENCE("science", R.string.category_science),
    HEALTH("health", R.string.category_health),
    ENTERTAINMENT("entertainment", R.string.category_entertainment),
}