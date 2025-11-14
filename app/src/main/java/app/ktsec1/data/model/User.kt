package app.ktsec1.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val username: String,
    val password: String,
    val email: String,
    val profileImageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
