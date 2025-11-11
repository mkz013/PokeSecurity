package app.ktsec1.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonBattleScreen(
    productViewModel: ProductViewModel,
    onExitToMainMenu: () -> Unit
) {
    val products by productViewModel.products.collectAsState()
    val battleResult by productViewModel.battleResult.collectAsState()
    val isBattling by productViewModel.isBattling.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        PokemonSelectionMenu(
            pokemons = products,
            productViewModel = productViewModel,
            battleResult = battleResult,
            isBattling = isBattling,
            onExitToMainMenu = onExitToMainMenu
        )
    }
}

@Composable
fun PokemonSelectionMenu(
    pokemons: List<Product>,
    productViewModel: ProductViewModel,
    battleResult: String?,
    isBattling: Boolean,
    onExitToMainMenu: () -> Unit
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

        else -> {
            // Both pokemons selected — show two cards side-by-side, then the start/result UI
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // add horizontal padding so cards sit further from the screen edges
                        .padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                    // center the two cards and keep a small gap between them
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reuse PokemonCard from ProductScreen.kt
                    PokemonCard(pokemon = playerPokemon!!, label = "Player")

                    // spacer between cards: twice the 12.dp vertical spacer used elsewhere
                    Spacer(modifier = Modifier.width(24.dp))

                    PokemonCard(pokemon = opponentPokemon!!, label = "Opponent")
                }

                // Buttons / result UI
                if (battleResult == null && !isBattling) {
                    Button(
                        onClick = {
                            // Start battle via ViewModel which will fetch details and compute winner
                            productViewModel.startBattle(playerPokemon!!.id, opponentPokemon!!.id)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)) // Green
                    ) {
                        Text(
                            text = "Start the battle",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else if (isBattling) {
                    // simple loading indicator
                    CircularProgressIndicator()
                } else {
                    Text(
                        battleResult ?: "",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row {
                        Button(
                            onClick = {
                                // Reset selections and clear ViewModel result
                                playerPokemon = null
                                opponentPokemon = null
                                productViewModel.clearBattleResult()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Choose again")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row {
                        Button(
                            onClick = {
                                // Clear battle results and exit to the main menu
                                productViewModel.clearBattleResult()
                                onExitToMainMenu()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Close and exit to the main menu")
                        }
                    }
                }
            }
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

@Composable
fun PokemonCard(pokemon: Product, label: String) {
    Card(
        modifier = Modifier.size(width = 150.dp, height = 220.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))

            Crossfade(targetState = pokemon.imageUrl) { imageUrl ->
                Image(
                    painter = rememberAsyncImagePainter(imageUrl),
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(130.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                pokemon.name.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
