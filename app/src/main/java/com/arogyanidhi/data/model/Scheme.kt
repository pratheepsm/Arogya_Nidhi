package com.arogyanidhi.data.model

data class Scheme(
    val id: String,
    val name: String,
    val shortName: String,
    val description: String,
    val eligibility: String,
    val benefits: List<String>,
    val coverageAmount: String,
    val applyInstructions: List<String>,
    val documents: List<String>,
    val helpline: String,
    val accentColorHex: String
)
