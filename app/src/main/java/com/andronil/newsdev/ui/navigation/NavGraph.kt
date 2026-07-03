package com.andronil.newsdev.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.andronil.newsdev.ui.bookmarks.BookmarksScreen
import com.andronil.newsdev.ui.bookmarks.BookmarksViewModel
import com.andronil.newsdev.ui.detail.ArticleDetailScreen
import com.andronil.newsdev.ui.detail.ArticleDetailViewModel
import com.andronil.newsdev.ui.feed.NewsFeedScreen
import com.andronil.newsdev.ui.feed.NewsFeedViewModel
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Screen(val route: String) {
    object Feed : Screen("feed")
    object Bookmarks : Screen("bookmarks")
    object Detail : Screen("detail/{articleUrl}") {
        fun passArticleUrl(url: String): String {
            return "detail/${URLEncoder.encode(url, StandardCharsets.UTF_8.toString())}"
        }
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Feed.route
    ) {
        composable(Screen.Feed.route) {
            val viewModel: NewsFeedViewModel = hiltViewModel()
            NewsFeedScreen(
                viewModel = viewModel,
                onArticleClick = { article ->
                    navController.navigate(Screen.Detail.passArticleUrl(article.url))
                },
                onBookmarksClick = {
                    navController.navigate(Screen.Bookmarks.route)
                }
            )
        }
        composable(Screen.Bookmarks.route) {
            val viewModel: BookmarksViewModel = hiltViewModel()
            BookmarksScreen(
                viewModel = viewModel,
                onArticleClick = { article ->
                    navController.navigate(Screen.Detail.passArticleUrl(article.url))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("articleUrl") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val viewModel: ArticleDetailViewModel = hiltViewModel()
            val encodedUrl = backStackEntry.arguments?.getString("articleUrl")
            encodedUrl?.let {
                val url = URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
                ArticleDetailScreen(
                    articleUrl = url,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
