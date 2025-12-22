package com.example.hw_3

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.hw_3.screens.EditProfileScreen
import com.example.hw_3.screens.FavoritesScreen
import com.example.hw_3.screens.FilterScreen
import com.example.hw_3.screens.ProfileScreen
import com.example.hw_3.screens.Screen1
import com.example.hw_3.viewmodel.FavoritesViewModel
import com.example.hw_3.viewmodel.FavoritesViewModelFactory
import com.example.hw_3.viewmodel.QuoteViewModel
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun NavigationGraph(
    navController: NavHostController,
    onBottomBarVisibilityChanged: (Boolean) -> Unit,
    quoteViewModel: QuoteViewModel,
    favoritesViewModel: FavoritesViewModel
) {
    NavHost(navController, startDestination = Routes.Welcome.route) {
        composable(Routes.Welcome.route) {
            onBottomBarVisibilityChanged(false)
            Welcome(navController = navController)
        }
        composable(Routes.Screen1.route) {
            onBottomBarVisibilityChanged(true)
            Screen1(
                navController = navController, 
                viewModel = quoteViewModel,
                favoritesViewModel = favoritesViewModel
            )
        }
        composable(Routes.Screen2.route) {
            onBottomBarVisibilityChanged(true)
            Screen2()
        }
        composable(Routes.FavoritesScreen.route) {
            onBottomBarVisibilityChanged(true)
            FavoritesScreen(
                navController = navController,
                viewModel = favoritesViewModel
            )
        }
        composable(
            route = Routes.QuoteDetail.route,
            arguments = listOf(navArgument("quoteIndex") {
                type = androidx.navigation.NavType.IntType
            })
        ) { backStackEntry ->
            onBottomBarVisibilityChanged(false)
            val quoteIndex = backStackEntry.arguments?.getInt("quoteIndex") ?: 0
            QuoteDetailScreen(
                quoteIndex = quoteIndex,
                navController = navController,
                viewModel = quoteViewModel,
                favoritesViewModel = favoritesViewModel
            )
        }
        composable(Routes.FilterScreen.route) {
            onBottomBarVisibilityChanged(false)
            FilterScreen(
                navController = navController,
                viewModel = quoteViewModel,
                onFiltersApplied = { filters ->
                    quoteViewModel.applyFilters(filters)
                }
            )
        }
        composable(Routes.Profile.route) {
            onBottomBarVisibilityChanged(true)
            ProfileScreen(navController = navController)
        }
        composable(Routes.EditProfile.route) {
            onBottomBarVisibilityChanged(false)
            EditProfileScreen(navController = navController)
        }
    }
}