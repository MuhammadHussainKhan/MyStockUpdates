package com.my.stock.updates.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.my.stock.updates.presentation.MainIntent
import com.my.stock.updates.presentation.MainState


sealed class Screen(val route: String) {
    object HomeScreen : Screen("home")
    object DetailScreen : Screen("Detail")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    state: MainState,
    onIntent: (MainIntent) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.HomeScreen.route
    ) {
/*  composable(Screen.HomeScreen.route) {
      HoScreen(
          state = state,
          onIntent = onIntent,
          onNavigateToChat = {
              navController.navigate(Screen.Chat.route)
          }
      )
  }

  composable(Screen.Chat.route) {
      ChatScreen(
          state = state,
          onIntent = onIntent,
          onNavigateBack = {
              navController.popBackStack()
          }
      )
  }*/
}
}