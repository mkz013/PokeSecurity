package app.ktsec1

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import app.ktsec1.data.AppDb
import app.ktsec1.data.repository.ProductRepository
import app.ktsec1.data.source.LocalProductDataSource
import app.ktsec1.data.source.RemoteProductDataSource
import app.ktsec1.ui.screens.ProductScreen
import app.ktsec1.ui.screens.ProductViewModel
import app.ktsec1.ui.theme.KtSec1Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: ProductRepository

    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDb.getDatabase(this)
        val localDataSource = LocalProductDataSource(database.productDao())
        val remoteDataSource = RemoteProductDataSource()
        repository = ProductRepository(localDataSource, remoteDataSource)

        setContent {
            KtSec1Theme {
                ProductScreen(viewModel = viewModel)
            }
        }

        lifecycleScope.launch {
            Log.d("PokemonApp", "Triggering data refresh...")
            repository.refreshProducts()
        }
    }
}

class ProductViewModelFactory(val repository: ProductRepository) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
