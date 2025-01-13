package com.elhady.lafyuu.feature.profile.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable

const val ACCOUNT_ROUTE = "account"
const val PROFILE_ROUTE = "profile"
const val CHANGE_PASSWORD_ROUTE = "change_password"

const val PASSWORD_CHANGED_KEY = "password_changed"

fun NavController.navigateToAccount(navOptions: NavOptions? = null) {
    navigate(ACCOUNT_ROUTE, navOptions)
}

fun NavController.navigateToProfile(navOptions: NavOptions? = null) {
    navigate(PROFILE_ROUTE, navOptions)
}

fun NavController.navigateToChangePassword(navOptions: NavOptions? = null) {
    navigate(CHANGE_PASSWORD_ROUTE, navOptions)
}

fun NavController.popBackWithPasswordChanged() {
    previousBackStackEntry?.savedStateHandle?.set(PASSWORD_CHANGED_KEY, true)
    popBackStack()
}

fun NavGraphBuilder.accountScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToAddress: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    cartItemCount: Int,
    selectedTab: String = ACCOUNT_ROUTE
) {
    composable(route = ACCOUNT_ROUTE) {
        AccountRoute(
            onNavigateToProfile = onNavigateToProfile,
            onNavigateToOrders = onNavigateToOrders,
            onNavigateToAddress = onNavigateToAddress,
            onNavigateToTab = onNavigateToTab,
            cartItemCount = cartItemCount,
            selectedTab = selectedTab
        )
    }
}

fun NavGraphBuilder.profileScreen(
    onNavigateToChangePassword: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit
) {
    composable(route = PROFILE_ROUTE) {
        ProfileRoute(
            onNavigateToChangePassword = onNavigateToChangePassword,
            onNavigateToLogin = onNavigateToLogin,
            onNavigateBack = onNavigateBack
        )
    }
}

fun NavGraphBuilder.changePasswordScreen(
    onNavigateBack: () -> Unit,
    onPasswordChanged: () -> Unit
) {
    composable(route = CHANGE_PASSWORD_ROUTE) {
        ChangePasswordRoute(
            onNavigateBack = onNavigateBack,
            onPasswordChanged = onPasswordChanged
        )
    }
}
