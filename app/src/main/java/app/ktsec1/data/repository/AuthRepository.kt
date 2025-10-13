package app.ktsec1.data.repository

import app.ktsec1.data.dao.UserDAO
import app.ktsec1.data.model.User
import app.ktsec1.data.session.SessionManager

class AuthRepository(
    private val userDAO: UserDAO,
    private val sessionManager: SessionManager
) {

    suspend fun login(username: String, password: String): AuthResult {
        if (username.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Please enter username and password")
        }

        val user = userDAO.login(username, password)
        return if (user != null) {
            sessionManager.saveUserSession(user.username, user.email)
            AuthResult.Success(user)
        } else {
            AuthResult.Error("Invalid username or password")
        }
    }

    suspend fun register(username: String, email: String, password: String, confirmPassword: String): AuthResult {
        // Валидация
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

        // Проверка на существование пользователя
        if (userDAO.isUsernameTaken(username) > 0) {
            return AuthResult.Error("A user with this username already exists")
        }

        if (userDAO.isEmailTaken(email) > 0) {
            return AuthResult.Error("A user with this email already exists")
        }

        // Регистрация
        return try {
            val user = User(username = username, email = email, password = password)
            userDAO.registerUser(user)
            sessionManager.saveUserSession(user.username, user.email)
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

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }
}

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
