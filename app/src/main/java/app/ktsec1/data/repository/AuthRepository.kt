package app.ktsec1.data.repository

import app.ktsec1.data.dao.UserDAO
import app.ktsec1.data.model.User
import app.ktsec1.data.session.SessionManager
import app.ktsec1.security.InsecureCrypto

class AuthRepository(
    private val userDAO: UserDAO,
    private val sessionManager: SessionManager
) {

    suspend fun login(username: String, password: String): AuthResult {
        if (username.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Please enter username and password")
        }

        val encryptedPassword = InsecureCrypto.encryptPassword(password)
        val user = userDAO.login(username, encryptedPassword)
        return if (user != null) {
            sessionManager.saveUserSession(user.username, user.email, encryptedPassword)
            AuthResult.Success(user)
        } else {
            AuthResult.Error("Invalid username or password")
        }
    }

    suspend fun register(username: String, email: String, password: String, confirmPassword: String): AuthResult {
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("All fields must be filled")
        }

        if (password != confirmPassword) {
            return AuthResult.Error("Passwords do not match")
        }

        if (password.length < 6) {
            return AuthResult.Error("Password must contain at least 6 characters")
        }

        if (!isValidEmail(email)) {
            return AuthResult.Error("Please enter a valid email")
        }


        if (userDAO.isUsernameTaken(username) > 0) {
            return AuthResult.Error("A user with this username already exists")
        }

        if (userDAO.isEmailTaken(email) > 0) {
            return AuthResult.Error("A user with this email already exists")
        }


        return try {
            val encryptedPassword = InsecureCrypto.encryptPassword(password)
            val user = User(username = username, email = email, password = encryptedPassword)
            userDAO.registerUser(user)
            sessionManager.saveUserSession(user.username, user.email, encryptedPassword)
            AuthResult.Success(user)
        } catch (e: Exception) {
            AuthResult.Error("Registration error: ${e.message}")
        }
    }

    fun logout() {
        sessionManager.logout()
    }

    fun isLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }

    fun getCurrentUsername(): String? {
        return sessionManager.getUsername()
    }

    suspend fun getCurrentUser(): User? {
        val username = sessionManager.getUsername()
        return if (username != null) {
            userDAO.getUser(username)
        } else null
    }

    suspend fun updateUsername(newUsername: String): AuthResult {
        val currentUsername = sessionManager.getUsername()
        if (currentUsername == null) {
            return AuthResult.Error("No user logged in")
        }

        if (newUsername.isEmpty()) {
            return AuthResult.Error("Username cannot be empty")
        }

        if (userDAO.isUsernameTaken(newUsername) > 0 && newUsername != currentUsername) {
            return AuthResult.Error("A user with this username already exists")
        }

        return try {
            userDAO.updateUsername(currentUsername, newUsername)
            sessionManager.saveUserSession(newUsername, sessionManager.getEmail() ?: "")
            AuthResult.Success(userDAO.getUser(newUsername)!!)
        } catch (e: Exception) {
            AuthResult.Error("Error updating username: ${e.message}")
        }
    }

    suspend fun updatePassword(newPassword: String, confirmPassword: String): AuthResult {
        val username = sessionManager.getUsername()
        if (username == null) {
            return AuthResult.Error("No user logged in")
        }

        if (newPassword.isEmpty()) {
            return AuthResult.Error("Password cannot be empty")
        }

        if (newPassword != confirmPassword) {
            return AuthResult.Error("Passwords do not match")
        }

        if (newPassword.length < 6) {
            return AuthResult.Error("Password must contain at least 6 characters")
        }

        return try {
            val encryptedPassword = InsecureCrypto.encryptPassword(newPassword)
            userDAO.updatePassword(username, encryptedPassword)
            sessionManager.saveUserSession(username, sessionManager.getEmail() ?: "", encryptedPassword)
            AuthResult.Success(userDAO.getUser(username)!!)
        } catch (e: Exception) {
            AuthResult.Error("Error updating password: ${e.message}")
        }
    }

    suspend fun updateProfileImage(imageUri: String?): AuthResult {
        val username = sessionManager.getUsername()
        if (username == null) {
            return AuthResult.Error("No user logged in")
        }

        return try {
            userDAO.updateProfileImage(username, imageUri)
            val updatedUser = userDAO.getUser(username)
            if (updatedUser != null) {
                AuthResult.Success(updatedUser)
            } else {
                AuthResult.Error("Failed to retrieve updated user information")
            }
        } catch (e: Exception) {
            AuthResult.Error("Error updating profile image: ${e.message ?: "Unknown error occurred"}")
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }
}

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
