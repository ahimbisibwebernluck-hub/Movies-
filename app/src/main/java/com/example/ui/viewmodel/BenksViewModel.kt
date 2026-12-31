package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BenksRepository
import com.example.data.MovieRepository
import com.example.model.Movie
import com.example.model.MovieCatalog
import com.example.model.MoviePurchase
import com.example.model.PaymentProvider
import com.example.model.PhoneValidationResult
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.validateUgandanPhone
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CheckoutState {
    data object Idle : CheckoutState
    data class ConfirmingUssd(
        val movie: Movie,
        val provider: PaymentProvider,
        val phoneNumber: String
    ) : CheckoutState
    data class Processing(
        val movie: Movie,
        val provider: PaymentProvider,
        val phoneNumber: String
    ) : CheckoutState
    data class Success(val purchase: MoviePurchase) : CheckoutState
    data class Error(val message: String) : CheckoutState
}

class BenksViewModel(
    private val repository: BenksRepository,
    private val movieRepository: MovieRepository,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String
) : ViewModel() {

    val moviesState: StateFlow<UiState<List<Movie>>> = movieRepository.observePublishedMovies()
        .map<List<Movie>, UiState<List<Movie>>> { list ->
            UiState.Success(list.ifEmpty { MovieCatalog.movies })
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing movies catalog", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load movies"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val allMovies: StateFlow<List<Movie>> = moviesState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data
                else -> MovieCatalog.movies
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MovieCatalog.movies
        )

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val purchasesState: StateFlow<UiState<List<MoviePurchase>>> = repository.observePurchases(currentUserId)
        .map<List<MoviePurchase>, UiState<List<MoviePurchase>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing purchases", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load purchased movies"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedGenre = MutableStateFlow("All")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _recentSearches = MutableStateFlow(listOf("Kampala", "Thriller", "Nile", "Comedy"))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    val catalogMovies: StateFlow<List<Movie>> = combine(allMovies, _selectedGenre) { movies, genre ->
        if (genre == "All") movies
        else movies.filter { it.genre.equals(genre, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MovieCatalog.movies
    )

    val searchResults: StateFlow<List<Movie>> = combine(allMovies, _searchQuery) { movies, query ->
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) {
            movies
        } else {
            movies.filter { movie ->
                movie.title.lowercase().contains(trimmed) ||
                    movie.genre.lowercase().contains(trimmed) ||
                    movie.director.lowercase().contains(trimmed) ||
                    movie.description.lowercase().contains(trimmed) ||
                    movie.language.lowercase().contains(trimmed) ||
                    movie.releaseYear.toString().contains(trimmed) ||
                    movie.cast.any { it.lowercase().contains(trimmed) }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MovieCatalog.movies
    )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail
            )
            movieRepository.seedGlobalCatalogIfEmpty()
        }
    }

    fun findMovie(movieId: String): Movie? {
        return allMovies.value.firstOrNull { it.id == movieId }
            ?: MovieCatalog.findById(movieId)
    }

    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitSearchTerm(term: String) {
        val clean = term.trim()
        if (clean.length >= 2) {
            _recentSearches.value = (listOf(clean) + _recentSearches.value.filterNot {
                it.equals(clean, ignoreCase = true)
            }).take(6)
        }
        _searchQuery.value = clean
    }

    fun clearSearchQuery() {
        _searchQuery.value = ""
    }

    fun toggleWatchlist(movieId: String) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val currentWatchlist = currentProfile?.watchlistIds ?: emptyList()
        viewModelScope.launch {
            val result = repository.toggleWatchlist(currentUserId, movieId, currentWatchlist)
            if (result.isFailure) {
                _statusBanner.value = result.exceptionOrNull()?.localizedMessage ?: "Couldn't update watchlist."
            }
        }
    }

    fun initiateMobileMoneyPayment(
        movie: Movie,
        provider: PaymentProvider,
        rawPhone: String
    ) {
        when (val validation = validateUgandanPhone(rawPhone, provider)) {
            is PhoneValidationResult.Invalid -> {
                _checkoutState.value = CheckoutState.Error(validation.reason)
            }
            is PhoneValidationResult.Valid -> {
                _checkoutState.value = CheckoutState.ConfirmingUssd(
                    movie = movie,
                    provider = provider,
                    phoneNumber = validation.normalizedNumber
                )
            }
        }
    }

    fun confirmAndPayMobileMoney() {
        val current = _checkoutState.value as? CheckoutState.ConfirmingUssd ?: return
        _checkoutState.value = CheckoutState.Processing(
            movie = current.movie,
            provider = current.provider,
            phoneNumber = current.phoneNumber
        )
        viewModelScope.launch {
            delay(1100L)
            val result = repository.purchaseMovie(
                userId = currentUserId,
                movie = current.movie,
                provider = current.provider,
                normalizedPhone = current.phoneNumber
            )
            _checkoutState.value = result.fold(
                onSuccess = { purchase -> CheckoutState.Success(purchase) },
                onFailure = { error ->
                    CheckoutState.Error(error.localizedMessage ?: "Payment failed. Please try again.")
                }
            )
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = CheckoutState.Idle
    }

    fun saveProfile(
        displayName: String,
        phoneNumber: String,
        preferredProvider: PaymentProvider,
        favoriteGenre: String,
        avatarId: String,
        bio: String
    ) {
        val cleanName = displayName.trim()
        if (cleanName.isEmpty()) {
            _statusBanner.value = "Display name cannot be empty."
            return
        }
        val cleanPhone = phoneNumber.trim()
        if (cleanPhone.isNotEmpty()) {
            val phoneCheck = validateUgandanPhone(cleanPhone, preferredProvider)
            if (phoneCheck is PhoneValidationResult.Invalid) {
                _statusBanner.value = phoneCheck.reason
                return
            }
        }

        _isSavingProfile.value = true
        viewModelScope.launch {
            val normalizedPhone = if (cleanPhone.isEmpty()) {
                ""
            } else {
                (validateUgandanPhone(cleanPhone, preferredProvider) as? PhoneValidationResult.Valid)
                    ?.normalizedNumber ?: cleanPhone
            }
            val result = repository.updateUserProfile(
                userId = currentUserId,
                displayName = cleanName,
                phoneNumber = normalizedPhone,
                preferredProvider = preferredProvider,
                favoriteGenre = favoriteGenre,
                avatarId = avatarId,
                bio = bio
            )
            _isSavingProfile.value = false
            _statusBanner.value = if (result.isSuccess) {
                "Profile saved to Benks cloud."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to update profile."
            }
        }
    }

    fun consumeStatusBanner() {
        _statusBanner.value = null
    }

    private companion object {
        const val TAG = "BenksVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
