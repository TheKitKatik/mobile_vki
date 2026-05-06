package ci.nsu.moble.main.data.repository

import ci.nsu.moble.main.data.local.DepositCalculation
import ci.nsu.moble.main.data.local.DepositDao
import kotlinx.coroutines.flow.Flow

class DepositRepository(private val depositDao: DepositDao) {

    fun getCalculationsByUser(userId: Long): Flow<List<DepositCalculation>> {
        return depositDao.getCalculationsByUser(userId)
    }

    suspend fun saveCalculation(calculation: DepositCalculation): Result<Unit> {
        return try {
            depositDao.insertCalculation(calculation)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCalculation(calculation: DepositCalculation): Result<Unit> {
        return try {
            depositDao.deleteCalculation(calculation)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAllByUser(userId: Long): Result<Unit> {
        return try {
            depositDao.deleteAllByUser(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}