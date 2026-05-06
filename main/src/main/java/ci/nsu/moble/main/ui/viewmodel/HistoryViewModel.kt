package ci.nsu.moble.main.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.moble.main.data.local.DepositCalculation
import ci.nsu.moble.main.data.network.TokenManager
import ci.nsu.moble.main.data.repository.DepositRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val depositRepository: DepositRepository,
    private val authRepository: ci.nsu.moble.main.data.repository.AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState

    init {
        loadHistory()
    }

    fun loadHistory() {
        val userId = TokenManager.userId
        if (userId == -1L) {
            _uiState.value = HistoryUiState.Error("Пользователь не авторизован")
            return
        }

        viewModelScope.launch {
            // Flow автоматически обновит UI при любом изменении в БД
            depositRepository.getCalculationsByUser(userId).collect { calculations ->
                _uiState.value = HistoryUiState.Success(calculations)
            }
        }
    }

    fun deleteCalculation(calculation: DepositCalculation) {
        viewModelScope.launch {
            depositRepository.deleteCalculation(calculation)
        }
    }

    fun deleteAll() {
        val userId = TokenManager.userId
        if (userId == -1L) return

        viewModelScope.launch {
            depositRepository.deleteAllByUser(userId)
        }
    }
}

sealed class HistoryUiState {
    object Loading : HistoryUiState()
    data class Success(val calculations: List<DepositCalculation>) : HistoryUiState()
    data class Error(val message: String) : HistoryUiState()
}