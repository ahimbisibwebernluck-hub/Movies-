package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CinemaAvatar
import com.example.model.Movie
import com.example.model.MovieCatalog
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.MovieGrid
import com.example.ui.components.MoviePosterArt
import com.example.ui.theme.AirtelRed
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSuccess
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.MtnYellow

@Composable
fun HomeScreen(
    movies: List<Movie>,
    allMovies: List<Movie>,
    moviesState: UiState<List<Movie>>,
    selectedGenre: String,
    ownedMovieIds: Set<String>,
    userProfile: UserProfile?,
    onSelectGenre: (String) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onBuyOrWatchClick: (Movie) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredMovies = allMovies.filter { it.featured }.ifEmpty { allMovies.take(4) }
    val watchlistSet = userProfile?.watchlistIds?.toSet() ?: emptySet()

    Box(modifier = modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Theater Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_benks_icon),
                            contentDescription = "BENKS Logo",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "BENKS",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CinemaGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Online Cinema • UGX 2,000",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaTextSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.dp, CinemaOutline, CircleShape)
                                .clickable(onClick = onOpenSearch)
                                .testTag("home_search_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search movies",
                                    tint = CinemaTextPrimary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenProfile)
                                .testTag("header_profile_button")
                        ) {
                            AvatarBadge(
                                avatar = CinemaAvatar.fromId(userProfile?.avatarId),
                                size = 44.dp
                            )
                        }
                    }
                }
            }

            // Quick Search Pill
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CinemaSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Search movies, genres, directors...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaTextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = CinemaGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "MTN / Airtel",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Featured Premiere Spotlight Pager
            item {
                val pagerState = rememberPagerState(pageCount = { featuredMovies.size })
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp
                    ) { page ->
                        val movie = featuredMovies[page]
                        val isOwned = movie.id in ownedMovieIds
                        FeaturedHeroCard(
                            movie = movie,
                            isOwned = isOwned,
                            onCardClick = { onMovieClick(movie) },
                            onPrimaryClick = { onBuyOrWatchClick(movie) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(featuredMovies.size) { idx ->
                            val active = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (active) 22.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) CinemaGold else CinemaOutline)
                            )
                        }
                    }
                }
            }

            // Payment Strip Banner
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CinemaSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalActivity,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Any movie online for UGX 2,000",
                                style = MaterialTheme.typography.titleSmall,
                                color = CinemaTextPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MtnYellow)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(AirtelRed)
                            )
                        }
                    }
                }
            }

            // Genre Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MovieCatalog.genres) { genre ->
                        val selected = genre == selectedGenre
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGenre(genre) },
                            label = {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaGold,
                                selectedLabelColor = CinemaOnGold,
                                containerColor = CinemaSurfaceElevated,
                                labelColor = CinemaTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = CinemaOutline,
                                selectedBorderColor = CinemaGold
                            ),
                            modifier = Modifier.testTag("genre_chip_$genre")
                        )
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedGenre == "All") "Now Showing" else "$selectedGenre Movies",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CinemaTextPrimary
                    )
                    Text(
                        text = "${movies.size} films",
                        style = MaterialTheme.typography.labelMedium,
                        color = CinemaTextSecondary
                    )
                }
            }

            // Adaptive Firestore-backed MovieGrid
            item {
                MovieGrid(
                    movies = movies,
                    ownedMovieIds = ownedMovieIds,
                    watchlistIds = watchlistSet,
                    onMovieClick = onMovieClick,
                    onToggleWatchlist = onToggleWatchlist,
                    isLoading = moviesState is UiState.Loading,
                    errorMessage = (moviesState as? UiState.Error)?.message,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    movie: Movie,
    isOwned: Boolean,
    onCardClick: () -> Unit,
    onPrimaryClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CinemaSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .height(256.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, CinemaGold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .clickable(onClick = onCardClick)
            .testTag("featured_card_${movie.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MoviePosterArt(
                movie = movie,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CinemaObsidian.copy(alpha = 0.92f),
                                CinemaObsidian.copy(alpha = 0.60f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CinemaCrimson,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "NOW SHOWING",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = CinemaObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${movie.rating} • ${movie.genre}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaTextPrimary
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = CinemaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = movie.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPrimaryClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOwned) CinemaSuccess else CinemaGold,
                                contentColor = if (isOwned) Color.White else CinemaOnGold
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isOwned) "Watch Now" else "Buy • UGX 2,000",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = onCardClick,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CinemaTextPrimary.copy(alpha = 0.35f)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Details",
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
