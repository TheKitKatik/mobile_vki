package ci.nsu.moble.main.data.repository

import ci.nsu.moble.main.data.model.GroupDto
import ci.nsu.moble.main.data.model.LoginRequest
import ci.nsu.moble.main.data.model.RegisterRequest
import ci.nsu.moble.main.data.model.UserDto
import ci.nsu.moble.main.data.network.RetrofitClient
import ci.nsu.moble.main.data.network.TokenManager

class AuthRepository {

    private val api = RetrofitClient.apiService

    suspend fun login(login: String, password: String): Result<String> {
        return try {
            val response = api.login(LoginRequest(login, password))
            TokenManager.token = response.token
            TokenManager.userId = response.user.id.toLong()
            Result.success(response.token)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<Unit> {
        return try {
            api.register(request)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUsers(): Result<List<UserDto>> {
        return try {
            val users = api.getUsers()
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGroups(): Result<List<GroupDto>> {
        return try {
            val groups = api.getGroups()
            Result.success(groups)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        TokenManager.clear()
    }
}