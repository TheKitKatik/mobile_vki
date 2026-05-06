package ci.nsu.moble.main.data.network

import ci.nsu.moble.main.data.model.GroupDto
import ci.nsu.moble.main.data.model.LoginRequest
import ci.nsu.moble.main.data.model.LoginResponse
import ci.nsu.moble.main.data.model.RegisterRequest
import ci.nsu.moble.main.data.model.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest)

    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @GET("groups")
    suspend fun getGroups(): List<GroupDto>
}