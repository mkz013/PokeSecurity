package app.ktsec1.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.ktsec1.ui.viewmodel.AuthViewModel

@Composable
fun AuthNavigation(
    authViewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            onAuthSuccess()
        }
    }

    when (currentScreen) {
        AuthScreen.LOGIN -> {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = { currentScreen = AuthScreen.REGISTER },
                onLoginSuccess = onAuthSuccess
            )
        }
        AuthScreen.REGISTER -> {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { currentScreen = AuthScreen.LOGIN },
                onRegisterSuccess = onAuthSuccess
            )
        }
    }
}

@Composable
fun ProfileRoute(authViewModel: AuthViewModel) {
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val userKey = currentUser?.username

    key(userKey) {
        ProfileScreen(
            authViewModel = authViewModel,
            user = currentUser
        )
    }
}


enum class AuthScreen {
    LOGIN,
    REGISTER
}
