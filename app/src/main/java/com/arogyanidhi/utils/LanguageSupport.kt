package com.arogyanidhi.utils

data class LanguageOption(
    val code: String,
    val displayName: String
)

object LanguageSupport {
    val supportedLanguages = listOf(
        LanguageOption("en-IN", "English"),
        LanguageOption("kn-IN", "Kannada"),
        LanguageOption("hi-IN", "Hindi")
    )
}
