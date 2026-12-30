package io.github.tranvanmanh9325.todolist.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.credentials.exceptions.GetCredentialCancellationException
import io.github.tranvanmanh9325.todolist.data.Repository
import io.github.tranvanmanh9325.todolist.data.errorCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

enum class AuthStep { LOGIN, REGISTER, FORGOT_EMAIL, FORGOT_CODE, FORGOT_PASSWORD }

class AuthViewModel(private val repository: Repository) : ViewModel() {
    var step by mutableStateOf(AuthStep.LOGIN)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var email = ""
    private var resetToken = ""

    fun go(to: AuthStep) {
        step = to
        error = null
    }

    fun signInWithGoogle(activity: Context) {
        if (busy) return
        busy = true
        error = null
        viewModelScope.launch {
            try {
                val token = googleIdToken(activity)
                if (token == null) error = "UNKNOWN" else repository.google(token)
            } catch (e: CancellationException) {
                throw e
            } catch (_: GetCredentialCancellationException) {
                // The reader closed the chooser.
            } catch (e: Exception) {
                error = errorCode(e)
            } finally {
                busy = false
            }
        }
    }

    fun submit(name: String, emailInput: String, password: String, code: String) {
        if (busy) return
        busy = true
        error = null
        viewModelScope.launch {
            try {
                when (step) {
                    AuthStep.LOGIN -> repository.login(emailInput.trim(), password)
                    AuthStep.REGISTER -> repository.register(name.trim(), emailInput.trim(), password)
                    AuthStep.FORGOT_EMAIL -> {
                        email = emailInput.trim()
                        repository.forgot(email)
                        go(AuthStep.FORGOT_CODE)
                    }
                    AuthStep.FORGOT_CODE -> {
                        resetToken = repository.verify(email, code.trim())
                        go(AuthStep.FORGOT_PASSWORD)
                    }
                    AuthStep.FORGOT_PASSWORD -> {
                        repository.reset(resetToken, password)
                        go(AuthStep.LOGIN)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = errorCode(e)
            } finally {
                busy = false
            }
        }
    }
}
