package ci.nsu.moble.main.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DepositDao {

    // Получить все расчёты конкретного пользователя
    @Query("SELECT * FROM deposit_calculations WHERE userId = :userId ORDER BY calculationDate DESC")
    fun getCalculationsByUser(userId: Long): Flow<List<DepositCalculation>>

    // Сохранить расчёт
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calculation: DepositCalculation)

    // Удалить расчёт
    @Delete
    suspend fun deleteCalculation(calculation: DepositCalculation)

    // Удалить все расчёты пользователя
    @Query("DELETE FROM deposit_calculations WHERE userId = :userId")
    suspend fun deleteAllByUser(userId: Long)
}