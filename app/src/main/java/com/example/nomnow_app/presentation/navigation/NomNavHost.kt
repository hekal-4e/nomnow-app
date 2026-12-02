package com.example.nomnow_app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nomnow_app.core.di.AppContainer
import com.example.nomnow_app.presentation.customer.home.HomeScreen
import com.example.nomnow_app.presentation.customer.home.HomeViewModel
import com.example.nomnow_app.presentation.customer.search.SearchScreen
import com.example.nomnow_app.presentation.customer.search.SearchViewModel
import com.example.nomnow_app.presentation.onboarding.OnboardingScreen
import com.example.nomnow_app.presentation.onboarding.OnboardingViewModel
import com.example.nomnow_app.presentation.onboarding.SplashScreen

@Composable
fun NomNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination : String = Route.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Route.Splash.route) {
            SplashScreen(
                appContainer = appContainer,
                onNavigateTo = { targetRoute ->
                    navController.navigate(targetRoute) {
                        popUpTo(Route.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Route.Onboarding.route) {
            val viewModel: OnboardingViewModel = viewModel(
                factory = OnboardingViewModel.factory(appContainer.onboardingPreferences)
            )
            OnboardingScreen(
                viewModel = viewModel,
                onNavigateToAuth = {
                    navController.navigate(Route.AuthGraph.route) {
                        popUpTo(Route.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        authNavGraph(
            navController = navController,
            appContainer = appContainer
        )

        composable(Route.CustomerHome.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(
                    getRestaurantsUseCase = appContainer.getRestaurantsUseCase,
                    getCategoriesUseCase = appContainer.getCategoriesUseCase,
                    getOffersUseCase = appContainer.getOffersUseCase
                )
            )
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToSearch = {
                    navController.navigate(Route.Search.route)
                },
                onNavigateToRestaurant = { restaurantId ->
                    navController.navigate(Route.RestaurantDetail.createRoute(restaurantId))
                }
            )
        }

        composable(Route.Search.route) {
            val searchViewModel: SearchViewModel = viewModel(
                factory = SearchViewModel.factory(appContainer.searchRestaurantsUseCase)
            )
            SearchScreen(
                viewModel = searchViewModel,
                onNavigateToRestaurant = { restaurantId ->
                    navController.navigate(Route.RestaurantDetail.createRoute(restaurantId))
                },
                onNavigateBack = { navController.popBackStack() },
            )
        }

    }

}

@Composable
private fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = name)
    }
}