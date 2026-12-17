package com.newsapp.app.ui.news

import androidx.annotation.StringRes
import com.newsapp.app.R

@StringRes
fun NewsCategory.labelRes(): Int = when (this) {
    NewsCategory.GENERAL -> R.string.category_general
    NewsCategory.ENTERTAINMENT -> R.string.category_entertainment
    NewsCategory.BUSINESS -> R.string.category_business
    NewsCategory.TECHNOLOGY -> R.string.category_technology
    NewsCategory.HEALTH -> R.string.category_health
    NewsCategory.SCIENCE -> R.string.category_science
    NewsCategory.SPORTS -> R.string.category_sports
}