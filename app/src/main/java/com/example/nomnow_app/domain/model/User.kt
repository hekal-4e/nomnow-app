package com.example.nomnow_app.domain.model

enum class UserRole {
    CUSTOMER,
    RESTAURANT,
    DRIVER
}

data class User(
    val uId: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val role: UserRole = UserRole.CUSTOMER,
    val profileImageUrl: String? = null,
    val savedAddresses: List<Address> = emptyList()
)
