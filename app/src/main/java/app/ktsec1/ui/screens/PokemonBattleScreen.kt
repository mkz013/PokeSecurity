package app.ktsec1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.ktsec1.data.model.Product
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonBattleScreen(
    pokemons: List<Product>
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Select Pokémon!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        PokemonSelectionMenu(pokemons = pokemons)
    }
}

@Composable
fun PokemonSelectionMenu(
    pokemons: List<Product>,
) {
    var playerPokemon by remember { mutableStateOf<Product?>(null) }
    var opponentPokemon by remember { mutableStateOf<Product?>(null) }


    when {
        playerPokemon == null -> {
            Text("Select your Pokémon", style = MaterialTheme.typography.headlineSmall)
            PokemonList(
                pokemons = pokemons,
                onPokemonClick = { selected ->
                    playerPokemon = selected
                }
            )
        }

        opponentPokemon == null -> {
            Text("Select opponent's Pokémon", style = MaterialTheme.typography.headlineSmall)
            PokemonList(
                pokemons = pokemons.filter { it != playerPokemon },
                onPokemonClick = { selected ->
                    opponentPokemon = selected
                }
            )
        }
    }
}

@Composable
fun PokemonList(
    pokemons: List<Product>,
    onPokemonClick: (Product) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(pokemons) { pokemon ->
            ProductItem(product = pokemon, onClick = { onPokemonClick(pokemon) })
        }
    }
}
