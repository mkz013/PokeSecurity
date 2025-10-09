package app.ktsec1.data.repository

import app.ktsec1.data.model.Product
import app.ktsec1.data.source.LocalProductDataSource

class ProductRepository(private val localDataSource: LocalProductDataSource) {

    suspend fun getAllProducts(): List<Product> = localDataSource.getAllProducts()

    suspend fun getProductById(id: Int): Product? = localDataSource.getProductById(id)

    suspend fun insertProduct(product: Product) = localDataSource.insertProduct(product)

    suspend fun updateProduct(product: Product) = localDataSource.updateProduct(product)

    suspend fun deleteProduct(product: Product) = localDataSource.deleteProduct(product)
}
