package com.example.nutritionlep

import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Routes {
    const val SPLASH   = "splash"
    const val LANGUAGE = "language"
    const val WELCOME  = "welcome"
    const val LOGIN    = "login"
    const val DEMO     = "demo"
    const val REGISTER = "register"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    var language by rememberSaveable { mutableStateOf("English") }

    var loggedInUser by remember { mutableStateOf<User?>(null) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.LANGUAGE) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LANGUAGE) {
            LanguageSelectionScreen(
                onLanguageSelected = { language = it; navController.navigate(Routes.WELCOME) }
            )
        }

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
                onLoginClick = { navController.navigate(Routes.LOGIN) }
            )
        }

        composable(Routes.DEMO) {
            LepDemo(
                initialLanguage = language,
                currentUser = loggedInUser,
                onExit = {
                    loggedInUser = null
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(onLoginClick = { user ->
                loggedInUser = user
                navController.navigate(Routes.DEMO) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }
    }
}