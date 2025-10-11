package app.ktsec1.data.source

import app.ktsec1.network.RetrofitInstance

class RemoteProductDataSource {

    private val pokemonApiService = RetrofitInstance.api

    suspend fun getPokemonList() = pokemonApiService.getPokemonList()
}
