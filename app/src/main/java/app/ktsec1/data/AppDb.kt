package app.ktsec1.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import app.ktsec1.data.dao.ProductDAO
import app.ktsec1.data.dao.UserDAO
import app.ktsec1.data.model.Product
import app.ktsec1.data.model.User

@Database(entities = [Product::class, User::class], version = 3, exportSchema = false)
abstract class AppDb : RoomDatabase() {

    abstract fun productDao(): ProductDAO
    abstract fun userDao(): UserDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDb? = null

        fun getDatabase(context: Context): AppDb {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDb::class.java,
                    "product_database"
                )
                .fallbackToDestructiveMigration() // Для демо приложения
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
