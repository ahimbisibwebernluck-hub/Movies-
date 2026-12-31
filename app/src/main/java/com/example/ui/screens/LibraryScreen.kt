package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Movie
import com.example.model.MovieCatalog
import com.example.model.MoviePurchase
import com.example.model.PaymentProvider
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.maskPhoneNumber
import com.example.ui.components.MoviePosterArt
import com.example.ui.components.ProviderBadge
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSuccess
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LibraryScreen(
    allMovies: List<Movie>,
    purchasesState: UiState<List<MoviePurchase>>,
    userProfile: UserProfile?,
    onWatchMovie: (Movie) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onBuyMovieClick: (Movie) -> Unit,
    onBrowseTheater: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val purchases = (purchasesState as? UiState.Success)?.data ?: emptyList()
    val ownedIds = purchases.map { it.movieId }.toSet()
    val watchlistMovies = remember(userProfile, allMovies) {
        (userProfile?.watchlistIds ?: emptyList()).mapNotNull { id ->
            allMovies.firstOrNull { it.id == id } ?: MovieCatalog.findById(id)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "My Movies",
                style = MaterialTheme.typography.headlineLarge,
                color = CinemaTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your purchased UGX 2,000 tickets & saved watchlist",
                style = MaterialTheme.typography.bodyMedium,
                color = CinemaTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = CinemaGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = CinemaGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Purchased (${purchases.size})") },
                modifier = Modifier.testTag("library_tab_purchased")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Watchlist (${watchlistMovies.size})") },
                modifier = Modifier.testTag("library_tab_watchlist")
            )
        }

        when (selectedTab) {
            0 -> {
                when (purchasesState) {
                    is UiState.Loading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = CinemaGold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Syncing your movie passes...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextSecondary
                            )
                        }
                    }
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = purchasesState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (purchases.isEmpty()) {
                            EmptyLibraryState(
                                icon = Icons.Default.ConfirmationNumber,
                                title = "No movies purchased yet",
                                subtitle = "Unlock any BENKS movie online for UGX 2,000 with MTN MoMo or Airtel Money.",
                                ctaLabel = "Browse Movies",
                                onCtaClick = onBrowseTheater
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(purchases, key = { it.movieId }) { purchase ->
                                    val movie = allMovies.firstOrNull { it.id == purchase.movieId }
                                        ?: MovieCatalog.findById(purchase.movieId)
                                    PurchasedMovieCard(
                                        purchase = purchase,
                                        movie = movie,
                                        onWatchClick = {
                                            if (movie != null) onWatchMovie(movie)
                                        },
                                        onCardClick = {
                                            if (movie != null) onMovieClick(movie)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (watchlistMovies.isEmpty()) {
                    EmptyLibraryState(
                        icon = Icons.Default.Bookmark,
                        title = "Your watchlist is empty",
                        subtitle = "Tap the bookmark icon on any movie to save it for your next movie night.",
                        ctaLabel = "Discover Films",
                        onCtaClick = onBrowseTheater
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(watchlistMovies, key = { it.id }) { movie ->
                            val isOwned = movie.id in ownedIds
                            WatchlistMovieRow(
                                movie = movie,
                                isOwned = isOwned,
                                onClick = { onMovieClick(movie) },
                                onPrimaryClick = {
                                    if (isOwned) onWatchMovie(movie) else onBuyMovieClick(movie)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PurchasedMovieCard(
    purchase: MoviePurchase,
    movie: Movie?,
    onWatchClick: () -> Unit,
    onCardClick: () -> Unit
) {
    val provider = PaymentProvider.safeFromName(purchase.paymentProvider)
    val dateLabel = remember(purchase.purchasedAt) {
        val date = purchase.purchasedAt?.toDate()
        if (date != null) {
            SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(date)
        } else {
            "Just now"
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CinemaSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, CinemaSuccess.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
            .testTag("purchased_card_${purchase.movieId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (movie != null) {
                    MoviePosterArt(
                        movie = movie,
                        modifier = Modifier
                            .width(72.dp)
                            .height(102.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProviderBadge(provider = provider)
                        Text(
                            text = "UGX ${purchase.amountUgx}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = purchase.movieTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = CinemaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaTextSecondary
                    )
                    Button(
                        onClick = onWatchClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaSuccess,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Watch Movie",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = CinemaSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = CinemaTextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = purchase.transactionRef,
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaTextSecondary
                        )
                    }
                    Text(
                        text = maskPhoneNumber(purchase.phoneNumber),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchlistMovieRow(
    movie: Movie,
    isOwned: Boolean,
    onClick: () -> Unit,
    onPrimaryClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CinemaSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MoviePosterArt(
                movie = movie,
                modifier = Modifier
                    .width(66.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CinemaTextPrimary
                )
                Text(
                    text = "${movie.genre} • ${movie.durationMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinemaTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onPrimaryClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOwned) CinemaSuccess else CinemaGold,
                        contentColor = if (isOwned) Color.White else CinemaOnGold
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (isOwned) "Watch Now" else "Buy • UGX 2,000",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CinemaGold.copy(alpha = 0.7f),
            modifier = Modifier.size(58.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = CinemaTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = CinemaTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onCtaClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = CinemaGold,
                contentColor = CinemaOnGold
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalMovies,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = ctaLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}
