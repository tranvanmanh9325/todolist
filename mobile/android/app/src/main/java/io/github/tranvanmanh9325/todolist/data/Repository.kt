package io.github.tranvanmanh9325.todolist.data

import android.os.LocaleList
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private val json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
}

class Repository(baseUrl: String, private val store: TokenStore) {
    @Volatile private var accessToken: String? = null
    private val signedInState = MutableStateFlow(store.refreshToken != null)
    val signedIn = signedInState.asStateFlow()

    private fun <T> service(client: OkHttpClient, type: Class<T>, baseUrl: String): T = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(type)

    /** So the server can write emails in the device's language. */
    private val language = Interceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("Accept-Language", LocaleList.getDefault().toLanguageTags()).build())
    }

    private val auth: AuthApi = service(OkHttpClient.Builder().addInterceptor(language).build(), AuthApi::class.java, baseUrl)

    val api: TodoApi = service(
        OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain -> chain.proceed(chain.request().authorized()) })
            .authenticator(TokenAuthenticator())
            .build(),
        TodoApi::class.java,
        baseUrl,
    )

    private fun Request.authorized() =
        accessToken?.let { newBuilder().header("Authorization", "Bearer $it").build() } ?: this

    /** Refreshes once per expired token, even when several requests fail at the same moment. */
    private inner class TokenAuthenticator : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (response.priorResponse != null) return null
            synchronized(this) {
                val used = response.request.header("Authorization")
                if (accessToken != null && used != "Bearer $accessToken") return response.request.authorized()
                return if (renew()) response.request.authorized() else null
            }
        }
    }

    private fun renew(): Boolean {
        val refresh = store.refreshToken ?: return false.also { clear() }
        val result = auth.refresh(RefreshRequest(refresh)).execute()
        val session = result.body()
        if (session != null) {
            open(session)
            return true
        }
        // Only a rejected token ends the session; a server outage must not sign the user out.
        if (result.code() == 401) clear()
        return false
    }

    private fun open(session: Session) {
        accessToken = session.accessToken
        store.refreshToken = session.refreshToken
        signedInState.value = true
    }

    private fun clear() {
        accessToken = null
        store.refreshToken = null
        signedInState.value = false
    }

    suspend fun login(email: String, password: String) = open(auth.login(Credentials(email, password)))

    suspend fun google(idToken: String) = open(auth.google(GoogleToken(idToken)))

    suspend fun register(name: String, email: String, password: String) =
        open(auth.register(Registration(name, email, password)))

    suspend fun forgot(email: String) = auth.forgot(EmailRequest(email)).orThrow()

    suspend fun verify(email: String, code: String) = auth.verify(VerifyRequest(email, code)).resetToken

    suspend fun reset(token: String, password: String) = auth.reset(ResetRequest(token, password)).orThrow()

    suspend fun logout() {
        store.refreshToken?.let { token ->
            try {
                auth.logout(RefreshRequest(token))
            } catch (_: IOException) {
                // Offline: the local session is still removed below.
            }
        }
        withContext(Dispatchers.Default) { clear() }
    }

    suspend fun deleteAccount() {
        api.deleteAccount().orThrow()
        clear()
    }
}

fun retrofit2.Response<Unit>.orThrow() {
    if (!isSuccessful) throw HttpException(this)
}

/** Server problem code, or NETWORK / UNKNOWN. */
fun errorCode(error: Throwable): String = when (error) {
    is HttpException -> runCatching {
        json.decodeFromString<Problem>(error.response()?.errorBody()?.string().orEmpty()).code
    }.getOrNull() ?: "UNKNOWN"
    is IOException -> "NETWORK"
    else -> "UNKNOWN"
}
