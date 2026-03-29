package com.example.fatecride_apk.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fatecride_apk.ui.screens.HomeScreen
import com.example.fatecride_apk.ui.screens.SplashScreen
import com.example.fatecride_apk.ui.screens.auth.LoginScreen
import com.example.fatecride_apk.ui.screens.auth.RegisterScreen
import com.example.fatecride_apk.ui.screens.profile.ProfileScreen
import com.example.fatecride_apk.ui.screens.rides.*
import com.example.fatecride_apk.ui.screens.vehicles.VehiclesScreen
import com.example.fatecride_apk.viewmodel.AuthViewModel
import com.example.fatecride_apk.viewmodel.RideViewModel
import com.example.fatecride_apk.viewmodel.VehicleViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CREATE_RIDE = "create_ride"
    const val MY_RIDES = "my_rides"
    const val RIDE_REQUESTS = "ride_requests"
    const val SEARCH_RIDES = "search_rides"
    const val PASSENGER_REQUESTS = "passenger_requests"
    const val VEHICLES = "vehicles"
    const val PROFILE = "profile"
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    navController: NavHostController = rememberNavController()
) {
    val rideViewModel: RideViewModel = viewModel()
    val vehicleViewModel: VehicleViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                authViewModel = authViewModel,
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
                viewModel = authViewModel,
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Routes.REGISTER)
                },
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBack = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                onRegistered = {
                    authViewModel.clearMessages()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val authState by authViewModel.uiState.collectAsState()
            val isDriver = authState.userTipo == 1
            HomeScreen(
                authViewModel = authViewModel,
                rideViewModel = rideViewModel,
                onNavigateToCreateRide = { navController.navigate(Routes.CREATE_RIDE) },
                onNavigateToSearchRides = { navController.navigate(Routes.SEARCH_RIDES) },
                onNavigateToMyRides = { navController.navigate(Routes.MY_RIDES) },
                onNavigateToRequests = {
                    if (isDriver) navController.navigate(Routes.RIDE_REQUESTS)
                    else navController.navigate(Routes.PASSENGER_REQUESTS)
                },
                onNavigateToVehicles = { navController.navigate(Routes.VEHICLES) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.CREATE_RIDE) {
            CreateRideScreen(
                authViewModel = authViewModel,
                rideViewModel = rideViewModel,
                vehicleViewModel = vehicleViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MY_RIDES) {
            MyRidesScreen(
                authViewModel = authViewModel,
                rideViewModel = rideViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RIDE_REQUESTS) {
            RideRequestsScreen(
                authViewModel = authViewModel,
                rideViewModel = rideViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SEARCH_RIDES) {
            SearchRidesScreen(
                authViewModel = authViewModel,
                rideViewModel = rideViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PASSENGER_REQUESTS) {
            PassengerRequestsScreen(
                authViewModel = authViewModel,
                rideViewModel = rideViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.VEHICLES) {
            VehiclesScreen(
                authViewModel = authViewModel,
                vehicleViewModel = vehicleViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}