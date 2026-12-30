package io.github.tranvanmanh9325.todolist.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Unauthenticated endpoints, served by a client without the token interceptor. */
interface AuthApi {
    @POST("api/v1/auth/login") suspend fun login(@Body body: Credentials): Session
    @POST("api/v1/auth/google") suspend fun google(@Body body: GoogleToken): Session
    @POST("api/v1/auth/register") suspend fun register(@Body body: Registration): Session
    @POST("api/v1/auth/refresh") fun refresh(@Body body: RefreshRequest): retrofit2.Call<Session>
    @POST("api/v1/auth/logout") suspend fun logout(@Body body: RefreshRequest): Response<Unit>
    @POST("api/v1/auth/password/forgot") suspend fun forgot(@Body body: EmailRequest): Response<Unit>
    @POST("api/v1/auth/password/verify") suspend fun verify(@Body body: VerifyRequest): VerifyResponse
    @POST("api/v1/auth/password/reset") suspend fun reset(@Body body: ResetRequest): Response<Unit>
}

interface TodoApi {
    @GET("api/v1/tasks") suspend fun tasks(): List<Task>
    @POST("api/v1/tasks") suspend fun create(@Body body: TaskInput): Task
    @PUT("api/v1/tasks/{id}") suspend fun update(@Path("id") id: Long, @Body body: TaskInput): Task
    @POST("api/v1/tasks/{id}/complete") suspend fun complete(@Path("id") id: Long): Task
    @POST("api/v1/tasks/{id}/reopen") suspend fun reopen(@Path("id") id: Long): Task
    @DELETE("api/v1/tasks/{id}") suspend fun delete(@Path("id") id: Long): Response<Unit>
    @GET("api/v1/focus-sessions") suspend fun focusDays(@Query("from") from: String): List<DailyFocus>
    @POST("api/v1/focus-sessions") suspend fun recordFocus(@Body body: FocusInput): Response<Unit>
    @GET("api/v1/projects") suspend fun projects(): List<Project>
    @POST("api/v1/projects") suspend fun createProject(@Body body: ProjectInput): Project
    @DELETE("api/v1/me") suspend fun deleteAccount(): Response<Unit>
}
