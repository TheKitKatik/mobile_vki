package ci.nsu.moble.main.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.moble.main.data.model.UserDto
import ci.nsu.moble.main.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel (
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = MainUiState.Loading
            val result = repository.getUsers()
            _uiState.value = if (result.isSuccess) {
                MainUiState.Success(result.getOrDefault(emptyList()))
            } else {
                MainUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка загрузки")
            }
        }
    }

    fun logout() {
        repository.logout()
    }
}

sealed class MainUiState {
    object Loading : MainUiState()
    data class Success(val users: List<UserDto>) : MainUiState()
    data class Error(val message: String) : MainUiState()
}