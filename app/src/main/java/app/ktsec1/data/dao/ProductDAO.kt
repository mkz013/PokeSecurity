package app.ktsec1.data.dao

import androidx.room.*
import app.ktsec1.data.model.Product

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    suspend fun getAll(): List<Product>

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