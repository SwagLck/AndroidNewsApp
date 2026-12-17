# NewsApp

A simple Android news app that shows live headlines from [NewsAPI](https://newsapi.org/), lets you filter by category or search by keyword, read articles in-app and save favorites.

| News | Article | Favorites |
|:---:|:---:|:---:|
| ![News feed](docs/news.png) | ![Article screen](docs/detail.png) | ![Favorites](docs/favorites.png) |

## Features

- **Headline feed** with title, source, thumbnail, description, published time and favorite button
- **Article screen** with full-width image, author, full description and a link that opens the browser
- **Categories** (General, Business, Tech, Sports, Science, Health, Entertainment) and **keyword search**
- **Favorites** saved on the device and shown on a separate tab
- **Loading and error states** with a Retry button
- **In-memory cache**: lists are reused for 5 minutes to save API requests

## Tech stack

| Purpose | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Networking | Retrofit, OkHttp, Gson |
| Images | Coil 3 |
| Local storage | DataStore |
| Navigation | Navigation Compose |

## Project structure

```
com.newsapp.app
├── data
│   ├── remote        NewsApi, DTOs, NetworkModule
│   ├── local         FavoritesRepository (DataStore)
│   ├── model         Article
│   └── NewsRepository.kt
├── ui
│   ├── news          feed, search, categories
│   ├── detail        article screen
│   ├── favorites     favorites tab
│   └── components    shared composables
└── util              date formatting
```

## Getting started

1. Get a free API key at [newsapi.org](https://newsapi.org/register).
2. Clone the repo and open it in Android Studio.
3. Add your key to `local.properties` in the project root (this file is not committed):
   ```properties
   NEWS_API_KEY=your_api_key_here
   ```
4. Sync Gradle and run the app on an emulator or device.

**Requirements:** Android Studio with Android SDK 37.2 installed, min Android 7.0 (API 24).

## Notes

- The NewsAPI free plan is for development only and is limited to 100 requests per day.
- Top headlines are only available for the US, so all news is in English.