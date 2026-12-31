package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.LocalMovies
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.BenksRepository
import com.example.data.MovieRepository
import com.example.model.Movie
import com.example.model.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.screens.CinemaPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MobileMoneyCheckoutSheet
import com.example.ui.screens.MovieDetailBottomSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.BenksTheme
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.viewmodel.BenksViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

const val ROUTE_HOME = "home"
const val ROUTE_SEARCH = "search"
const val ROUTE_LIBRARY = "library"
const val ROUTE_PROFILE = "profile"

data class BenksDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val benksDestinations = listOf(
    BenksDestination(ROUTE_HOME, "Theater", Icons.Filled.LocalMovies, Icons.Outlined.LocalMovies),
    BenksDestination(ROUTE_SEARCH, "Search", Icons.Filled.Search, Icons.Outlined.Search),
    BenksDestination(ROUTE_LIBRARY, "My Movies", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
    BenksDestination(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BenksTheme {
                AppNavigation()
            }
        }
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { })
    } else {
        key(user.uid) {
            BenksAuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "Benks Member",
                userEmail = user.email ?: "member@benks.ug"
            )
        }
    }
}

@Composable
private fun BenksAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BenksViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BenksViewModel(
                    repository = BenksRepository(db),
                    movieRepository = MovieRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName,
                    initialEmail = userEmail
                )
            }
        }
    )

    val allMovies by viewModel.allMovies.collectAsStateWithLifecycle()
    val moviesState by viewModel.moviesState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val purchasesState by viewModel.purchasesState.collectAsStateWithLifecycle()
    val selectedGenre by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val catalogMovies by viewModel.catalogMovies.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val checkoutState by viewModel.checkoutState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()

    val userProfile = (profileState as? UiState.Success)?.data
    val purchases = (purchasesState as? UiState.Success)?.data ?: emptyList()
    val ownedMovieIds = remember(purchases) { purchases.map { it.movieId }.toSet() }
    val watchlistIds = remember(userProfile) { userProfile?.watchlistIds?.toSet() ?: emptySet() }

    var detailMovie by remember { mutableStateOf<Movie?>(null) }
    var checkoutMovie by remember { mutableStateOf<Movie?>(null) }
    var playingMovie by remember { mutableStateOf<Movie?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val message = statusBanner
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeStatusBanner()
        }
    }

    if (playingMovie != null) {
        val activeMovie = playingMovie!!
        CinemaPlayerScreen(
            movie = activeMovie,
            isOwned = activeMovie.id in ownedMovieIds,
            onBack = { playingMovie = null },
            onUnlockFullMovie = {
                playingMovie = null
                viewModel.resetCheckoutState()
                checkoutMovie = activeMovie
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = CinemaObsidian,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = CinemaSurface,
                        contentColor = CinemaTextPrimary
                    ) {
                        benksDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CinemaOnGold,
                                    selectedTextColor = CinemaGold,
                                    indicatorColor = CinemaGold,
                                    unselectedIconColor = CinemaTextSecondary,
                                    unselectedTextColor = CinemaTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CinemaSurface,
                        contentColor = CinemaTextPrimary
                    ) {
                        benksDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CinemaOnGold,
                                    selectedTextColor = CinemaGold,
                                    indicatorColor = CinemaGold,
                                    unselectedIconColor = CinemaTextSecondary,
                                    unselectedTextColor = CinemaTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                movies = catalogMovies,
                                allMovies = allMovies,
                                moviesState = moviesState,
                                selectedGenre = selectedGenre,
                                ownedMovieIds = ownedMovieIds,
                                userProfile = userProfile,
                                onSelectGenre = viewModel::selectGenre,
                                onMovieClick = { movie -> detailMovie = movie },
                                onBuyOrWatchClick = { movie ->
                                    if (movie.id in ownedMovieIds) {
                                        playingMovie = movie
                                    } else {
                                        viewModel.resetCheckoutState()
                                        checkoutMovie = movie
                                    }
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist,
                                onOpenSearch = { navigateToTab(ROUTE_SEARCH) },
                                onOpenProfile = { navigateToTab(ROUTE_PROFILE) }
                            )
                        }

                        composable(ROUTE_SEARCH) {
                            SearchScreen(
                                query = searchQuery,
                                results = searchResults,
                                recentSearches = recentSearches,
                                ownedMovieIds = ownedMovieIds,
                                onQueryChange = viewModel::updateSearchQuery,
                                onCommitSearch = viewModel::commitSearchTerm,
                                onClearQuery = viewModel::clearSearchQuery,
                                onMovieClick = { movie -> detailMovie = movie },
                                onBuyOrWatchClick = { movie ->
                                    if (movie.id in ownedMovieIds) {
                                        playingMovie = movie
                                    } else {
                                        viewModel.resetCheckoutState()
                                        checkoutMovie = movie
                                    }
                                }
                            )
                        }

                        composable(ROUTE_LIBRARY) {
                            LibraryScreen(
                                allMovies = allMovies,
                                purchasesState = purchasesState,
                                userProfile = userProfile,
                                onWatchMovie = { movie -> playingMovie = movie },
                                onMovieClick = { movie -> detailMovie = movie },
                                onBuyMovieClick = { movie ->
                                    viewModel.resetCheckoutState()
                                    checkoutMovie = movie
                                },
                                onBrowseTheater = { navigateToTab(ROUTE_HOME) }
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                userProfile = userProfile,
                                purchases = purchases,
                                fallbackEmail = userEmail,
                                fallbackName = userDisplayName,
                                isSaving = isSavingProfile,
                                onSaveProfile = viewModel::saveProfile,
                                onSignOut = {
                                    signOut(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (detailMovie != null) {
        val activeDetail = detailMovie!!
        MovieDetailBottomSheet(
            movie = activeDetail,
            isOwned = activeDetail.id in ownedMovieIds,
            isWatchlisted = activeDetail.id in watchlistIds,
            onDismiss = { detailMovie = null },
            onBuyClick = {
                detailMovie = null
                viewModel.resetCheckoutState()
                checkoutMovie = activeDetail
            },
            onWatchClick = {
                detailMovie = null
                playingMovie = activeDetail
            },
            onToggleWatchlist = { viewModel.toggleWatchlist(activeDetail.id) }
        )
    }

    if (checkoutMovie != null) {
        val activeCheckoutMovie = checkoutMovie!!
        MobileMoneyCheckoutSheet(
            movie = activeCheckoutMovie,
            userProfile = userProfile,
            checkoutState = checkoutState,
            onInitiatePayment = { provider, phone ->
                viewModel.initiateMobileMoneyPayment(activeCheckoutMovie, provider, phone)
            },
            onConfirmUssdPayment = viewModel::confirmAndPayMobileMoney,
            onDismiss = {
                checkoutMovie = null
                viewModel.resetCheckoutState()
            },
            onWatchPurchasedMovie = {
                checkoutMovie = null
                viewModel.resetCheckoutState()
                playingMovie = activeCheckoutMovie
            }
        )
    }
}
