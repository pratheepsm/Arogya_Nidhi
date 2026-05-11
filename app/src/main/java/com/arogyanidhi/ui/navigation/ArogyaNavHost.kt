package com.arogyanidhi.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arogyanidhi.ui.components.BottomNavItem
import com.arogyanidhi.ui.screens.AboutScreen
import com.arogyanidhi.ui.screens.DocumentsScreen
import com.arogyanidhi.ui.screens.EligibilityScreen
import com.arogyanidhi.ui.screens.HomeScreen
import com.arogyanidhi.ui.screens.HospitalsScreen
import com.arogyanidhi.ui.screens.LoginScreen
import com.arogyanidhi.ui.screens.OnboardingScreen
import com.arogyanidhi.ui.screens.RegisterScreen
import com.arogyanidhi.ui.screens.ResultScreen
import com.arogyanidhi.ui.screens.SchemesScreen
import com.arogyanidhi.ui.screens.SplashScreen
import com.arogyanidhi.viewmodel.ArogyaViewModelFactory
import com.arogyanidhi.viewmodel.AuthViewModel
import com.arogyanidhi.viewmodel.DocumentsViewModel
import com.arogyanidhi.viewmodel.EligibilityViewModel
import com.arogyanidhi.viewmodel.HospitalsViewModel
import com.arogyanidhi.viewmodel.SchemesViewModel

@Composable
fun ArogyaNavHost(
    viewModelFactory: ArogyaViewModelFactory
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)
    val eligibilityViewModel: EligibilityViewModel = viewModel(factory = viewModelFactory)
    val schemesViewModel: SchemesViewModel = viewModel(factory = viewModelFactory)
    val hospitalsViewModel: HospitalsViewModel = viewModel(factory = viewModelFactory)
    val documentsViewModel: DocumentsViewModel = viewModel(factory = viewModelFactory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    val bottomItems = listOf(
        BottomNavItem(Routes.Home, "Home", Icons.Rounded.Home),
        BottomNavItem(Routes.Schemes, "Schemes", Icons.Rounded.MedicalServices),
        BottomNavItem(Routes.Hospitals, "Hospitals", Icons.Rounded.LocalHospital),
        BottomNavItem(Routes.About, "Profile", Icons.Rounded.AccountCircle)
    )

    fun navigateBottom(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToHomeAndClear() {
        navController.navigate(Routes.Home) {
            popUpTo(Routes.Splash) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateToLoginAndClear() {
        navController.navigate(Routes.Login) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.Splash
    ) {
        composable(Routes.Splash) {
            SplashScreen(
                onFinished = {
                    val nextRoute = if (authState.isLoggedIn) Routes.Home else Routes.Onboarding
                    navController.navigate(nextRoute) {
                        popUpTo(Routes.Splash) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Onboarding) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Routes.Login) {
                        popUpTo(Routes.Onboarding) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Login) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = ::navigateToHomeAndClear,
                onRegisterClick = { navController.navigate(Routes.Register) }
            )
        }
        composable(Routes.Register) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = ::navigateToHomeAndClear,
                onLoginClick = { navController.popBackStack() }
            )
        }
        composable(Routes.Home) {
            HomeScreen(
                bottomItems = bottomItems,
                onBottomNavigate = ::navigateBottom,
                onStartEligibility = { navController.navigate(Routes.Eligibility) },
                onSchemes = { navigateBottom(Routes.Schemes) },
                onDocuments = { navController.navigate(Routes.Documents) },
                onHospitals = { navigateBottom(Routes.Hospitals) },
                onAbout = { navigateBottom(Routes.About) }
            )
        }
        composable(Routes.Eligibility) {
            EligibilityScreen(
                viewModel = eligibilityViewModel,
                onBack = { navController.popBackStack() },
                onResult = { navController.navigate(Routes.Result) }
            )
        }
        composable(Routes.Result) {
            ResultScreen(
                viewModel = eligibilityViewModel,
                onBack = { navController.popBackStack() },
                onDocuments = { navController.navigate(Routes.Documents) },
                onNewCheck = {
                    eligibilityViewModel.restart()
                    navController.navigate(Routes.Eligibility) {
                        popUpTo(Routes.Result) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Schemes) {
            SchemesScreen(
                viewModel = schemesViewModel,
                bottomItems = bottomItems,
                onBottomNavigate = ::navigateBottom
            )
        }
        composable(Routes.Documents) {
            DocumentsScreen(
                viewModel = documentsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Hospitals) {
            HospitalsScreen(
                viewModel = hospitalsViewModel,
                bottomItems = bottomItems,
                onBottomNavigate = ::navigateBottom
            )
        }
        composable(Routes.About) {
            AboutScreen(
                currentUser = authState.currentUser,
                bottomItems = bottomItems,
                onBottomNavigate = ::navigateBottom,
                onLogout = {
                    authViewModel.logout(onFinished = ::navigateToLoginAndClear)
                }
            )
        }
    }
}
