package com.arogyanidhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arogyanidhi.data.model.EligibilityAnswers
import com.arogyanidhi.data.model.EligibleSchemeResult
import com.arogyanidhi.data.model.Occupation
import com.arogyanidhi.data.model.ResidenceType
import com.arogyanidhi.data.repository.ArogyaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EligibilityUiState(
    val currentStep: Int = 0,
    val answers: EligibilityAnswers = EligibilityAnswers(),
    val results: List<EligibleSchemeResult> = emptyList(),
    val isLoading: Boolean = false,
    val snackbarMessage: String? = null
) {
    val progress: Float
        get() = (currentStep + 1) / 7f
}

class EligibilityViewModel(
    private val repository: ArogyaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EligibilityUiState())
    val uiState: StateFlow<EligibilityUiState> = _uiState.asStateFlow()

    fun setAnnualIncome(value: Int) = updateAnswers { it.copy(annualIncome = value) }

    fun setBplCard(value: Boolean) = updateAnswers { it.copy(hasBplCard = value) }

    fun setOccupation(value: Occupation) = updateAnswers { it.copy(occupation = value) }

    fun setResidence(value: ResidenceType) = updateAnswers { it.copy(residenceType = value) }

    fun setSeniorCitizen(value: Boolean) = updateAnswers { it.copy(hasSeniorCitizen = value) }

    fun setDisability(value: Boolean) = updateAnswers { it.copy(hasDisability = value) }

    fun setFamilyMembers(value: Int) {
        updateAnswers { it.copy(familyMembers = value.coerceIn(1, 12)) }
    }

    fun nextStep() {
        if (!isCurrentStepValid()) {
            showMessage("Please answer this question to continue.")
            return
        }
        _uiState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(6)) }
    }

    fun previousStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    }

    fun submit(onFinished: () -> Unit) {
        val answers = _uiState.value.answers
        if (!answers.isComplete()) {
            showMessage("Please complete all answers before checking eligibility.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val results = repository.evaluateAndSave(answers)
            _uiState.update {
                it.copy(
                    results = results,
                    isLoading = false,
                    snackbarMessage = "Eligibility check completed."
                )
            }
            onFinished()
        }
    }

    fun restart() {
        _uiState.value = EligibilityUiState()
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun updateAnswers(block: (EligibilityAnswers) -> EligibilityAnswers) {
        _uiState.update { it.copy(answers = block(it.answers)) }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    private fun isCurrentStepValid(): Boolean {
        val answers = _uiState.value.answers
        return when (_uiState.value.currentStep) {
            0 -> answers.annualIncome != null
            1 -> answers.hasBplCard != null
            2 -> answers.occupation != null
            3 -> answers.residenceType != null
            4 -> answers.hasSeniorCitizen != null
            5 -> answers.hasDisability != null
            6 -> answers.familyMembers != null
            else -> false
        }
    }
}
