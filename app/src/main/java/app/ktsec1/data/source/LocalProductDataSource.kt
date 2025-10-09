package app.ktsec1.data.source

import app.ktsec1.data.model.Product
import app.ktsec1.data.model.ProductDao

class LocalProductDataSource(private val productDao: ProductDao) {

    suspend fun getAllProducts(): List<Product> = productDao.getAll()

    suspend fun getProductById(id: Int): Product? =
        productDao.getAll().find { it.id == id }

    suspend fun insertProduct(product: Product) =
        productDao.insert(product)

    suspend fun updateProduct(product: Product) =
        productDao.update(product)

    suspend fun deleteProduct(product: Product) =
        productDao.delete(product)
}
