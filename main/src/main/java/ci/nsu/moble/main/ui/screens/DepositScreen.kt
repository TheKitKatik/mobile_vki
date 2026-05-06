package ci.nsu.moble.main.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ci.nsu.moble.main.ui.viewmodel.DepositResult
import ci.nsu.moble.main.ui.viewmodel.DepositUiState
import ci.nsu.moble.main.ui.viewmodel.DepositViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DepositScreen(
    viewModel: DepositViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Шаг 1 или шаг 2
    var currentStep by remember { mutableIntStateOf(1) }

    // Поля шага 1
    var initialAmount by remember { mutableStateOf("") }
    var periodMonths by remember { mutableStateOf("") }
    var interestRate by remember { mutableStateOf("") }

    // Поля шага 2
    var monthlyTopUp by remember { mutableStateOf("") }

    // Результат расчёта
    var depositResult by remember { mutableStateOf<DepositResult?>(null) }

    // Снэкбар для уведомлений
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (uiState) {
            is DepositUiState.Saved -> {
                snackbarHostState.showSnackbar("Расчёт сохранён!")
                viewModel.resetState()
            }
            is DepositUiState.Error -> {
                snackbarHostState.showSnackbar((uiState as DepositUiState.Error).message)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Новый расчёт",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Индикатор шага
            StepIndicator(currentStep = currentStep)

            Spacer(modifier = Modifier.height(24.dp))

            // ШАГ 1 — основные параметры
            if (currentStep == 1) {
                Step1Content(
                    initialAmount = initialAmount,
                    periodMonths = periodMonths,
                    interestRate = interestRate,
                    onInitialAmountChange = { initialAmount = it },
                    onPeriodMonthsChange = { periodMonths = it },
                    onInterestRateChange = { interestRate = it },
                    onNext = {
                        if (initialAmount.isBlank() || periodMonths.isBlank() || interestRate.isBlank()) return@Step1Content
                        currentStep = 2
                    }
                )
            }

            // ШАГ 2 — дополнительные параметры + результат
            if (currentStep == 2) {
                Step2Content(
                    monthlyTopUp = monthlyTopUp,
                    onMonthlyTopUpChange = { monthlyTopUp = it },
                    depositResult = depositResult,
                    isLoading = uiState is DepositUiState.Loading,
                    onCalculate = {
                        val initial = initialAmount.toDoubleOrNull() ?: return@Step2Content
                        val period = periodMonths.toIntOrNull() ?: return@Step2Content
                        val rate = interestRate.toDoubleOrNull() ?: return@Step2Content
                        val topUp = monthlyTopUp.toDoubleOrNull()

                        depositResult = viewModel.calculate(initial, period, rate, topUp)
                    },
                    onSave = {
                        val result = depositResult ?: return@Step2Content
                        val initial = initialAmount.toDoubleOrNull() ?: return@Step2Content
                        val period = periodMonths.toIntOrNull() ?: return@Step2Content
                        val rate = interestRate.toDoubleOrNull() ?: return@Step2Content
                        val topUp = monthlyTopUp.toDoubleOrNull()

                        viewModel.saveCalculation(
                            initialAmount = initial,
                            periodMonths = period,
                            interestRate = rate,
                            monthlyTopUp = topUp,
                            finalAmount = result.finalAmount,
                            interestEarned = result.interestEarned
                        )
                    },
                    onBack = {
                        currentStep = 1
                        depositResult = null
                    }
                )
            }
        }
    }
}

// --- Индикатор шага ---

@Composable
fun StepIndicator(currentStep: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        StepCircle(number = 1, isActive = currentStep == 1, isDone = currentStep > 1)
        HorizontalDivider(modifier = Modifier.width(48.dp))
        StepCircle(number = 2, isActive = currentStep == 2, isDone = false)
    }
}

@Composable
fun StepCircle(number: Int, isActive: Boolean, isDone: Boolean) {
    val color = when {
        isActive -> MaterialTheme.colorScheme.primary
        isDone -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = color,
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (isDone) "✓" else number.toString(),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

// --- Шаг 1 ---

@Composable
fun Step1Content(
    initialAmount: String,
    periodMonths: String,
    interestRate: String,
    onInitialAmountChange: (String) -> Unit,
    onPeriodMonthsChange: (String) -> Unit,
    onInterestRateChange: (String) -> Unit,
    onNext: () -> Unit
) {
    val isValid = initialAmount.isNotBlank() &&
            periodMonths.isNotBlank() &&
            interestRate.isNotBlank()

    OutlinedTextField(
        value = initialAmount,
        onValueChange = onInitialAmountChange,
        label = { Text("Сумма вклада (₽)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = periodMonths,
        onValueChange = onPeriodMonthsChange,
        label = { Text("Срок (месяцев)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = interestRate,
        onValueChange = onInterestRateChange,
        label = { Text("Процентная ставка (% годовых)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onNext,
        modifier = Modifier.fillMaxWidth(),
        enabled = isValid
    ) {
        Text("Далее →")
    }
}

// --- Шаг 2 ---

@Composable
fun Step2Content(
    monthlyTopUp: String,
    onMonthlyTopUpChange: (String) -> Unit,
    depositResult: DepositResult?,
    isLoading: Boolean,
    onCalculate: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    OutlinedTextField(
        value = monthlyTopUp,
        onValueChange = onMonthlyTopUpChange,
        label = { Text("Ежемесячное пополнение (₽, необязательно)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onCalculate,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Рассчитать")
    }

    // Результат расчёта
    depositResult?.let { result ->
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Результат расчёта",
                    style = MaterialTheme.typography.titleMedium
                )
                ResultRow(
                    label = "Итоговая сумма:",
                    value = formatMoney(result.finalAmount)
                )
                ResultRow(
                    label = "Доход от процентов:",
                    value = formatMoney(result.interestEarned)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Сохранить расчёт")
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedButton(
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("← Назад")
    }
}

// --- Вспомогательные компоненты ---

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

fun formatMoney(amount: Double): String {
    val format = NumberFormat.getNumberInstance(Locale("ru", "RU"))
    format.maximumFractionDigits = 2
    format.minimumFractionDigits = 2
    return "${format.format(amount)} ₽"
}