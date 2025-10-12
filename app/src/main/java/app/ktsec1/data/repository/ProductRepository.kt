package app.ktsec1.data.repository

import android.util.Log
import app.ktsec1.data.model.Product
import app.ktsec1.data.source.LocalProductDataSource
import app.ktsec1.data.source.RemoteProductDataSource
import app.ktsec1.network.PokemonDetailResponse
import app.ktsec1.network.PokemonListItem
import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val localDataSource: LocalProductDataSource,
    private val remoteDataSource: RemoteProductDataSource
) {

    suspend fun getPokemonDetail(id: Int): PokemonDetailResponse {
        return remoteDataSource.GetPokeDetails(id)
    }

    fun getAllProducts(): Flow<List<Product>> = localDataSource.getAllProducts()

    suspend fun getProductById(id: Int): Product? =
        localDataSource.getProductById(id)

    suspend fun insertProduct(product: Product) =
        localDataSource.insertProduct(product)

    suspend fun updateProduct(product: Product) =
        localDataSource.updateProduct(product)

    suspend fun insertAllProducts(products: List<Product>) =
        localDataSource.insertAllProducts(products)

    suspend fun deleteProduct(product: Product) =
        localDataSource.deleteProduct(product)

    suspend fun refreshProducts() {
        remoteDataSource.getPokemonList()
            .onSuccess { response ->
                val remoteProducts = response.results.map { apiProduct ->
                    apiProduct.toProduct(
                        price = (1..100).random().toDouble(),
                        description = "Description for ${apiProduct.name}"
                    )
                }
                localDataSource.insertAllProducts(remoteProducts)
            }
            .onFailure {
                // Handle the failure, e.g., log the error
                Log.e("ProductRepository", "Failed to refresh products", it)
            }
    }
}




fun PokemonListItem.toProduct(
    price: Double = 0.0,
    description: String = ""
): Product {
    // Extract the ID from the URL to construct the image URL
    val id = url.trimEnd('/').split("/").last().toIntOrNull() ?: 0
    val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
    return Product(
        id = id,
        name = name,
        price = price,
        description = description,
        imageUrl = imageUrl,
    )
}
