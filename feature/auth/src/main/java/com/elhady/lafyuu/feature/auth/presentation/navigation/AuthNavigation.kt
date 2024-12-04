package com.elhady.lafyuu.feature.auth.presentation.navigation

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.elhady.lafyuu.feature.auth.presentation.email_verification.EmailVerificationScreen
import com.elhady.lafyuu.feature.auth.presentation.forgot_password.ForgotPasswordScreen
import com.elhady.lafyuu.feature.auth.presentation.login.LoginScreen
import com.elhady.lafyuu.feature.auth.presentation.otp.OtpScreen
import com.elhady.lafyuu.feature.auth.presentation.register.RegisterScreen
import com.elhady.lafyuu.feature.auth.presentation.reset_password.ResetPasswordScreen

const val AUTH_GRAPH_ROUTE = "auth_graph"
const val LOGIN_ROUTE = "login"
const val REGISTER_ROUTE = "register"
const val FORGOT_PASSWORD_ROUTE = "forgot_password"

const val EMAIL_ARG = "email"
const val OTP_ARG = "otp"
const val EMAIL_VERIFICATION_ROUTE = "email_verification/{$EMAIL_ARG}"
const val OTP_ROUTE = "otp/{$EMAIL_ARG}"
const val RESET_PASSWORD_ROUTE = "reset_password/{$EMAIL_ARG}/{$OTP_ARG}"

fun NavController.navigateToAuth(navOptions: NavOptions? = null) {
    navigate(AUTH_GRAPH_ROUTE, navOptions)
}

fun NavController.navigateToLogin(navOptions: NavOptions? = null) {
    navigate(LOGIN_ROUTE, navOptions)
}

fun NavController.navigateToRegister(navOptions: NavOptions? = null) {
    navigate(REGISTER_ROUTE, navOptions)
}

fun NavController.navigateToEmailVerification(email: String, navOptions: NavOptions? = null) {
    navigate("email_verification/${Uri.encode(email)}", navOptions)
}

fun NavController.navigateToForgotPassword(navOptions: NavOptions? = null) {
    navigate(FORGOT_PASSWORD_ROUTE, navOptions)
}

fun NavController.navigateToOtp(email: String, navOptions: NavOptions? = null) {
    navigate("otp/${Uri.encode(email)}", navOptions)
}

fun NavController.navigateToResetPassword(email: String, otp: String, navOptions: NavOptions? = null) {
    navigate("reset_password/${Uri.encode(email)}/${Uri.encode(otp)}", navOptions)
}

private fun NavController.backToLogin() {
    navigate(LOGIN_ROUTE) {
        popUpTo(AUTH_GRAPH_ROUTE) { inclusive = false }
    }
}

fun NavGraphBuilder.authGraph(
    onNavigateToHome: () -> Unit,
    navController: NavController
) {
    navigation(route = AUTH_GRAPH_ROUTE, startDestination = LOGIN_ROUTE) {
        composable(LOGIN_ROUTE) {
            LoginScreen(
                onNavigateToHome = onNavigateToHome,
                onNavigateToRegister = { navController.navigateToRegister() },
                onNavigateToForgotPassword = { navController.navigateToForgotPassword() }
            )
        }
        composable(REGISTER_ROUTE) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToEmailVerification = { navController.navigateToEmailVerification(it) }
            )
        }
        composable(EMAIL_VERIFICATION_ROUTE) {
            EmailVerificationScreen(onNavigateToLogin = { navController.backToLogin() })
        }
        composable(FORGOT_PASSWORD_ROUTE) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToOtp = { navController.navigateToOtp(it) }
            )
        }
        composable(OTP_ROUTE) {
            OtpScreen(
                onNavigateToResetPassword = { email, otp -> navController.navigateToResetPassword(email, otp) },
                onNavigateToLogin = { navController.backToLogin() }
            )
        }
        composable(RESET_PASSWORD_ROUTE) {
            ResetPasswordScreen(onNavigateToLogin = { navController.backToLogin() })
        }
    }
}
