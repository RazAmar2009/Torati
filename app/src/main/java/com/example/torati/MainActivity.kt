package com.example.torati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Light status-bar icons on our dark background
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Navy, surface = Navy)) {
                // Hebrew app: always right-to-left, even if the phone is set to English
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ToratiApp()
                }
            }
        }
    }
}

private enum class Screen { Login, SignUp, Home }

@Composable
private fun ToratiApp() {
    val repo = remember { AuthRepository() }
    var screen by rememberSaveable {
        mutableStateOf(if (repo.currentUser != null) Screen.Home else Screen.Login)
    }

    when (screen) {
        Screen.Login -> LoginScreen(
            repo = repo,
            onLoggedIn = { screen = Screen.Home },
            onSignUpClick = { screen = Screen.SignUp },
        )
        Screen.SignUp -> {
            BackHandler { screen = Screen.Login }
            SignUpScreen(
                repo = repo,
                onSignedUp = { screen = Screen.Home },
                onLoginClick = { screen = Screen.Login },
            )
        }
        Screen.Home -> HomeScreen(repo = repo, onLoggedOut = { screen = Screen.Login })
    }
}

// Temporary home screen, just to show that login worked
@Composable
private fun HomeScreen(repo: AuthRepository, onLoggedOut: () -> Unit) {
    var name by remember { mutableStateOf(repo.currentUser?.displayName.orEmpty()) }
    LaunchedEffect(Unit) {
        // Read the name we saved in Firestore at sign-up
        runCatching { repo.loadFullName() }.getOrNull()?.let { name = it }
    }

    AuthBackground {
        AppHeader()
        Spacer(Modifier.height(48.dp))
        Text("שלום, $name!", color = Cream, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("התחברת בהצלחה", color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(32.dp))
        GoldButton("התנתקות") {
            repo.signOut()
            onLoggedOut()
        }
    }
}