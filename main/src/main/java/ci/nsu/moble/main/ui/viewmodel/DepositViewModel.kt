package ci.nsu.moble.main.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.moble.main.data.local.DepositCalculation
import ci.nsu.moble.main.data.network.TokenManager
import ci.nsu.moble.main.data.repository.DepositRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DepositViewModel(
    private val depositRepository: DepositRepository,
    private val authRepository: ci.nsu.moble.main.data.repository.AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DepositUiState>(DepositUiState.Idle)
    val uiState: StateFlow<DepositUiState> = _uiState

    // Вычисляем итоговую сумму вклада
    fun calculate(
        initialAmount: Double,
        periodMonths: Int,
        interestRate: Double,
        monthlyTopUp: Double?
    ): DepositResult {
        var total = initialAmount
        val rate = interestRate / 100.0 / 12.0

        for (month in 1..periodMonths) {
            total += total * rate
            if (monthlyTopUp != null) {
                total += monthlyTopUp
            }
        }

        val earned = total - initialAmount - (monthlyTopUp ?: 0.0) * periodMonths
        return DepositResult(
            finalAmount = total,
            interestEarned = earned
        )
    }

    fun saveCalculation(
        initialAmount: Double,
        periodMonths: Int,
        interestRate: Double,
        monthlyTopUp: Double?,
        finalAmount: Double,
        interestEarned: Double
    ) {
        val userId = TokenManager.userId
        if (userId == -1L) {
            _uiState.value = DepositUiState.Error("Пользователь не авторизован")
            return
        }

        viewModelScope.launch {
            _uiState.value = DepositUiState.Loading

            val calculation = DepositCalculation(
                userId = userId,
                initialAmount = initialAmount,
                periodMonths = periodMonths,
                interestRate = interestRate,
                monthlyTopUp = monthlyTopUp,
                finalAmount = finalAmount,
                interestEarned = interestEarned
            )

            val result = depositRepository.saveCalculation(calculation)
            _uiState.value = if (result.isSuccess) {
                DepositUiState.Saved
            } else {
                DepositUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка сохранения")
            }
        }
    }

    fun resetState() {
        _uiState.value = DepositUiState.Idle
    }
}

data class DepositResult(
    val finalAmount: Double,
    val interestEarned: Double
)

sealed class DepositUiState {
    object Idle : DepositUiState()
    object Loading : DepositUiState()
    object Saved : DepositUiState()
    data class Error(val message: String) : DepositUiState()
}