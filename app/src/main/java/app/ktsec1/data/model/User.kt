package app.ktsec1.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val username: String,
    val password: String, // В реальном приложении пароль должен быть хеширован
    val email: String,
    val profileImageUri: String? = null, // URI фото профиля
    val createdAt: Long = System.currentTimeMillis()
)
