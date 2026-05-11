package com.arogyanidhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arogyanidhi.data.model.Hospital
import com.arogyanidhi.data.model.Scheme
import com.arogyanidhi.data.repository.ArogyaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HospitalsUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val selectedSchemeId: String = "all",
    val schemes: List<Scheme> = emptyList(),
    val hospitals: List<Hospital> = emptyList(),
    val filteredHospitals: List<Hospital> = emptyList()
)

class HospitalsViewModel(
    private val repository: ArogyaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HospitalsUiState())
    val uiState: StateFlow<HospitalsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val schemes = repository.getSchemes()
            val hospitals = repository.getHospitals()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    schemes = schemes,
                    hospitals = hospitals,
                    filteredHospitals = hospitals
                )
            }
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.update { applyFilters(it.copy(query = query)) }
    }

    fun onSchemeSelected(schemeId: String) {
        _uiState.update { applyFilters(it.copy(selectedSchemeId = schemeId)) }
    }

    private fun applyFilters(state: HospitalsUiState): HospitalsUiState {
        val normalizedQuery = state.query.trim().lowercase()
        val filtered = state.hospitals.filter { hospital ->
            val matchesQuery = normalizedQuery.isBlank() ||
                hospital.district.lowercase().contains(normalizedQuery) ||
                hospital.name.lowercase().contains(normalizedQuery) ||
                hospital.address.lowercase().contains(normalizedQuery)
            val matchesScheme = state.selectedSchemeId == "all" ||
                hospital.schemes.contains(state.selectedSchemeId)
            matchesQuery && matchesScheme
        }
        return state.copy(filteredHospitals = filtered)
    }
}
