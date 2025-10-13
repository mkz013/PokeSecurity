package app.ktsec1.data.dao

import androidx.room.*
import app.ktsec1.data.model.User

@Dao
interface UserDAO {
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: User)

    @Query("SELECT COUNT(*) FROM users WHERE username = :username")
    suspend fun isUsernameTaken(username: String): Int

    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    suspend fun isEmailTaken(email: String): Int

    @Query("UPDATE users SET username = :newUsername WHERE username = :currentUsername")
    suspend fun updateUsername(currentUsername: String, newUsername: String)

    @Query("UPDATE users SET password = :newPassword WHERE username = :username")
    suspend fun updatePassword(username: String, newPassword: String)

    @Query("UPDATE users SET profileImageUri = :imageUri WHERE username = :username")
    suspend fun updateProfileImage(username: String, imageUri: String?)

    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUser(username: String): User?
}
