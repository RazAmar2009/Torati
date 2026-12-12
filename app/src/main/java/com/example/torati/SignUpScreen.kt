package com.example.torati

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(repo: AuthRepository, onSignedUp: () -> Unit, onLoginClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    var fullName by rememberSaveable { mutableStateOf("") }
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<StatusMessage?>(null) }

    AuthBackground {
        AppHeader()
        Spacer(Modifier.height(24.dp))
        Text("הרשמה", color = Cream, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("הצטרפו לקהילה שלנו", color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(20.dp))

        AuthTextField(fullName, { fullName = it }, "שם מלא", Icons.Filled.Person)
        AuthTextField(identifier, { identifier = it }, "אימייל או מספר טלפון", Icons.Filled.Email, KeyboardType.Email)
        AuthTextField(password, { password = it }, "סיסמה", Icons.Filled.Lock, isPassword = true)
        AuthTextField(confirm, { confirm = it }, "אשר סיסמה", Icons.Filled.Lock, isPassword = true, imeAction = ImeAction.Done)
        StatusText(message)
        Spacer(Modifier.height(16.dp))

        GoldButton("הרשמה", loading) {
            val id = LoginId.parse(identifier)
            val error = when {
                fullName.isBlank() -> "נא להזין שם מלא"
                id == null -> "נא להזין אימייל או מספר טלפון תקין"
                password.length < 6 -> "הסיסמה צריכה להכיל לפחות 6 תווים"
                password != confirm -> "הסיסמאות אינן תואמות"
                else -> null
            }
            if (error != null || id == null) {
                message = error?.let { StatusMessage(it) }
                return@GoldButton
            }
            scope.launch {
                loading = true
                message = null
                try {
                    repo.signUp(fullName.trim(), id, password)
                    onSignedUp()
                } catch (e: Exception) {
                    message = StatusMessage(authErrorMessage(e))
                } finally {
                    loading = false
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        Text(
            buildAnnotatedString {
                append("ביצוע ההרשמה מהווה הסכמה ")
                withStyle(SpanStyle(color = Gold, textDecoration = TextDecoration.Underline)) {
                    append("לתנאי השימוש")
                }
            },
            color = Cream,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("כבר יש לך חשבון?", color = Cream, fontSize = 16.sp)
            LinkText("התחברות", onClick = onLoginClick)
        }
    }
}