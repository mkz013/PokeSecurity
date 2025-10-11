package app.ktsec1.data.source

import app.ktsec1.data.model.Product
import app.ktsec1.data.dao.ProductDAO
import kotlinx.coroutines.flow.Flow

class LocalProductDataSource(private val productDao: ProductDAO) {

    fun getAllProducts(): Flow<List<Product>> = productDao.getAll()

    suspend fun getProductById(id: Int): Product? = productDao.getById(id)

    suspend fun insertProduct(product: Product) =
        productDao.insert(product)

    suspend fun updateProduct(product: Product) = productDao.update(product)

    suspend fun deleteProduct(product: Product) = productDao.delete(product)

    suspend fun insertAllProducts(products: List<Product>) = productDao.insertAll(products)
}
