package com.arogyanidhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arogyanidhi.data.repository.ArogyaRepository

class ArogyaViewModelFactory(
    private val repository: ArogyaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(repository) as T
            modelClass.isAssignableFrom(EligibilityViewModel::class.java) ->
                EligibilityViewModel(repository) as T
            modelClass.isAssignableFrom(SchemesViewModel::class.java) ->
                SchemesViewModel(repository) as T
            modelClass.isAssignableFrom(HospitalsViewModel::class.java) ->
                HospitalsViewModel(repository) as T
            modelClass.isAssignableFrom(DocumentsViewModel::class.java) ->
                DocumentsViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
