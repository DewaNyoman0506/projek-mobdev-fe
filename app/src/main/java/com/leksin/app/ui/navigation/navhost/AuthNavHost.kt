package com.leksin.app.ui.navigation.navhost

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.leksin.app.ui.navigation.route.AuthRoutes
import com.leksin.app.ui.screens.auth.ChildOtpScreen
import com.leksin.app.ui.screens.auth.ParentLoginScreen
import com.leksin.app.ui.screens.auth.ParentOtpScreen
import com.leksin.app.ui.screens.auth.ParentRegisterScreen
import com.leksin.app.ui.screens.auth.RoleSelectionScreen
import com.leksin.app.ui.screens.auth.UserRole
import com.leksin.app.ui.screens.child.ChildMainScreen
import com.leksin.app.ui.screens.parent.ParentMainScreen
import com.leksin.app.ui.viewmodel.auth.AuthNavigationEvent
import com.leksin.app.ui.viewmodel.auth.AuthViewModel

@Composable
fun AuthNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val initialDestination = remember(viewModel) {
        when (viewModel.getCurrentRole()) {
            "PARENT" -> AuthRoutes.PARENT_DASHBOARD
            "CHILD" -> AuthRoutes.CHILD_DASHBOARD
            else -> AuthRoutes.ROLE_SELECTION
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val isDashboard = currentRoute == AuthRoutes.PARENT_DASHBOARD ||
            currentRoute == AuthRoutes.CHILD_DASHBOARD

    BackHandler(
        enabled = isDashboard && !uiState.isLoading
    ) {
        viewModel.logout()
    }

    LaunchedEffect(viewModel, navController) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                AuthNavigationEvent.ParentOtp -> {
                    navController.navigate(AuthRoutes.PARENT_OTP)
                }

                AuthNavigationEvent.ParentLogin -> {
                    navController.popBackStack(
                        route = AuthRoutes.PARENT_LOGIN,
                        inclusive = false
                    )
                }

                AuthNavigationEvent.RoleSelection -> {
                    navController.navigate(AuthRoutes.ROLE_SELECTION) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }

                is AuthNavigationEvent.Dashboard -> {
                    val destination = when (event.role.uppercase()) {
                        "PARENT" -> AuthRoutes.PARENT_DASHBOARD
                        "CHILD" -> AuthRoutes.CHILD_DASHBOARD
                        else -> AuthRoutes.ROLE_SELECTION
                    }

                    navController.navigate(destination) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination,
        modifier = modifier
    ) {
        composable(AuthRoutes.ROLE_SELECTION) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    when (role) {
                        UserRole.PARENT -> {
                            viewModel.clearError()
                            navController.navigate(AuthRoutes.PARENT_LOGIN)
                        }

                        UserRole.CHILD -> {
                            viewModel.resetChildOtp()
                            navController.navigate(AuthRoutes.CHILD_OTP)
                        }
                    }
                }
            )
        }

        composable(AuthRoutes.PARENT_LOGIN) {
            ParentLoginScreen(
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onBackClick = {
                    viewModel.clearError()
                    navController.popBackStack()
                },
                onNavigateToRegister = {
                    viewModel.clearError()
                    navController.navigate(AuthRoutes.PARENT_REGISTER)
                },
                onLoginClick = viewModel::loginParent
            )
        }

        composable(AuthRoutes.PARENT_REGISTER) {
            ParentRegisterScreen(
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onBackClick = {
                    viewModel.clearError()
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    viewModel.clearError()
                    navController.popBackStack()
                },
                onRegisterClick = viewModel::registerParent
            )
        }

        composable(AuthRoutes.PARENT_OTP) {
            ParentOtpScreen(
                username = uiState.parentUsername,
                registeredEmail = uiState.parentEmail,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                emailChangeMessage = uiState.emailChangeMessage,
                otpStatus = uiState.otpStatus,
                retryAfterSeconds = uiState.otpRetryAfterSeconds,
                onBackClick = {
                    viewModel.clearError()
                    navController.popBackStack()
                },
                onVerifyClick = viewModel::verifyParentOtp,
                onResendClick = viewModel::resendParentOtp,
                onChangeEmailClick = viewModel::changeRegistrationEmail
            )
        }

        composable(AuthRoutes.CHILD_OTP) {
            ChildOtpScreen(
                isLoading = uiState.isLoading,
                otpSent = uiState.childOtpSent,
                otpStatus = uiState.childOtpStatus,
                retryAfterSeconds = uiState.childOtpRetryAfterSeconds,
                errorMessage = uiState.errorMessage,
                onBackClick = {
                    viewModel.resetChildOtp()
                    navController.popBackStack()
                },
                onRequestOtpClick = viewModel::requestChildOtp,
                onVerifyOtpClick = viewModel::verifyChildOtp,
                onEditIdentityClick = viewModel::resetChildOtp
            )
        }

        composable(AuthRoutes.PARENT_DASHBOARD) {
            ParentMainScreen(
                onLogoutClick = viewModel::logout
            )
        }

        composable(AuthRoutes.CHILD_DASHBOARD) {
            ChildMainScreen(
                onStartGameSession = { _ -> },
                onLogoutClick = viewModel::logout,
            )
        }
    }
}