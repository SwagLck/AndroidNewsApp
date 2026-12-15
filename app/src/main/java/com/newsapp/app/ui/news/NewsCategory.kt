package com.newsapp.app.ui.news

enum class NewsCategory(val apiValue: String, val label: String) {
    GENERAL("general", "General"),
    BUSINESS("business", "Business"),
    TECHNOLOGY("technology", "Technology"),
    SPORTS("sports", "Sports"),
    SCIENCE("science", "Science"),
    HEALTH("health", "Health"),
    ENTERTAINMENT("entertainment", "Entertainment"),
}