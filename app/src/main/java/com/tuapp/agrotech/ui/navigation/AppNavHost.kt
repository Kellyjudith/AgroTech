package com.tuapp.agrotech.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.ui.auth.BiometricScreen
import com.tuapp.agrotech.ui.auth.LoginScreen
import com.tuapp.agrotech.ui.auth.OnboardingScreen
import com.tuapp.agrotech.ui.auth.PinScreen
import com.tuapp.agrotech.ui.auth.RecoverScreen
import com.tuapp.agrotech.ui.auth.RegisterScreen
import com.tuapp.agrotech.ui.auth.SplashScreen
import com.tuapp.agrotech.ui.main.MainScaffold

@Composable
fun AppNavHost() {
    val nav = rememberNavController()

    fun goHome() {
        AuthRepository.restoreSession()
        nav.navigate(Routes.HOME) {
            popUpTo(nav.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen {
                nav.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen { nav.navigate(Routes.LOGIN) }
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = {
                    val next = if (AuthRepository.biometricEnabled) Routes.BIOMETRIC else Routes.PIN
                    nav.navigate(next) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onRegister = { nav.navigate(Routes.REGISTER) },
                onRecover = { nav.navigate(Routes.RECOVER) },
                onBiometric = { nav.navigate(Routes.BIOMETRIC) },
                onPin = { nav.navigate(Routes.PIN) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onDone = { nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.RECOVER) {
            RecoverScreen { nav.popBackStack() }
        }
        composable(Routes.BIOMETRIC) {
            BiometricScreen(
                onSuccess = { goHome() },
                onUsePin = {
                    nav.navigate(Routes.PIN) { popUpTo(Routes.BIOMETRIC) { inclusive = true } }
                }
            )
        }
        composable(Routes.PIN) {
            PinScreen { goHome() }
        }
        composable(Routes.HOME) {
            MainScaffold(
                onLogout = {
                    AuthRepository.logout()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}