package com.arogyanidhi.data.model

data class IncomeOption(
    val label: String,
    val estimatedAmount: Int
)

object IncomeOptions {
    val values = listOf(
        IncomeOption("Below Rs. 1 lakh", 100000),
        IncomeOption("Rs. 1 lakh to Rs. 2.5 lakh", 200000),
        IncomeOption("Rs. 2.5 lakh to Rs. 5 lakh", 400000),
        IncomeOption("Above Rs. 5 lakh", 700000)
    )
}

enum class Occupation(val label: String) {
    FARMER("Farmer"),
    DAILY_WAGE("Daily wage worker"),
    SELF_EMPLOYED("Self-employed"),
    SALARIED("Salaried"),
    HOMEMAKER("Homemaker"),
    OTHER("Other")
}

enum class ResidenceType(val label: String) {
    RURAL("Rural"),
    URBAN("Urban")
}

data class EligibilityAnswers(
    val annualIncome: Int? = null,
    val hasBplCard: Boolean? = null,
    val occupation: Occupation? = null,
    val residenceType: ResidenceType? = null,
    val hasSeniorCitizen: Boolean? = null,
    val hasDisability: Boolean? = null,
    val familyMembers: Int? = null
) {
    fun isComplete(): Boolean {
        return annualIncome != null &&
            hasBplCard != null &&
            occupation != null &&
            residenceType != null &&
            hasSeniorCitizen != null &&
            hasDisability != null &&
            familyMembers != null
    }
}

data class EligibleSchemeResult(
    val scheme: Scheme,
    val reasons: List<String>
)
