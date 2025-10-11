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

