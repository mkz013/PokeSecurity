package app.ktsec1

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import app.ktsec1.data.AppDb
import app.ktsec1.data.repository.ProductRepository
import app.ktsec1.data.repository.AuthRepository
import app.ktsec1.data.session.SessionManager
import app.ktsec1.data.source.LocalProductDataSource
import app.ktsec1.data.source.RemoteProductDataSource
import app.ktsec1.ui.screens.ProductViewModel
import app.ktsec1.ui.screens.AuthNavigation
import app.ktsec1.ui.screens.MainAppWithNavigation
import app.ktsec1.ui.screens.RootBlockedScreen
import app.ktsec1.ui.viewmodel.AuthViewModel
import app.ktsec1.ui.theme.KtSec1Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var productRepository: ProductRepository
    private lateinit var authRepository: AuthRepository

    private val productViewModel: ProductViewModel by viewModels {
        ProductViewModelFactory(productRepository)
    }

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDb.getDatabase(this)
        val sessionManager = SessionManager(this)

        val localDataSource = LocalProductDataSource(database.productDao())
        val remoteDataSource = RemoteProductDataSource()
        productRepository = ProductRepository(localDataSource, remoteDataSource)
        authRepository = AuthRepository(database.userDao(), sessionManager)

        setContent {
            KtSec1Theme {
                AppNavigation(
                    authViewModel = authViewModel,
                    productViewModel = productViewModel,
                    onAppStart = {
                        lifecycleScope.launch {
                            Log.d("PokemonApp", "Triggering data refresh...")
                            productRepository.refreshProducts()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    productViewModel: ProductViewModel,
    onAppStart: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isRooted by authViewModel.isRooted.collectAsStateWithLifecycle()

    // Check root status on app start
    LaunchedEffect(Unit) {
        authViewModel.checkRoot(context)
    }

    // If device is rooted, show blocking screen regardless of login status
    if (isRooted) {
        RootBlockedScreen(
            authViewModel = authViewModel,
            onDeviceNoLongerRooted = {
                // Device is no longer rooted, continue normal flow
                // No explicit navigation needed as the state change will trigger recomposition
            }
        )
    } else if (isLoggedIn) {
        LaunchedEffect(Unit) {
            onAppStart()
        }
        MainAppWithNavigation(
            authViewModel = authViewModel,
            productViewModel = productViewModel
        )
    } else {
        AuthNavigation(
            authViewModel = authViewModel,
            onAuthSuccess = { /* Navigation handled by state */ }
        )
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

class AuthViewModelFactory(val repository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
