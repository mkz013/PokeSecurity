package app.ktsec1.data.repository

    import app.ktsec1.data.model.Product
    import app.ktsec1.data.source.LocalProductDataSource
    import app.ktsec1.data.source.RemoteProductDataSource

    class ProductRepository(
        private val localDataSource: LocalProductDataSource,
        private val remoteDataSource: RemoteProductDataSource
    ) {

        suspend fun getAllProducts(): List<Product> {
            refreshProducts()
            return localDataSource.getAllProducts()
        }

        suspend fun getProductById(id: Int): Product? = localDataSource.getProductById(id)

        suspend fun insertProduct(product: Product) = localDataSource.insertProduct(product)

        suspend fun updateProduct(product: Product) = localDataSource.updateProduct(product)

        suspend fun insertAllProducts(products: List<Product>) = localDataSource.insertAllProducts(products)

        suspend fun deleteProduct(product: Product) = localDataSource.deleteProduct(product)

        suspend fun refreshProducts() {
            val remoteProducts =
                remoteDataSource.getPokemonList().results.mapIndexed { index, apiProduct ->
                    Product(
                        id = index + 1,
                        name = apiProduct.name,
                        price = (1..100).random().toDouble(), // Random price for demo
                        description = "Description for ${apiProduct.name}",
                        imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${index + 1}.png"
                    )
                }
            localDataSource.insertAllProducts(remoteProducts)

        }
    }
