package com.newsapp.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.newsapp.app.data.model.Article
import com.newsapp.app.ui.detail.ArticleDetailScreen
import com.newsapp.app.ui.news.NewsScreen
import com.newsapp.app.ui.theme.NewsAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NewsAppTheme {
                NewsAppApp()
            }
        }
    }
}

object Routes {
    const val MAIN = "main"
    const val DETAIL = "detail/{url}"
    fun detail(url: String) = "detail/${Uri.encode(url)}"
}

@Composable
fun NewsAppApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN
    ) {
        composable(Routes.MAIN) {
            MainTabs(
                onArticleClick = { article ->
                    navController.navigate(Routes.detail(article.url))
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("url") { type = NavType.StringType })
        ) {
            ArticleDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun MainTabs(onArticleClick: (Article) -> Unit) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = { Icon(painterResource(it.icon), contentDescription = it.label) },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)

            when (currentDestination) {
                AppDestinations.HOME -> NewsScreen(
                        onArticleClick = onArticleClick,
                        modifier = contentModifier
                        )

                AppDestinations.FAVORITES -> Box(
                    modifier = contentModifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Will bee addedd soon")
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Home", R.drawable.ic_home),
    FAVORITES("Favorites", R.drawable.ic_favorite),
}