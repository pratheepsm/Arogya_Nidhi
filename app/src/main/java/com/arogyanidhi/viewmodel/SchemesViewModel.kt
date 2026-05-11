package com.arogyanidhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arogyanidhi.data.model.Scheme
import com.arogyanidhi.data.repository.ArogyaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SchemesUiState(
    val isLoading: Boolean = true,
    val schemes: List<Scheme> = emptyList(),
    val expandedSchemeId: String? = null
)

class SchemesViewModel(
    private val repository: ArogyaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SchemesUiState())
    val uiState: StateFlow<SchemesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val schemes = repository.getSchemes()
            _uiState.update { it.copy(isLoading = false, schemes = schemes) }
        }
    }

    fun toggleScheme(schemeId: String) {
        _uiState.update {
            it.copy(expandedSchemeId = if (it.expandedSchemeId == schemeId) null else schemeId)
        }
    }
}
