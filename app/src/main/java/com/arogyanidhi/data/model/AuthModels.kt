package com.arogyanidhi.data.model

data class AuthUser(
    val id: Long,
    val fullName: String,
    val phone: String,
    val email: String,
    val district: String
)

sealed class AuthResult {
    data class Success(val user: AuthUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
