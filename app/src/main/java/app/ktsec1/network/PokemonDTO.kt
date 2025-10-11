package app.ktsec1.network

    import app.ktsec1.data.model.Product
    import com.squareup.moshi.Json

    data class PokemonListResponse(
        @Json(name = "results") val results: List<PokemonListItem>
    )

    data class PokemonListItem(
        @Json(name = "name") val name: String,
        @Json(name = "url") val url: String
    )

    fun PokemonListItem.toProduct(): Product {
        val id = url.trimEnd('/').split("/").last().toIntOrNull() ?: 0
        val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
        return Product(
            id = id,
            name = name,
            price = (id * 10).toDouble(),
            description = "Description for $name",
            imageUrl = imageUrl
        )
    }