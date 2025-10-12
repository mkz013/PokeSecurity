package app.ktsec1.data.source

import app.ktsec1.network.PokemonDetailResponse
import app.ktsec1.network.PokemonListResponse
import app.ktsec1.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RemoteProductDataSource {

    private val pokemonApiService = RetrofitInstance.api


    suspend fun GetPokeDetails(id: Int): PokemonDetailResponse =
        pokemonApiService.getPokemonDetail(id)
    suspend fun getPokemonList(): Result<PokemonListResponse> = withContext(Dispatchers.IO) {
        try {
            val response = pokemonApiService.getPokemonList()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}

