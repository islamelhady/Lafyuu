package com.elhady.lafyuu.feature.orders.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val ORDERS_ROUTE = "orders"
const val ORDER_ID_ARG = "orderId"
const val ORDER_DETAILS_ROUTE_BASE = "order_details"
const val ORDER_DETAILS_ROUTE = "$ORDER_DETAILS_ROUTE_BASE/{$ORDER_ID_ARG}"

fun NavController.navigateToOrders(navOptions: NavOptions? = null) {
    navigate(ORDERS_ROUTE, navOptions)
}

fun NavController.navigateToOrderDetails(orderId: String, navOptions: NavOptions? = null) {
    navigate("$ORDER_DETAILS_ROUTE_BASE/$orderId", navOptions)
}

fun NavGraphBuilder.ordersScreen(
    onNavigateBack: () -> Unit,
    onNavigateToOrderDetails: (String) -> Unit
) {
    composable(route = ORDERS_ROUTE) {
        OrdersRoute(
            onNavigateBack = onNavigateBack,
            onNavigateToOrderDetails = onNavigateToOrderDetails
        )
    }
}

fun NavGraphBuilder.orderDetailsScreen(onNavigateBack: () -> Unit) {
    composable(
        route = ORDER_DETAILS_ROUTE,
        arguments = listOf(navArgument(ORDER_ID_ARG) { type = NavType.StringType })
    ) {
        OrderDetailsRoute(onNavigateBack = onNavigateBack)
    }
}
