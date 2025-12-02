package app.ktsec1.ui.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.ktsec1.data.model.User
import app.ktsec1.data.repository.AuthRepository
import app.ktsec1.data.repository.AuthResult
import app.ktsec1.util.SecureImageStorage
import app.ktsec1.util.RootCheck
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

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

    private val _isRooted = MutableStateFlow(false)
    val isRooted: StateFlow<Boolean> = _isRooted.asStateFlow()

    init {
        checkLoginStatus()
        refreshCurrentUser()
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            when (val result = authRepository.login(username, password)) {
                is AuthResult.Success -> {
                    _loginState.value = LoginState.Success
                    _isLoggedIn.value = true
                    refreshCurrentUser()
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
                    refreshCurrentUser()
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
        _currentUser.value = null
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

    fun refreshCurrentUser() {
        viewModelScope.launch {
            val latestUser = withContext(Dispatchers.IO) {
                authRepository.getCurrentUser()
            }
            _currentUser.value = latestUser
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
                    refreshCurrentUser()
                }
                is AuthResult.Error -> {
                    _profileUpdateState.value = ProfileUpdateState.Error(result.message)
                }
            }
        }
    }

    /**
     * Captures photo from camera URI, encrypts it, and saves to secure storage
     * @param context Application context
     * @param photoUri The URI of the photo taken by the camera
     */
    fun captureAndSaveProfilePhoto(context: Context, photoUri: Uri, tempFilePath: String?) {
        viewModelScope.launch {
            _profileUpdateState.value = ProfileUpdateState.Loading
            var encryptedFilePath: String? = null
            val repoResult = withContext(Dispatchers.IO) {
                try {
                    val bitmap = context.contentResolver.openInputStream(photoUri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }

                    if (bitmap == null) {
                        return@withContext AuthResult.Error("Failed to load captured image")
                    }

                    _currentUser.value?.profileImageUri?.let { oldPath ->
                        SecureImageStorage.deleteEncryptedImage(oldPath)
                    }

                    encryptedFilePath = SecureImageStorage.saveEncryptedImage(context, bitmap)

                    if (encryptedFilePath == null) {
                        return@withContext AuthResult.Error("Failed to save encrypted image")
                    }

                    authRepository.updateProfileImage(encryptedFilePath)
                } catch (e: Exception) {
                    AuthResult.Error("Error processing photo: ${e.message}")
                } finally {
                    deleteTempPhotoFile(tempFilePath)
                }
            }

            when (repoResult) {
                is AuthResult.Success -> {
                    _profileUpdateState.value = ProfileUpdateState.Success("Profile photo captured and saved securely")
                    _currentUser.value = repoResult.user
                    refreshCurrentUser()
                    encryptedFilePath?.let { path ->
                        withContext(Dispatchers.IO) {
                            SecureImageStorage.cleanupOldImages(context, path)
                        }
                    }
                }
                is AuthResult.Error -> {
                    encryptedFilePath?.let { SecureImageStorage.deleteEncryptedImage(it) }
                    _profileUpdateState.value = ProfileUpdateState.Error(repoResult.message)
                }
            }
        }
    }

    fun handlePhotoCaptureFailure(tempFilePath: String?, message: String = "Camera capture failed") {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                deleteTempPhotoFile(tempFilePath)
            }
            _profileUpdateState.value = ProfileUpdateState.Error(message)
        }
    }

    fun clearProfileUpdateState() {
        _profileUpdateState.value = ProfileUpdateState.Idle
    }

    /**
     * Checks if the device is rooted and updates the isRooted state
     */
    fun checkRoot(context: Context) {
        viewModelScope.launch {
            val isDeviceRooted = withContext(Dispatchers.IO) {
                RootCheck.isDeviceRooted(context)
            }
            _isRooted.value = isDeviceRooted
        }
    }

    /**
     * Helper function to determine if the app should be blocked due to root
     */
    fun shouldBlockForRoot(): Boolean = _isRooted.value

    /**
     * For demo/testing purposes: Force enable root blocking
     */
    fun enableRootBlockingDemo() {
        _isRooted.value = true
    }

    /**
     * For demo/testing purposes: Disable root blocking
     */
    fun disableRootBlockingDemo() {
        _isRooted.value = false
    }

    private fun deleteTempPhotoFile(tempFilePath: String?) {
        if (tempFilePath.isNullOrBlank()) return
        val tempFile = File(tempFilePath)
        if (tempFile.exists() && !tempFile.delete()) {
            Log.w("AuthViewModel", "Failed to delete temp photo file: $tempFilePath")
        }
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
