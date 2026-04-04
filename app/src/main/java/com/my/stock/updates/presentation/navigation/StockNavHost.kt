package com.my.stock.updates.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.my.stock.updates.presentation.screens.detail.DetailScreen
import com.my.stock.updates.presentation.screens.detail.DetailViewModel
import com.my.stock.updates.presentation.screens.feed.FeedIntent
import com.my.stock.updates.presentation.screens.feed.FeedScreen
import com.my.stock.updates.presentation.screens.feed.FeedState
import com.my.stock.updates.presentation.screens.feed.FeedViewModel


sealed class Screen(val route: String) {
    object Feed : Screen("feed")
    object Detail : Screen("detail/{symbol}") {
        fun createRoute(symbol: String) = "detail/$symbol"
    }
}

@Composable
fun StockNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Feed.route,
        modifier = modifier
    ) {
        composable(Screen.Feed.route) {
            val viewModel: FeedViewModel = hiltViewModel()
            val feedState by viewModel.state.collectAsStateWithLifecycle()

            FeedScreen(
                state = feedState,
                effect = viewModel.effect,
                onIntent = { intent ->
                    when (intent) {
                        is FeedIntent.SelectStock ->
                            navController.navigate(Screen.Detail.createRoute(intent.symbol))
                        else -> {
                            viewModel.onIntent(intent)
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("symbol") { type = NavType.StringType }
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "stocks://symbol/{symbol}" }
            )
        ) {
           val viewModel: DetailViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            DetailScreen(
                onNavigateBack = { navController.popBackStack() },
                state = state
            )
        }
    }
}