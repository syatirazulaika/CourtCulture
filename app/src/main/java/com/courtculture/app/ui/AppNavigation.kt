package com.courtculture.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.courtculture.app.ui.screen.*
import com.courtculture.app.viewmodel.*

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail"
    const val BOOKING = "booking/{startTime}/{endTime}"
    const val BOOKING_SUCCESS = "booking_success"
    const val HISTORY = "history"
    const val PROFILE = "profile"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val venueViewModel: VenueViewModel = viewModel()
    val bookingViewModel: BookingViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()

    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    val bottomNavItems = listOf(
        Triple(Routes.HOME, "Home", Icons.Default.Home),
        Triple(Routes.HISTORY, "Riwayat", Icons.Default.DateRange),
        Triple(Routes.PROFILE, "Profil", Icons.Default.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Routes.HOME, Routes.HISTORY, Routes.PROFILE
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    bottomNavItems.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF1B5E20),
                                selectedTextColor = Color(0xFF1B5E20),
                                indicatorColor = Color(0xFFE8F5E9)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    isLoggedIn = isLoggedIn,
                    onNavigateToHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    venueViewModel = venueViewModel,
                    onVenueClick = { venue ->
                        venueViewModel.selectVenue(venue)
                        navController.navigate(Routes.DETAIL)
                    }
                )
            }

            composable(Routes.DETAIL) {
                DetailVenueScreen(
                    venueViewModel = venueViewModel,
                    onBack = { navController.popBackStack() },
                    onBooking = { startTime, endTime ->
                        navController.navigate("booking/$startTime/$endTime")
                    }
                )
            }

            composable("booking/{startTime}/{endTime}") { backStackEntry ->
                val startTime = backStackEntry.arguments?.getString("startTime") ?: ""
                val endTime = backStackEntry.arguments?.getString("endTime") ?: ""
                BookingScreen(
                    venueViewModel = venueViewModel,
                    bookingViewModel = bookingViewModel,
                    startTime = startTime,
                    endTime = endTime,
                    onBack = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(Routes.BOOKING_SUCCESS) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }

            composable(Routes.BOOKING_SUCCESS) {
                BookingSuccessScreen(
                    onNavigateToHistory = {
                        navController.navigate(Routes.HISTORY) {
                            popUpTo(Routes.HOME)
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HISTORY) {
                HistoryScreen(bookingViewModel = bookingViewModel)
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    profileViewModel = profileViewModel,
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}