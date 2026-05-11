package com.arogyanidhi.utils

import com.arogyanidhi.data.model.EligibilityAnswers
import com.arogyanidhi.data.model.EligibleSchemeResult
import com.arogyanidhi.data.model.Occupation
import com.arogyanidhi.data.model.ResidenceType
import com.arogyanidhi.data.model.Scheme

object EligibilityEngine {
    fun evaluate(
        answers: EligibilityAnswers,
        schemes: List<Scheme>
    ): List<EligibleSchemeResult> {
        val results = mutableListOf<EligibleSchemeResult>()
        val schemeById = schemes.associateBy { it.id }
        val income = answers.annualIncome ?: Int.MAX_VALUE
        val hasBplCard = answers.hasBplCard == true

        if (income < 250000 && hasBplCard) {
            schemeById["pmjay"]?.let {
                results += EligibleSchemeResult(
                    scheme = it,
                    reasons = listOf(
                        "Your family income is below Rs. 2.5 lakh.",
                        "A BPL card is available for the household."
                    )
                )
            }
        }

        if (income <= 500000 || hasBplCard || answers.residenceType == ResidenceType.RURAL) {
            schemeById["arogya-karnataka"]?.let {
                results += EligibleSchemeResult(
                    scheme = it,
                    reasons = listOf(
                        "The app is focused on Karnataka families.",
                        "Your income, BPL status, or rural residence may qualify you for state support."
                    )
                )
            }
        }

        if (answers.occupation == Occupation.FARMER) {
            schemeById["yeshasvini"]?.let {
                results += EligibleSchemeResult(
                    scheme = it,
                    reasons = listOf(
                        "A farmer is part of the family.",
                        "The scheme is designed for cooperative and farming households."
                    )
                )
            }
        }

        if (answers.hasSeniorCitizen == true) {
            schemeById["senior-citizen"]?.let {
                results += EligibleSchemeResult(
                    scheme = it,
                    reasons = listOf(
                        "Your family has a senior citizen.",
                        "Age-linked healthcare support may be available."
                    )
                )
            }
        }

        if (answers.hasDisability == true) {
            schemeById["disability-assistance"]?.let {
                results += EligibleSchemeResult(
                    scheme = it,
                    reasons = listOf(
                        "A disability status was selected.",
                        "Medical and assistive support can be requested with the right certificate."
                    )
                )
            }
        }

        return results.distinctBy { it.scheme.id }
    }
}
