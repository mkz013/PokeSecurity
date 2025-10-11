package app.ktsec1.network

import app.ktsec1.network.PokemonListResponse
import retrofit2.http.GET

interface PokemonApiService {

    @GET("pokemon?limit=100")
    suspend fun getPokemonList(): PokemonListResponse
}
