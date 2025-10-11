package app.ktsec1.data.dao

import androidx.room.*
import app.ktsec1.data.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDAO {
    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Product?

    @Query("SELECT * FROM products")
    fun getAll(): Flow<List<Product>> // Changed to return Flow

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<Product>)

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%'")
    suspend fun searchByName(query: String): List<Product>

    @Query("SELECT * FROM products WHERE price BETWEEN :minPrice AND :maxPrice")
    suspend fun filterByPrice(minPrice: Double, maxPrice: Double): List<Product>
}
