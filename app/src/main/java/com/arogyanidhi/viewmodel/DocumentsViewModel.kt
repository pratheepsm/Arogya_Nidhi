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

data class DocumentsUiState(
    val isLoading: Boolean = true,
    val schemes: List<Scheme> = emptyList(),
    val progress: Map<String, Boolean> = emptyMap(),
    val expandedSchemeId: String? = null,
    val snackbarMessage: String? = null
)

class DocumentsViewModel(
    private val repository: ArogyaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DocumentsUiState())
    val uiState: StateFlow<DocumentsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val schemes = repository.getSchemes()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    schemes = schemes,
                    expandedSchemeId = schemes.firstOrNull()?.id
                )
            }
        }
        viewModelScope.launch {
            repository.refreshDocumentProgress()
        }
        viewModelScope.launch {
            repository.observeDocumentProgress().collect { progress ->
                _uiState.update {
                    it.copy(progress = progress.associate { item -> key(item.schemeId, item.documentName) to item.isChecked })
                }
            }
        }
    }

    fun toggleScheme(schemeId: String) {
        _uiState.update {
            it.copy(expandedSchemeId = if (it.expandedSchemeId == schemeId) null else schemeId)
        }
    }

    fun setDocumentChecked(schemeId: String, documentName: String, checked: Boolean) {
        viewModelScope.launch {
            repository.setDocumentChecked(schemeId, documentName, checked)
            _uiState.update {
                it.copy(snackbarMessage = if (checked) "Marked as ready." else "Marked as pending.")
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    companion object {
        fun key(schemeId: String, documentName: String): String = "$schemeId::$documentName"
    }
}
