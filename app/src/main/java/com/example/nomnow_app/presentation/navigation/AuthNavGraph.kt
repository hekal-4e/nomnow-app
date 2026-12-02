package com.example.nomnow_app.presentation.navigation

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.nomnow_app.core.di.AppContainer
import com.example.nomnow_app.presentation.auth.signin.SignInScreen
import com.example.nomnow_app.presentation.auth.signin.SignInViewModel
import com.example.nomnow_app.presentation.auth.signup.SignUpScreen
import com.example.nomnow_app.presentation.auth.signup.SignUpViewModel

fun NavGraphBuilder.authNavGraph(
    navController: NavController,
    appContainer: AppContainer
) {
    navigation(
        startDestination = Route.SignIn.route,
        route = Route.AuthGraph.route
    ) {
        composable(route = Route.SignIn.route) {
            val viewModel: SignInViewModel = viewModel(
                factory = SignInViewModel.provideFactory(appContainer.signInUseCase)
            )

            SignInScreen(
                viewModel = viewModel,
                onNavigateToHome = {
                    navController.navigate(Route.CustomerHome.route) {
                        popUpTo(Route.AuthGraph.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Route.SignUp.route)
                },
                onNavigateToForgotPassword = {

                }
            )
        }

        composable(route = Route.SignUp.route) {
            val viewModel: SignUpViewModel = viewModel(
                factory = SignUpViewModel.provideFactory(appContainer.signUpUseCase)
            )

            SignUpScreen(
                viewModel = viewModel,
                onNavigateToHome = {
                    navController.navigate(Route.CustomerHome.route) {
                        popUpTo(Route.AuthGraph.route) { inclusive = true }
                    }
                },
                onNavigateToSignIn = {
                    navController.popBackStack()
                }
            )
        }
    }
}