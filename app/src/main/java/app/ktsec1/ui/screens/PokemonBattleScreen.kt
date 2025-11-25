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
            // Both pokemons selected — show either the pre-battle two cards and start button,
            // or, after the battle finished, show Winner and the winner's card.
            Column(modifier = Modifier.fillMaxWidth()) {

                if (battleResult == null && !isBattling) {
                    // pre-battle: display both cards side-by-side
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            // add horizontal padding so cards sit further from the screen edges
                            .padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                        // center the two cards and keep a small gap between them
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PokemonCard(pokemon = playerPokemon!!, label = "Player")

                        // spacer between cards: twice the 12.dp vertical spacer used elsewhere
                        Spacer(modifier = Modifier.width(48.dp))

                        PokemonCard(pokemon = opponentPokemon!!, label = "Opponent")
                    }

                    // Start button (still pre-battle)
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
                    // show a centered loading indicator while battling
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    // battle finished: battleResult != null and not isBattling
                    // Parse battleResult to determine the winner (Player/Opponent/Draw)
                    val winnerType = when {
                        battleResult?.startsWith("Player") == true -> "player"
                        battleResult?.startsWith("Opponent") == true -> "opponent"
                        battleResult?.startsWith("Draw") == true -> "draw"
                        else -> "unknown"
                    }

                    when (winnerType) {
                        "player" -> {
                            Text(
                                text = "Winner",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // show only the player's card (centered)
                            WinnerPokemonCard(pokemon = playerPokemon!!, modifier = Modifier.align(Alignment.CenterHorizontally))
                        }

                        "opponent" -> {
                            Text(
                                text = "Winner",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // show only the opponent's card (centered)
                            WinnerPokemonCard(pokemon = opponentPokemon!!, modifier = Modifier.align(Alignment.CenterHorizontally))
                        }

                        "draw" -> {
                            Text(
                                text = "Draw",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WinnerPokemonCard(pokemon = playerPokemon!!)
                                Spacer(modifier = Modifier.width(24.dp))
                                WinnerPokemonCard(pokemon = opponentPokemon!!)
                            }
                        }

                        else -> {
                            // unknown case: show a Winner header but do not display the raw battleResult text
                            Text(
                                text = "Winner",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons below the winner display: choose again and exit
                    Button(
                        onClick = {
                            // Reset selections and clear ViewModel result
                            // Clear local selections so user can choose new pokemons
                            // and clear ViewModel result too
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

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            // Clear battle results and exit to the main menu
                            productViewModel.clearBattleResult()
                            // clear local selections as well
                            playerPokemon = null
                            opponentPokemon = null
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

@Composable
fun WinnerPokemonCard(pokemon: Product, modifier: Modifier = Modifier) {
    // Similar to PokemonCard but without the label at the top
    Card(
        modifier = modifier.size(width = 170.dp, height = 240.dp),
        elevation = CardDefaults.cardElevation(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))

            Crossfade(targetState = pokemon.imageUrl) { imageUrl ->
                Image(
                    painter = rememberAsyncImagePainter(imageUrl),
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(150.dp),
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
