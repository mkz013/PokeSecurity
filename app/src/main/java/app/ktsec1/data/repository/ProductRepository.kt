package app.ktsec1.data.repository

import android.util.Log
import app.ktsec1.data.model.Product
import app.ktsec1.data.source.LocalProductDataSource
import app.ktsec1.data.source.RemoteProductDataSource
import app.ktsec1.network.PokemonDetailResponse
import app.ktsec1.network.PokemonListItem
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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

    // New: determine a winner by fetching detailed stats for both pokemon and comparing them
    // The scoring here sums all base stats and adds baseExperience (if present) as a simple metric.
    suspend fun determineBattleWinner(playerId: Int, opponentId: Int): String {
        val p1: PokemonDetailResponse = getPokemonDetail(playerId)
        val p2: PokemonDetailResponse = getPokemonDetail(opponentId)

        fun score(detail: PokemonDetailResponse): Int {
            val statsSum = detail.stats.sumOf { it.baseStat }
            val baseExp = detail.baseExperience ?: 0
            return statsSum + baseExp
        }

        val s1 = score(p1)
        val s2 = score(p2)

        return when {
            s1 > s2 -> "Player (${p1.name.replaceFirstChar { it.uppercase() }}) wins ($s1 vs $s2)"
            s2 > s1 -> "Opponent (${p2.name.replaceFirstChar { it.uppercase() }}) wins ($s2 vs $s1)"
            else -> "Draw (${p1.name.replaceFirstChar { it.uppercase() }} vs ${p2.name.replaceFirstChar { it.uppercase() }}) ($s1 vs $s2)"
        }
    }

    // Example: suspend function that fetches two Pokemon in parallel
    suspend fun fetchTwoPokemonParallel(id1: Int, id2: Int): Pair<PokemonDetailResponse, PokemonDetailResponse> {
        return coroutineScope {  // Creates a scope for parallel execution
            // async starts each operation without waiting
            val pokemon1 = async { getPokemonDetail(id1) }
            val pokemon2 = async { getPokemonDetail(id2) }

            // await waits for both results - this is a suspension point
            Pair(pokemon1.await(), pokemon2.await())
        }
    }

    // Example: sequential vs parallel execution difference
    suspend fun compareFetchingApproaches(id1: Int, id2: Int) {
        // Sequential approach - one after another
        val startSequential = System.currentTimeMillis()
        val pokemon1 = getPokemonDetail(id1)  // Suspends here
        val pokemon2 = getPokemonDetail(id2)  // Suspends here
        val timeSequential = System.currentTimeMillis() - startSequential

        // Parallel approach - both at same time
        val startParallel = System.currentTimeMillis()
        val (parallelPokemon1, parallelPokemon2) = fetchTwoPokemonParallel(id1, id2)  // Suspends once for both
        val timeParallel = System.currentTimeMillis() - startParallel

        Log.d("Pokemon", "Sequential fetch took: $timeSequential ms")
        Log.d("Pokemon", "Parallel fetch took: $timeParallel ms")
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
