package com.arogyanidhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arogyanidhi.data.model.AuthResult
import com.arogyanidhi.data.model.AuthUser
import com.arogyanidhi.data.repository.ArogyaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val currentUser: AuthUser? = null,
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val district: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = true,
    val message: String? = null
) {
    val isLoggedIn: Boolean
        get() = currentUser != null
}

class AuthViewModel(
    private val repository: ArogyaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeCurrentUser().collect { user ->
                _uiState.update { it.copy(currentUser = user, isLoading = false) }
            }
        }
        viewModelScope.launch {
            repository.refreshCurrentUser()
        }
    }

    fun onFullNameChanged(value: String) = _uiState.update { it.copy(fullName = value) }

    fun onPhoneChanged(value: String) = _uiState.update { it.copy(phone = value.filter(Char::isDigit).take(10)) }

    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value) }

    fun onDistrictChanged(value: String) = _uiState.update { it.copy(district = value) }

    fun onPasswordChanged(value: String) = _uiState.update { it.copy(password = value) }

    fun onConfirmPasswordChanged(value: String) = _uiState.update { it.copy(confirmPassword = value) }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.phone.length < 10 || state.password.length < 6) {
            showMessage("Enter a 10-digit phone number and a password of at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.loginUser(state.phone, state.password)) {
                is AuthResult.Success -> {
                    clearForm()
                    _uiState.update { it.copy(currentUser = result.user, isLoading = false) }
                    onSuccess()
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
            }
        }
    }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        val trimmedName = state.fullName.trim()
        val trimmedDistrict = state.district.trim()
        when {
            trimmedName.length < 3 -> showMessage("Please enter the full name.")
            state.phone.length < 10 -> showMessage("Please enter a valid 10-digit phone number.")
            trimmedDistrict.length < 2 -> showMessage("Please enter your district.")
            state.password.length < 6 -> showMessage("Password should be at least 6 characters.")
            state.password != state.confirmPassword -> showMessage("Passwords do not match.")
            else -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }
                    when (
                        val result = repository.registerUser(
                            fullName = trimmedName,
                            phone = state.phone,
                            email = state.email,
                            district = trimmedDistrict,
                            password = state.password
                        )
                    ) {
                        is AuthResult.Success -> {
                            clearForm()
                            _uiState.update { it.copy(currentUser = result.user, isLoading = false) }
                            onSuccess()
                        }
                        is AuthResult.Error -> _uiState.update {
                            it.copy(isLoading = false, message = result.message)
                        }
                    }
                }
            }
        }
    }

    fun logout(onFinished: () -> Unit) {
        viewModelScope.launch {
            repository.logoutUser()
            clearForm()
            _uiState.update { it.copy(currentUser = null, isLoading = false) }
            onFinished()
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(message = message, isLoading = false) }
    }

    private fun clearForm() {
        _uiState.update {
            it.copy(
                fullName = "",
                phone = "",
                email = "",
                district = "",
                password = "",
                confirmPassword = ""
            )
        }
    }
}
