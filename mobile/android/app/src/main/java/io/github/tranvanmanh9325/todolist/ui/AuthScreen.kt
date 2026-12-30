package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.tranvanmanh9325.todolist.BuildConfig
import io.github.tranvanmanh9325.todolist.R

@Composable
fun AuthScreen(model: AuthViewModel) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    // Secrets are deliberately not saved into instance state.
    var password by androidx.compose.runtime.remember(model.step) { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    val step = model.step
    val context = LocalContext.current

    val backdrop = rememberLayerBackdrop()
    Box(Modifier.fillMaxSize()) {
        Aurora(Modifier.layerBackdrop(backdrop))
        Column(
            Modifier
                .align(Alignment.Center)
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 440.dp)
                .glass(backdrop, RoundedCornerShape(32.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(
                    when (step) {
                        AuthStep.LOGIN -> R.string.auth_welcome
                        AuthStep.REGISTER -> R.string.auth_create
                        else -> R.string.auth_forgot
                    },
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            if (step == AuthStep.REGISTER) {
                Field(name, { name = it }, R.string.auth_name)
            }
            if (step == AuthStep.LOGIN || step == AuthStep.REGISTER || step == AuthStep.FORGOT_EMAIL) {
                Field(email, { email = it }, R.string.auth_email, KeyboardType.Email)
            }
            if (step == AuthStep.FORGOT_CODE) {
                Text(stringResource(R.string.auth_codeSent))
                Field(code, { code = it.take(6) }, R.string.auth_code, KeyboardType.NumberPassword)
            }
            if (step == AuthStep.LOGIN || step == AuthStep.REGISTER || step == AuthStep.FORGOT_PASSWORD) {
                Field(password, { password = it }, if (step == AuthStep.FORGOT_PASSWORD) R.string.auth_newPassword else R.string.auth_password, KeyboardType.Password, secret = true)
                if (step != AuthStep.LOGIN) Text(stringResource(R.string.auth_passwordHint), style = MaterialTheme.typography.bodySmall)
            }
            model.error?.let { Text(errorText(it), color = MaterialTheme.colorScheme.error) }
            GlossyButton(
                text = stringResource(
                    when (step) {
                        AuthStep.LOGIN -> R.string.auth_signIn
                        AuthStep.REGISTER -> R.string.auth_signUp
                        AuthStep.FORGOT_EMAIL -> R.string.auth_sendCode
                        AuthStep.FORGOT_CODE -> R.string.auth_verify
                        AuthStep.FORGOT_PASSWORD -> R.string.auth_changePassword
                    },
                ),
                onClick = { model.submit(name, email, password, code) },
                enabled = !model.busy,
                modifier = Modifier.fillMaxWidth(),
            )
            if (BuildConfig.GOOGLE_CLIENT_ID.isNotEmpty() && (step == AuthStep.LOGIN || step == AuthStep.REGISTER)) {
                GoogleButton(enabled = !model.busy) { model.signInWithGoogle(context) }
            }
            if (step == AuthStep.LOGIN) {
                TextButton(onClick = { model.go(AuthStep.FORGOT_EMAIL) }) { Text(stringResource(R.string.auth_forgot)) }
                TextButton(onClick = { model.go(AuthStep.REGISTER) }) { Text(stringResource(R.string.auth_signUp)) }
            } else {
                TextButton(onClick = { model.go(AuthStep.LOGIN) }) { Text(stringResource(R.string.auth_back)) }
            }
        }
    }
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, label: Int, type: KeyboardType = KeyboardType.Text, secret: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
    )
}
