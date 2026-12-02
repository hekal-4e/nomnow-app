package com.example.nomnow_app.presentation.navigation

sealed class Route(val route: String) {
    data object Splash : Route("splash")
    data object Onboarding : Route("onboarding")
    data object SignIn : Route("sign_in")
    data object SignUp : Route("sign_up")
    data object AuthGraph : Route("auth_graph")
    data object CustomerHome : Route("customer_home")

    data object Search : Route("search")

    data object RestaurantDetail : Route("restaurant_detail/{restaurantId}") {
        fun createRoute(restaurantId: String) = "restaurant_detail/$restaurantId"
    }

    data object Cart : Route("cart")
    data object Checkout : Route("checkout")

    data object OrderStatus : Route("order_status/{orderId}") {
        fun createRoute(orderId: String) = "order_status/$orderId"
    }

    data object OrderHistory : Route("order_history")
    data object Profile : Route("profile")
    data object AddressPicker : Route("address_picker")
}