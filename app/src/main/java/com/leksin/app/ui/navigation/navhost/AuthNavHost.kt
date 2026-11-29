package com.leksin.app.ui.navigation.navhost

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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

    LaunchedEffect(viewModel) {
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
                    }
                }

                is AuthNavigationEvent.Dashboard -> {
                    val destination = if (
                        event.role.equals("CHILD", ignoreCase = true)
                    ) {
                        AuthRoutes.CHILD_DASHBOARD
                    } else {
                        AuthRoutes.PARENT_DASHBOARD
                    }

                    navController.navigate(destination) {
                        popUpTo(AuthRoutes.ROLE_SELECTION) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AuthRoutes.ROLE_SELECTION,
        modifier = modifier
    ) {
        composable(AuthRoutes.ROLE_SELECTION) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    when (role) {
                        UserRole.PARENT -> {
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
                    navController.popBackStack()
                },
                onNavigateToLogin = {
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
                onBackClick = {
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
                errorMessage = uiState.errorMessage,
                onBackClick = {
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
                onStartGameSession = { stage ->
                    // Integrasikan dengan GameViewModel.
                },
                onLogoutClick = viewModel::logout
            )
        }
    }
}