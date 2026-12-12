package com.example.torati

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(repo: AuthRepository, onLoggedIn: () -> Unit, onSignUpClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<StatusMessage?>(null) }

    AuthBackground {
        AppHeader()
        Spacer(Modifier.height(28.dp))
        Text("ברוכים הבאים!", color = Cream, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("התחברו כדי להמשיך במסע שלכם", color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(20.dp))

        AuthTextField(identifier, { identifier = it }, "אימייל או מספר טלפון", Icons.Filled.Email, KeyboardType.Email)
        AuthTextField(password, { password = it }, "סיסמה", Icons.Filled.Lock, isPassword = true, imeAction = ImeAction.Done)
        StatusText(message)
        Spacer(Modifier.height(16.dp))

        GoldButton("התחברות", loading) {
            val id = LoginId.parse(identifier)
            when {
                id == null -> message = StatusMessage("נא להזין אימייל או מספר טלפון תקין")
                password.isEmpty() -> message = StatusMessage("נא להזין סיסמה")
                else -> scope.launch {
                    loading = true
                    message = null
                    try {
                        repo.signIn(id, password)
                        onLoggedIn()
                    } catch (e: Exception) {
                        message = StatusMessage(authErrorMessage(e))
                    } finally {
                        loading = false
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        LinkText("שכחת סיסמה?", color = Cream) {
            val email = LoginId.parse(identifier)?.email
            if (email == null) {
                message = StatusMessage("כתבו את האימייל שלכם בשדה למעלה ונשלח אליו קישור לאיפוס")
            } else {
                scope.launch {
                    message = try {
                        repo.sendPasswordReset(email)
                        StatusMessage("שלחנו קישור לאיפוס סיסמה אל $email", isError = false)
                    } catch (e: Exception) {
                        StatusMessage(authErrorMessage(e))
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("אין לך חשבון?", color = Cream, fontSize = 16.sp)
            LinkText("הירשם עכשיו", onClick = onSignUpClick)
        }
    }
}