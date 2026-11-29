package com.tuapp.agrotech.ui.main

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.common.tr
import com.tuapp.agrotech.ui.common.PlaceholderScreen
import com.tuapp.agrotech.ui.stats.StatsScreen

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import com.tuapp.agrotech.ui.theme.AgroBg
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tuapp.agrotech.data.WorkerRepository
import com.tuapp.agrotech.ui.cameras.CameraDetailScreen
import com.tuapp.agrotech.ui.cameras.CamerasScreen
import com.tuapp.agrotech.ui.emergency.AlertsScreen
import com.tuapp.agrotech.ui.emergency.EmergencyActiveScreen
import com.tuapp.agrotech.ui.home.HomeScreen
import com.tuapp.agrotech.ui.map.AddStaffScreen
import com.tuapp.agrotech.ui.map.HistoryScreen
import com.tuapp.agrotech.ui.map.MapFullScreen
import com.tuapp.agrotech.ui.map.MapScreen
import com.tuapp.agrotech.ui.map.StaffDetailScreen
import com.tuapp.agrotech.ui.notifications.NotificationsScreen
import com.tuapp.agrotech.ui.profile.AlertSoundsScreen
import com.tuapp.agrotech.ui.profile.EditProfileScreen
import com.tuapp.agrotech.ui.profile.ProfileScreen
import com.tuapp.agrotech.ui.profile.SecurityScreen
import com.tuapp.agrotech.ui.profile.TermsScreen
import com.tuapp.agrotech.ui.rfid.AnimalAddScreen
import com.tuapp.agrotech.ui.rfid.AnimalDetailScreen
import com.tuapp.agrotech.ui.rfid.RfidScreen
import com.tuapp.agrotech.ui.support.CallScreen
import com.tuapp.agrotech.ui.support.ChatScreen
import com.tuapp.agrotech.ui.support.RateScreen
import com.tuapp.agrotech.ui.support.SupportScreen
import com.tuapp.agrotech.ui.theme.AgroGreen

sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    object Home : BottomTab("tab_home", "Inicio", Icons.Outlined.Home)
    object Cameras : BottomTab("tab_cameras", "Cámaras", Icons.Outlined.CameraAlt)
    object Rfid : BottomTab("tab_rfid", "RFID", Icons.Outlined.LocalOffer)
    object Map : BottomTab("tab_map", "Mapa", Icons.Outlined.LocationOn)
    object Profile : BottomTab("tab_profile", "Perfil", Icons.Outlined.Person)
}

object MainRoutes {
    const val ALERTS = "alerts"
    const val EMERGENCY = "emergency"
    const val EMERGENCY_CALL = "emergency_call"
    const val ANIMAL_ADD = "animal_add"
    const val ANIMAL_DETAIL = "animal/{id}"
    const val ANIMAL_EDIT = "animal_edit/{id}"
    const val NOTIFICATIONS = "notifications"
    const val EDIT_PROFILE = "profile_edit"
    const val SECURITY = "profile_security"
    const val TERMS = "profile_terms"
    const val ALERT_SOUNDS = "profile_sounds"
    const val CAMERA_DETAIL = "camera/{id}"
    const val SUPPORT = "support"
    const val SUPPORT_CALL = "support_call"
    const val SUPPORT_CHAT = "support_chat"
    const val SUPPORT_RATE = "support_rate"
    const val SUPPORT_GUIDES = "support_guides"
    const val STAFF_DETAIL = "staff/{id}"
    const val STAFF_CALL = "staff_call/{id}"
    const val STAFF_CHAT = "staff_chat/{id}"
    const val STAFF_ADD = "staff_add"
    const val STAFF_EDIT = "staff_edit/{id}"
    const val STAFF_HISTORY = "staff_history"
    const val MAP_FULL = "map_full"
    const val STATS = "stats"
}

