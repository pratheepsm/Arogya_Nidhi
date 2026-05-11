package com.arogyanidhi.utils

import java.security.MessageDigest

object PasswordHasher {
    fun hash(rawPassword: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(rawPassword.toByteArray())
            .joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}
