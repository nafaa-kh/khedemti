package com.khedemti.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.khedemti.app.security.AuthConfig
import com.khedemti.app.security.AuthManager
import com.khedemti.app.security.LoginResult
import com.khedemti.app.ui.i18n.AppLanguage
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors

@Composable
fun LoginScreen(
    authConfig: AuthConfig,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAuthenticated: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current

    var username by remember(authConfig.username) { mutableStateOf(authConfig.username) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(KhedemtiColors.Navy, KhedemtiColors.NavyLight, KhedemtiColors.SlateBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Language bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                AppLanguage.entries.forEach { lang ->
                    TextButton(onClick = { onSelectLanguage(lang) }) {
                        Text(
                            text = when (lang) {
                                AppLanguage.FR -> "FR"
                                AppLanguage.AR -> "ع"
                                AppLanguage.EN -> "EN"
                            },
                            color = if (currentLanguage == lang) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(KhedemtiColors.Amber),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = s.loginTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = s.loginSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (authConfig.username.isNotBlank()) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                errorMessage = null
                            },
                            label = { Text(s.username) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        label = { Text(s.password) },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = KhedemtiColors.Crimson,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    successMessage?.let { ok ->
                        Text(
                            text = ok,
                            style = MaterialTheme.typography.bodySmall,
                            color = KhedemtiColors.Emerald,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            successMessage = null
                            when (val result = AuthManager.verifyLogin(context, username, password)) {
                                LoginResult.Success -> onAuthenticated()
                                is LoginResult.InvalidCredentials -> {
                                    errorMessage = "${s.invalidCredentials} (${result.remainingAttempts})"
                                }
                                is LoginResult.LockedOut -> {
                                    errorMessage = "${s.lockedOutMessage} ${result.remainingSeconds}s"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Navy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(s.signIn, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            errorMessage = null
                            showRecoveryDialog = true
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(s.forgotPassword, color = KhedemtiColors.Amber, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        ForgotPasswordDialog(
            authConfig = authConfig,
            onPasswordReset = {
                showRecoveryDialog = false
                password = ""
                errorMessage = null
                successMessage = s.passwordUpdated
            },
            onDismiss = { showRecoveryDialog = false }
        )
    }
}

@Composable
private fun ForgotPasswordDialog(
    authConfig: AuthConfig,
    onPasswordReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current

    // 0 = Security Questions, 1 = Recovery Key
    var methodTab by remember { mutableIntStateOf(0) }
    var answer1 by remember { mutableStateOf("") }
    var answer2 by remember { mutableStateOf("") }
    var recoveryKeyInput by remember { mutableStateOf("") }
    var verified by remember { mutableStateOf(false) }

    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val q1Text = s.securityQuestions.getOrElse(authConfig.securityQuestion1Index) { s.securityQuestions.first() }
    val q2Text = s.securityQuestions.getOrElse(authConfig.securityQuestion2Index) { s.securityQuestions.last() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (!verified) s.forgotPassword else s.resetPassword) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!verified) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = methodTab == 0,
                            onClick = {
                                methodTab = 0
                                errorMsg = null
                            },
                            label = { Text(s.recoverViaQuestions, style = MaterialTheme.typography.labelSmall) }
                        )
                        FilterChip(
                            selected = methodTab == 1,
                            onClick = {
                                methodTab = 1
                                errorMsg = null
                            },
                            label = { Text(s.recoverViaKey, style = MaterialTheme.typography.labelSmall) }
                        )
                    }

                    if (methodTab == 0) {
                        Text(q1Text, style = MaterialTheme.typography.labelMedium, color = KhedemtiColors.Navy)
                        OutlinedTextField(
                            value = answer1,
                            onValueChange = {
                                answer1 = it
                                errorMsg = null
                            },
                            label = { Text(s.securityAnswer) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(q2Text, style = MaterialTheme.typography.labelMedium, color = KhedemtiColors.Navy)
                        OutlinedTextField(
                            value = answer2,
                            onValueChange = {
                                answer2 = it
                                errorMsg = null
                            },
                            label = { Text(s.securityAnswer) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        OutlinedTextField(
                            value = recoveryKeyInput,
                            onValueChange = {
                                recoveryKeyInput = it
                                errorMsg = null
                            },
                            label = { Text(s.recoveryKeyTitle) },
                            placeholder = { Text(s.recoveryKeyHint) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            errorMsg = null
                        },
                        label = { Text(s.newPassword) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMsg = null
                        },
                        label = { Text(s.confirmPassword) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.Crimson)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!verified) {
                    val ok = if (methodTab == 0) {
                        AuthManager.verifySecurityQuestions(context, answer1, answer2)
                    } else {
                        AuthManager.verifyRecoveryKey(context, recoveryKeyInput)
                    }
                    if (ok) {
                        verified = true
                        errorMsg = null
                    } else {
                        errorMsg = s.recoveryFailed
                    }
                } else {
                    when {
                        newPassword.length < 4 -> errorMsg = s.passwordTooShort
                        newPassword != confirmPassword -> errorMsg = s.passwordsDoNotMatch
                        else -> {
                            AuthManager.resetPasswordAfterRecovery(context, newPassword)
                            onPasswordReset()
                        }
                    }
                }
            }) {
                Text(if (!verified) s.verifyAndContinue else s.resetPassword, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
