package app.ktsec1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.ktsec1.data.model.User
import app.ktsec1.data.repository.AuthRepository
import app.ktsec1.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _profileUpdateState = MutableStateFlow<ProfileUpdateState>(ProfileUpdateState.Idle)
    val profileUpdateState: StateFlow<ProfileUpdateState> = _profileUpdateState.asStateFlow()

    init {
        checkLoginStatus()
        loadCurrentUser()
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            when (val result = authRepository.login(username, password)) {
                is AuthResult.Success -> {
                    _loginState.value = LoginState.Success
                    _isLoggedIn.value = true
                }
                is AuthResult.Error -> {
                    _loginState.value = LoginState.Error(result.message)
                }
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading
            when (val result = authRepository.register(username, email, password, confirmPassword)) {
                is AuthResult.Success -> {
                    _registerState.value = RegisterState.Success
                    _isLoggedIn.value = true
                }
                is AuthResult.Error -> {
                    _registerState.value = RegisterState.Error(result.message)
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _isLoggedIn.value = false
        _loginState.value = LoginState.Idle
        _registerState.value = RegisterState.Idle
    }

    fun clearLoginError() {
        _loginState.value = LoginState.Idle
    }

    fun clearRegisterError() {
        _registerState.value = RegisterState.Idle
    }

    private fun checkLoginStatus() {
        _isLoggedIn.value = authRepository.isLoggedIn()
    }

    fun getCurrentUsername(): String? {
        return authRepository.getCurrentUsername()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            _currentUser.value = authRepository.getCurrentUser()
        }
    }

    fun updateUsername(newUsername: String) {
        viewModelScope.launch {
            _profileUpdateState.value = ProfileUpdateState.Loading
            when (val result = authRepository.updateUsername(newUsername)) {
                is AuthResult.Success -> {
                    _profileUpdateState.value = ProfileUpdateState.Success("Username updated successfully")
                    _currentUser.value = result.user
                }
                is AuthResult.Error -> {
                    _profileUpdateState.value = ProfileUpdateState.Error(result.message)
                }
            }
        }
    }

    fun updatePassword(newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            _profileUpdateState.value = ProfileUpdateState.Loading
            when (val result = authRepository.updatePassword(newPassword, confirmPassword)) {
                is AuthResult.Success -> {
                    _profileUpdateState.value = ProfileUpdateState.Success("Password updated successfully")
                    _currentUser.value = result.user
                }
                is AuthResult.Error -> {
                    _profileUpdateState.value = ProfileUpdateState.Error(result.message)
                }
            }
        }
    }

    fun updateProfileImage(imageUri: String?) {
        viewModelScope.launch {
            _profileUpdateState.value = ProfileUpdateState.Loading
            when (val result = authRepository.updateProfileImage(imageUri)) {
                is AuthResult.Success -> {
                    _profileUpdateState.value = ProfileUpdateState.Success("Profile image updated successfully")
                    _currentUser.value = result.user
                    // Принудительно обновляем данные пользователя
                    loadCurrentUser()
                }
                is AuthResult.Error -> {
                    _profileUpdateState.value = ProfileUpdateState.Error(result.message)
                }
            }
        }
    }

    fun clearProfileUpdateState() {
        _profileUpdateState.value = ProfileUpdateState.Idle
    }

    // Публичный метод для принудительного обновления данных пользователя
    fun refreshCurrentUser() {
        loadCurrentUser()
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}

sealed class ProfileUpdateState {
    object Idle : ProfileUpdateState()
    object Loading : ProfileUpdateState()
    data class Success(val message: String) : ProfileUpdateState()
    data class Error(val message: String) : ProfileUpdateState()
}
