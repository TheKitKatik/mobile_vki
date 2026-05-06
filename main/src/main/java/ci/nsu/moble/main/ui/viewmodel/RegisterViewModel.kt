package ci.nsu.moble.main.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.moble.main.data.model.PersonDto
import ci.nsu.moble.main.data.model.RegisterRequest
import ci.nsu.moble.main.data.model.GroupDto
import ci.nsu.moble.main.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterViewModel (
    private val repository: AuthRepository
): ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState

    private val _groups = MutableStateFlow<List<GroupDto>>(emptyList())
    val groups: StateFlow<List<GroupDto>> = _groups

    init {
        loadGroups()
    }

    private fun loadGroups() {
        viewModelScope.launch {
            val result = repository.getGroups()
            if (result.isSuccess) {
                _groups.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        middleName: String,
        birthDate: String,
        gender: String,
        groupId: Int,
        login: String,
        password: String,
        email: String,
        phoneNumber: String
    ) {
        if (firstName.isBlank() || lastName.isBlank() || login.isBlank() ||
            password.isBlank() || email.isBlank() || birthDate.isBlank()
        ) {
            _uiState.value = RegisterUiState.Error("Заполните все обязательные поля")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading

            val request = RegisterRequest(
                login = login,
                password = password,
                email = email,
                phoneNumber = phoneNumber,
                roleId = 1,
                authAllowed = true,
                person = PersonDto(
                    firstName = firstName,
                    lastName = lastName,
                    middleName = middleName.ifBlank { null },
                    birthDate = birthDate,
                    gender = gender,
                    groupId = groupId
                )
            )

            val result = repository.register(request)
            _uiState.value = if (result.isSuccess) {
                RegisterUiState.Success
            } else {
                RegisterUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка регистрации")
            }
        }
    }

    fun resetState() {
        _uiState.value = RegisterUiState.Idle
    }
}

sealed class RegisterUiState {
    object Idle : RegisterUiState()
    object Loading : RegisterUiState()
    object Success : RegisterUiState()
    data class Error(val message: String) : RegisterUiState()
}