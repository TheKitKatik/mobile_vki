package ci.nsu.moble.main.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Users : BottomNavItem(
        route = Routes.USERS,
        label = "Пользователи",
        icon = Icons.Default.People
    )
    object History : BottomNavItem(
        route = Routes.HISTORY,
        label = "Мои расчёты",
        icon = Icons.Default.History
    )
    object Deposit : BottomNavItem(
        route = Routes.DEPOSIT,
        label = "Новый расчёт",
        icon = Icons.Default.Calculate
    )
}