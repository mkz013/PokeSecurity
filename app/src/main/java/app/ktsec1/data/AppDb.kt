package app.ktsec1.data

                    import android.content.Context
                    import androidx.room.Database
                    import androidx.room.Room
                    import androidx.room.RoomDatabase
                    import app.ktsec1.data.model.Product
                    import app.ktsec1.data.model.ProductDao

@Database(entities = [Product::class], version = 1, exportSchema = false)
                    abstract class AppDb : RoomDatabase() {
                        abstract fun productDao(): ProductDao

                        companion object {
                            @Volatile
                            private var INSTANCE: AppDb? = null

                            fun getInstance(context: Context): AppDb {
                                return INSTANCE ?: synchronized(this) {
                                    val instance = Room.databaseBuilder(
                                        context.applicationContext,
                                        AppDb::class.java,
                                        "product_database"
                                    ).build()
                                    INSTANCE = instance
                                    instance
                                }
                            }
                        }
                    }