@Composable
fun MainScaffold(onLogout: () -> Unit) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val tabs = listOf(
        BottomTab.Home, BottomTab.Cameras, BottomTab.Rfid, BottomTab.Map, BottomTab.Profile
    )
    val rfidSubRoutes = setOf(MainRoutes.ANIMAL_ADD, MainRoutes.ANIMAL_DETAIL, MainRoutes.ANIMAL_EDIT)
    val mapSubRoutes = setOf(
        MainRoutes.STAFF_DETAIL, MainRoutes.STAFF_CHAT, MainRoutes.STAFF_ADD, MainRoutes.STAFF_EDIT, MainRoutes.STAFF_HISTORY
    )
    val profileSubRoutes = setOf(
        MainRoutes.EDIT_PROFILE, MainRoutes.SECURITY, MainRoutes.TERMS, MainRoutes.ALERT_SOUNDS,
        MainRoutes.SUPPORT, MainRoutes.SUPPORT_CHAT, MainRoutes.SUPPORT_RATE, MainRoutes.SUPPORT_GUIDES
    )
    val hideBar = setOf(
        MainRoutes.EMERGENCY, MainRoutes.EMERGENCY_CALL, MainRoutes.CAMERA_DETAIL,
        MainRoutes.SUPPORT_CALL, MainRoutes.STAFF_CALL, MainRoutes.MAP_FULL, MainRoutes.STATS
    )
    val idArg = listOf(navArgument("id") { type = NavType.StringType })

    fun goToTab(route: String) {
        nav.navigate(route) {
            popUpTo(BottomTab.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (current !in hideBar) {
                NavigationBar(containerColor = AgroSurface) {
                    tabs.forEach { tab ->
                        val selected = current == tab.route ||
                                (tab.route == BottomTab.Rfid.route && current in rfidSubRoutes) ||
                                (tab.route == BottomTab.Map.route && current in mapSubRoutes) ||
                                (tab.route == BottomTab.Profile.route && current in profileSubRoutes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { goToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tr(tab.label)) },
                            label = { Text(tr(tab.label), fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AgroGreen,
                                selectedTextColor = AgroGreen,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = AgroText,
                                unselectedTextColor = AgroText
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = BottomTab.Home.route,
            modifier = Modifier.padding(padding),
            // Sin animación de desvanecido al cambiar de pestaña o de pantalla
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            // Inicio
            screen(BottomTab.Home.route) {
                HomeScreen(
                    onEmergency = { nav.navigate(MainRoutes.ALERTS) },
                    onNavigate = { route -> goToTab(route) },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onStats = { nav.navigate(MainRoutes.STATS) }
                )
            }
            screen(MainRoutes.STATS) {
                StatsScreen(onBack = { nav.popBackStack() })
            }

            // Mapa y Personal
            screen(BottomTab.Map.route) {
                MapScreen(
                    onBack = { goToTab(BottomTab.Home.route) },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onEmergency = { nav.navigate(MainRoutes.ALERTS) },
                    onWorker = { id -> nav.navigate("staff/$id") },
                    onHistory = { nav.navigate(MainRoutes.STAFF_HISTORY) },
                    onExpand = { nav.navigate(MainRoutes.MAP_FULL) },
                    onAddStaff = { nav.navigate(MainRoutes.STAFF_ADD) }
                )
            }
            screen(MainRoutes.STAFF_HISTORY) {
                HistoryScreen(
                    onBack = { nav.popBackStack() },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onFullMap = { nav.navigate(MainRoutes.MAP_FULL) }
                )
            }
            screen(MainRoutes.MAP_FULL) {
                MapFullScreen(onBack = { nav.popBackStack() })
            }
            screen(MainRoutes.STAFF_ADD) {
                AddStaffScreen(
                    onBack = { nav.popBackStack() },
                    onSaved = { nav.popBackStack() }
                )
            }
            screen(MainRoutes.STAFF_DETAIL, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                StaffDetailScreen(
                    id = id,
                    onBack = { nav.popBackStack() },
                    onCall = { nav.navigate("staff_call/$id") },
                    onChat = { nav.navigate("staff_chat/$id") },
                    onEmergency = { nav.navigate(MainRoutes.ALERTS) },
                    onShowMap = { goToTab(BottomTab.Map.route) },
                    onEdit = { nav.navigate("staff_edit/$id") }
                )
            }
            screen(MainRoutes.STAFF_EDIT, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                AddStaffScreen(
                    workerId = id,
                    onBack = { nav.popBackStack() },
                    onSaved = { nav.popBackStack() }
                )
            }
            screen(MainRoutes.STAFF_CALL, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                CallScreen(
                    onEnd = { nav.popBackStack() },
                    name = WorkerRepository.getById(id)?.name ?: tr("Trabajador")
                )
            }
            screen(MainRoutes.STAFF_CHAT, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                val name = WorkerRepository.getById(id)?.name ?: tr("Trabajador")
                ChatScreen(
                    onBack = { nav.popBackStack() },
                    title = name,
                    subtitle = tr("en línea"),
                    greeting = tr("Hola, ¿en qué te puedo ayudar?"),
                    autoReply = tr("Recibido, enseguida lo reviso (respuesta simulada)."),
                    onCall = { nav.navigate("staff_call/$id") }
                )
            }

            // Cámaras
            screen(BottomTab.Cameras.route) {
                CamerasScreen(
                    onBack = { goToTab(BottomTab.Home.route) },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onExpand = { id -> nav.navigate("camera/$id") },
                    onEmergency = { nav.navigate(MainRoutes.ALERTS) }
                )
            }
            screen(MainRoutes.CAMERA_DETAIL, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                CameraDetailScreen(id = id, onBack = { nav.popBackStack() })
            }

            // Notificaciones
            screen(MainRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    onBack = { nav.popBackStack() },
                    onAction = { route -> goToTab(route) }
                )
            }

            // RFID / Ganado
            screen(BottomTab.Rfid.route) {
                RfidScreen(
                    onBack = { goToTab(BottomTab.Home.route) },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onAdd = { nav.navigate(MainRoutes.ANIMAL_ADD) },
                    onDetail = { id -> nav.navigate("animal/$id") }
                )
            }
            screen(MainRoutes.ANIMAL_ADD) {
                AnimalAddScreen(
                    animalId = null,
                    onBack = { nav.popBackStack() },
                    onSaved = { nav.popBackStack() }
                )
            }
            screen(MainRoutes.ANIMAL_EDIT, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                AnimalAddScreen(
                    animalId = id,
                    onBack = { nav.popBackStack() },
                    onSaved = { nav.popBackStack() }
                )
            }
            screen(MainRoutes.ANIMAL_DETAIL, arguments = idArg) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                AnimalDetailScreen(
                    id = id,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate("animal_edit/$id") },
                    onHome = { goToTab(BottomTab.Home.route) }
                )
            }

            // Perfil
            screen(BottomTab.Profile.route) {
                ProfileScreen(
                    onBack = { goToTab(BottomTab.Home.route) },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onEditProfile = { nav.navigate(MainRoutes.EDIT_PROFILE) },
                    onSounds = { nav.navigate(MainRoutes.ALERT_SOUNDS) },
                    onHelp = { nav.navigate(MainRoutes.SUPPORT) },
                    onRate = { nav.navigate(MainRoutes.SUPPORT_RATE) },
                    onLogout = onLogout
                )
            }
            screen(MainRoutes.EDIT_PROFILE) {
                EditProfileScreen(
                    onBack = { nav.popBackStack() },
                    onSecurity = { nav.navigate(MainRoutes.SECURITY) }
                )
            }
            screen(MainRoutes.SECURITY) { SecurityScreen(onBack = { nav.popBackStack() }) }
            screen(MainRoutes.ALERT_SOUNDS) { AlertSoundsScreen(onBack = { nav.popBackStack() }) }
            screen(MainRoutes.TERMS) { TermsScreen(onBack = { nav.popBackStack() }) }

            // Soporte
            screen(MainRoutes.SUPPORT) {
                SupportScreen(
                    onBack = { nav.popBackStack() },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) },
                    onCall = { nav.navigate(MainRoutes.SUPPORT_CALL) },
                    onChat = { nav.navigate(MainRoutes.SUPPORT_CHAT) },
                    onTerms = { nav.navigate(MainRoutes.TERMS) },
                    onGuides = { nav.navigate(MainRoutes.SUPPORT_GUIDES) }
                )
            }
            screen(MainRoutes.SUPPORT_GUIDES) {
                PlaceholderScreen(
                    title = tr("Guías y manuales"),
                    onBack = { nav.popBackStack() }
                )
            }
            screen(MainRoutes.SUPPORT_CALL) {
                CallScreen(onEnd = { nav.popBackStack() }, name = tr("Soporte Agrotech"))
            }
            screen(MainRoutes.SUPPORT_CHAT) {
                ChatScreen(
                    onBack = { nav.popBackStack() },
                    onCall = { nav.navigate(MainRoutes.SUPPORT_CALL) }
                )
            }
            screen(MainRoutes.SUPPORT_RATE) {
                RateScreen(
                    onBack = { nav.popBackStack() },
                    onBell = { nav.navigate(MainRoutes.NOTIFICATIONS) }
                )
            }

            // Emergencia
            screen(MainRoutes.ALERTS) {
                AlertsScreen(
                    onActivate = {
                        nav.navigate(MainRoutes.EMERGENCY) {
                            popUpTo(MainRoutes.ALERTS) { inclusive = true }
                        }
                    },
                    onBack = { nav.popBackStack() },
                    onCallBase = { nav.navigate(MainRoutes.EMERGENCY_CALL) }
                )
            }
            screen(MainRoutes.EMERGENCY_CALL) {
                CallScreen(
                    onEnd = { nav.popBackStack() },
                    name = tr("Base de Operaciones"),
                    title = tr("Alerta de Emergencia"),
                    usePersonIcon = true
                )
            }
            screen(MainRoutes.EMERGENCY) {
                EmergencyActiveScreen(
                    onStop = { nav.popBackStack(BottomTab.Home.route, inclusive = false) }
                )
            }
        }
    }
}

/**
 * Igual que composable(), pero cada pantalla se dibuja sobre un fondo opaco.
 * Así, al cambiar de pantalla no se alcanza a ver la anterior por debajo.
 */
private fun NavGraphBuilder.screen(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable (NavBackStackEntry) -> Unit
) {
    composable(route, arguments = arguments) { entry ->
        Box(
            Modifier
                .fillMaxSize()
                .background(AgroBg)
        ) {
            content(entry)
        }
    }
}
