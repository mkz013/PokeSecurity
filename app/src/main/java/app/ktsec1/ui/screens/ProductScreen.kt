package app.ktsec1.ui.screens

    import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.ktsec1.data.model.Product
import app.ktsec1.data.repository.ProductRepository
import app.ktsec1.network.PokemonDetailResponse
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _pokemonDetail = MutableStateFlow<PokemonDetailResponse?>(null)
    val pokemonDetail: StateFlow<PokemonDetailResponse?> = _pokemonDetail.asStateFlow()

    private val _isLoadingDetail = MutableStateFlow(false)
    val isLoadingDetail: StateFlow<Boolean> = _isLoadingDetail.asStateFlow()

    // New: battle result and loading state
    private val _battleResult = MutableStateFlow<String?>(null)
    val battleResult: StateFlow<String?> = _battleResult.asStateFlow()

    private val _isBattling = MutableStateFlow(false)
    val isBattling: StateFlow<Boolean> = _isBattling.asStateFlow()

    // Reliable winner identifier and draw flag so UI can render the winner card deterministically
    private val _battleWinnerId = MutableStateFlow<Int?>(null)
    val battleWinnerId: StateFlow<Int?> = _battleWinnerId.asStateFlow()

    private val _isDraw = MutableStateFlow(false)
    val isDraw: StateFlow<Boolean> = _isDraw.asStateFlow()

    fun fetchPokemonDetail(id: Int) {
        viewModelScope.launch {
            try {
                _isLoadingDetail.value = true
                _pokemonDetail.value = repository.getPokemonDetail(id)
            } catch (e: Exception) {
                // TODO: Implement proper e.message handling
                _pokemonDetail.value = null
            } finally {
                _isLoadingDetail.value = false
            }
        }
    }

    fun clearPokemonDetail() {
        _pokemonDetail.value = null
    }

    // Start a battle using repository's determineBattleWinner(). Updates battleResult when done.
    fun startBattle(playerId: Int, opponentId: Int) {
        viewModelScope.launch {
            try {
                _isBattling.value = true
                // Clear previous flags immediately to avoid stale UI state
                _battleWinnerId.value = null
                _isDraw.value = false

                val result = repository.determineBattleWinner(playerId, opponentId)
                _battleResult.value = result

                // Populate a typed winner id and draw flag to avoid relying on string parsing in UI
                _isDraw.value = result.contains("Draw", ignoreCase = true)
                when {
                    result.contains("Player", ignoreCase = true) && result.contains("wins", ignoreCase = true) -> {
                        _battleWinnerId.value = playerId
                    }
                    result.contains("Opponent", ignoreCase = true) && result.contains("wins", ignoreCase = true) -> {
                        _battleWinnerId.value = opponentId
                    }
                    _isDraw.value -> {
                        _battleWinnerId.value = null
                    }
                    else -> {
                        _battleWinnerId.value = null
                    }
                }

                Log.d("ProductViewModel", "startBattle: player=$playerId opponent=$opponentId result=$result winnerId=${_battleWinnerId.value} isDraw=${_isDraw.value}")
            } catch (e: Exception) {
                _battleResult.value = "Error: ${e.message}"
                _battleWinnerId.value = null
                _isDraw.value = false
            } finally {
                _isBattling.value = false
            }
        }
    }

    fun clearBattleResult() {
        _battleResult.value = null
        _isBattling.value = false
        _battleWinnerId.value = null
        _isDraw.value = false
    }
}

@Composable
fun ProductScreen(viewModel: ProductViewModel) {
    val products by viewModel.products.collectAsState()
    val pokemonDetail by viewModel.pokemonDetail.collectAsState()
    val isLoadingDetail by viewModel.isLoadingDetail.collectAsState()
    // Collect the battle states
    val battleResult by viewModel.battleResult.collectAsState()
    val isBattling by viewModel.isBattling.collectAsState()
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Pokémon Security App",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Show battle status if there's activity
        if (isBattling || battleResult != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (isBattling) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                            Text("Battle in progress...")
                        }
                    } else if (battleResult != null) {
                        Text(
                            text = battleResult!!,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { viewModel.clearBattleResult() }) {
                            Text("Clear")
                        }
                    }
                }
            }
        }

        ProductList(
            products = products,
            onProductClick = { product ->
                selectedProduct = product
                viewModel.fetchPokemonDetail(product.id)
            }
        )
    }

    selectedProduct?.let { product ->
        ProductDetailDialog(
            product = product,
            pokemonDetail = pokemonDetail,
            isLoading = isLoadingDetail,
            onDismiss = {
                selectedProduct = null
                viewModel.clearPokemonDetail()
            }
        )
    }
}

@Composable
fun ProductList(
    products: List<Product>,
    onProductClick: (Product) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(products) { product ->
            ProductItem(product = product, onClick = { onProductClick(product) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductItem(
    product: Product,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val backgroundColor by animateColorAsState(
        targetValue = if (isPressed) Color(0xFFE0F7FA) else Color.White,
        label = "CardPressAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPressed) 8.dp else 4.dp
        ),
        interactionSource = interactionSource
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = product.name.replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$${String.format("UTF-8", product.price ?: 0.0)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF388E3C)
                )
            }
        }
    }
}
