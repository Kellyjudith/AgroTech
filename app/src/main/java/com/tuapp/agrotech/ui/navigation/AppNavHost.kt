package com.tuapp.agrotech.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.data.AppPrefs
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
                // Sesión guardada: se pide huella o PIN si están activados; si no, entra directo
                val next = when {
                    AuthRepository.hasSession && AuthRepository.biometricEnabled -> Routes.BIOMETRIC
                    AuthRepository.hasSession && AuthRepository.pin != null -> Routes.PIN
                    AuthRepository.hasSession -> Routes.HOME
                    AppPrefs.getBoolean("onboarding_done") -> Routes.LOGIN
                    else -> Routes.ONBOARDING
                }
                if (next == Routes.HOME) {
                    goHome()
                } else {
                    nav.navigate(next) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            }
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen {
                // El onboarding solo se muestra la primera vez
                AppPrefs.putBoolean("onboarding_done", true)
                nav.navigate(Routes.LOGIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            }
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { goHome() },
                onRegister = { nav.navigate(Routes.REGISTER) },
                onRecover = { nav.navigate(Routes.RECOVER) },
                onBiometric = { nav.navigate(Routes.BIOMETRIC) },
                onPin = { nav.navigate(Routes.PIN) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onDone = { goHome() },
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
                    // Sin PIN configurado se regresa al login con contraseña
                    val next = if (AuthRepository.pin != null) Routes.PIN else Routes.LOGIN
                    nav.navigate(next) { popUpTo(Routes.BIOMETRIC) { inclusive = true } }
                }
            )
        }
        composable(Routes.PIN) {
            PinScreen(
                onUnlocked = { goHome() },
                onUsePassword = {
                    nav.navigate(Routes.LOGIN) { popUpTo(Routes.PIN) { inclusive = true } }
                }
            )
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