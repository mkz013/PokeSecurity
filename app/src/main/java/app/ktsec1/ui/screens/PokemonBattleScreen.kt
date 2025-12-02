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
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonBattleScreen(
    productViewModel: ProductViewModel,
    onExitToMainMenu: () -> Unit
) {
    val products by productViewModel.products.collectAsState()
    val battleResult by productViewModel.battleResult.collectAsState()
    val isBattling by productViewModel.isBattling.collectAsState()
    val battleWinnerId by productViewModel.battleWinnerId.collectAsState()
    val isDraw by productViewModel.isDraw.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        PokemonSelectionMenu(
            pokemons = products,
            productViewModel = productViewModel,
            battleResult = battleResult,
            isBattling = isBattling,
            battleWinnerId = battleWinnerId,
            isDraw = isDraw,
            onExitToMainMenu = onExitToMainMenu
        )
    }
}

@Composable
fun WinnerDetailLauncher(
    product: Product?,
    productViewModel: ProductViewModel,
    onDismiss: () -> Unit
) {
    val pokemonDetail by productViewModel.pokemonDetail.collectAsState()
    val isLoadingDetail by productViewModel.isLoadingDetail.collectAsState()

    product?.let { p ->
        ProductDetailDialog(
            product = p,
            pokemonDetail = pokemonDetail,
            isLoading = isLoadingDetail,
            onDismiss = {
                onDismiss()
                productViewModel.clearPokemonDetail()
            }
        )
    }
}

@Composable
fun PokemonSelectionMenu(
    pokemons: List<Product>,
    productViewModel: ProductViewModel,
    battleResult: String?,
    isBattling: Boolean,
    battleWinnerId: Int?,
    isDraw: Boolean,
    onExitToMainMenu: () -> Unit
) {
    var playerPokemon by remember { mutableStateOf<Product?>(null) }
    var opponentPokemon by remember { mutableStateOf<Product?>(null) }
    // local dialog selection state for showing details on battle screen
    var selectedProductDialog by remember { mutableStateOf<Product?>(null) }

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
            // Capture non-null selections into local vals to avoid repeated !! and to make
            // the UI stable across recompositions.
            val player = playerPokemon!!
            val opponent = opponentPokemon!!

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
                        PokemonCard(
                            pokemon = player,
                            label = "Player",
                            onClick = {
                                selectedProductDialog = player
                                productViewModel.fetchPokemonDetail(player.id)
                            }
                        )

                        // spacer between cards: twice the 12.dp vertical spacer used elsewhere
                        Spacer(modifier = Modifier.width(48.dp))

                        PokemonCard(
                            pokemon = opponent,
                            label = "Opponent",
                            onClick = {
                                selectedProductDialog = opponent
                                productViewModel.fetchPokemonDetail(opponent.id)
                            }
                        )
                    }

                    // Start button (still pre-battle)
                    Button(
                        onClick = {
                            // Start battle via ViewModel which will fetch details and compute winner
                            productViewModel.startBattle(player.id, opponent.id)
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

                    // First check for explicit error
                    if (battleResult?.startsWith("Error", ignoreCase = true) == true) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // battleResult is non-null here due to the previous check
                        Text(
                            text = battleResult,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Red,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Re-show both cards and allow retry
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PokemonCard(
                                pokemon = player,
                                label = "Player",
                                onClick = {
                                    selectedProductDialog = player
                                    productViewModel.fetchPokemonDetail(player.id)
                                }
                            )
                            Spacer(modifier = Modifier.width(48.dp))
                            PokemonCard(
                                pokemon = opponent,
                                label = "Opponent",
                                onClick = {
                                    selectedProductDialog = opponent
                                    productViewModel.fetchPokemonDetail(opponent.id)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                productViewModel.startBattle(player.id, opponent.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Retry")
                        }

                    } else if (isDraw) {
                        // Draw: show header and both cards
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
                            WinnerPokemonCard(pokemon = player, onClick = {
                                selectedProductDialog = player
                                productViewModel.fetchPokemonDetail(player.id)
                            })
                            Spacer(modifier = Modifier.width(24.dp))
                            WinnerPokemonCard(pokemon = opponent, onClick = {
                                selectedProductDialog = opponent
                                productViewModel.fetchPokemonDetail(opponent.id)
                            })
                        }

                    } else if (battleWinnerId == player.id) {
                        // Player won
                        Text(
                            text = "Winner",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Resolve the Product to render: prefer the pokemons list (fresh), fallback to the local selection
                        val winnerProduct: Product? = pokemons.firstOrNull { it.id == battleWinnerId } ?: player

                        if (winnerProduct != null) {
                            WinnerPokemonCard(
                                pokemon = winnerProduct,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                onClick = {
                                    selectedProductDialog = winnerProduct
                                    productViewModel.fetchPokemonDetail(winnerProduct.id)
                                }
                            )
                        } else {
                            // As a fallback, show the player's small card so UI doesn't become empty
                            PokemonCard(pokemon = player, label = "Player", onClick = {
                                selectedProductDialog = player
                                productViewModel.fetchPokemonDetail(player.id)
                            })
                        }

                    } else if (battleWinnerId == opponent.id) {
                        // Opponent won
                        Text(
                            text = "Winner",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val winnerProduct: Product? = pokemons.firstOrNull { it.id == battleWinnerId } ?: opponent

                        if (winnerProduct != null) {
                            WinnerPokemonCard(
                                pokemon = winnerProduct,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                onClick = {
                                    selectedProductDialog = winnerProduct
                                    productViewModel.fetchPokemonDetail(winnerProduct.id)
                                }
                            )
                        } else {
                            PokemonCard(pokemon = opponent, label = "Opponent", onClick = {
                                selectedProductDialog = opponent
                                productViewModel.fetchPokemonDetail(opponent.id)
                            })
                        }

                    } else {
                        // Unexpected: fallback to showing raw result so it's visible for debugging
                        Text(
                            text = "Winner",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = battleResult ?: "No result",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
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

    // Show the detail dialog when a battle card (or winner) is clicked
    selectedProductDialog?.let { product ->
        WinnerDetailLauncher(product = product, productViewModel = productViewModel) {
            selectedProductDialog = null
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
fun PokemonCard(pokemon: Product, label: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier
            .size(width = 150.dp, height = 220.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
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
fun WinnerPokemonCard(pokemon: Product, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    // Similar to PokemonCard but without the label at the top
    Card(
        modifier = modifier
            .size(width = 170.dp, height = 240.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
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
