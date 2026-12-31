package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.CinemaAvatar
import com.example.model.Movie
import com.example.model.PaymentProvider
import com.example.ui.theme.AirtelRed
import com.example.ui.theme.AirtelWhite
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
import com.example.ui.theme.MtnNavy
import com.example.ui.theme.MtnYellow
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MoviePosterArt(
    movie: Movie,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (movie.posterUrl.isNotBlank()) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = "${movie.title} poster",
                contentScale = ContentScale.Crop,
                placeholder = movie.posterRes?.let { painterResource(id = it) },
                error = movie.posterRes?.let { painterResource(id = it) },
                modifier = Modifier.fillMaxSize()
            )
        } else if (movie.posterRes != null) {
            Image(
                painter = painterResource(id = movie.posterRes!!),
                contentDescription = "${movie.title} poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val start = Color(movie.fallbackStyle.gradientStart)
            val end = Color(movie.fallbackStyle.gradientEnd)
            val accent = Color(movie.fallbackStyle.accent)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(start, end),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.48f), Color.Transparent),
                        center = Offset(size.width * 0.65f, size.height * 0.34f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.65f, size.height * 0.34f)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.25f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.32f, size.height * 0.56f)
                )
                // Film strip sprocket accents along left edge
                val step = size.height / 8f
                for (i in 0..7) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.14f),
                        topLeft = Offset(10f, i * step + 8f),
                        size = androidx.compose.ui.geometry.Size(12f, step * 0.45f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = movie.genre.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            CinemaObsidian.copy(alpha = 0.85f)
                        )
                    )
                )
        )
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    isOwned: Boolean,
    isWatchlisted: Boolean,
    onClick: () -> Unit,
    onToggleWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedPrice = remember(movie.priceUgx) {
        "UGX ${NumberFormat.getNumberInstance(Locale.US).format(movie.priceUgx)}"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CinemaSurfaceElevated,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = if (isOwned) CinemaSuccess.copy(alpha = 0.45f) else CinemaOutline,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("movie_card_${movie.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.74f)
            ) {
                MoviePosterArt(
                    movie = movie,
                    modifier = Modifier.fillMaxSize()
                )

                // Top row: Price / Owned pill + Watchlist icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = if (isOwned) CinemaSuccess else CinemaGold,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isOwned) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = if (isOwned) Color.White else CinemaOnGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isOwned) "OWNED" else formattedPrice,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isOwned) Color.White else CinemaOnGold
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleWatchlist,
                        modifier = Modifier
                            .size(36.dp)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(CinemaObsidian.copy(alpha = 0.65f))
                            .testTag("watchlist_btn_${movie.id}")
                    ) {
                        Icon(
                            imageVector = if (isWatchlisted) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isWatchlisted) "Remove ${movie.title} from watchlist" else "Save ${movie.title} to watchlist",
                            tint = if (isWatchlisted) CinemaGold else CinemaTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom poster metadata
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CinemaObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = movie.genre,
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaTextPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = movie.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CinemaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${movie.releaseYear} • ${movie.durationMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isOwned) "Unlocked" else formattedPrice,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isOwned) CinemaSuccess else CinemaGold
                    )
                }
            }
        }
    }
}

@Composable
fun MovieGrid(
    movies: List<Movie>,
    ownedMovieIds: Set<String>,
    watchlistIds: Set<String>,
    onMovieClick: (Movie) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isLoading && movies.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CinemaSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = CinemaGold,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = "Loading movies from Benks cloud...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextSecondary
                    )
                }
            }
        } else if (errorMessage != null && movies.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFCA5A5),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else if (movies.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CinemaSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalMovies,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "No movies in this category",
                        style = MaterialTheme.typography.titleMedium,
                        color = CinemaTextPrimary
                    )
                    Text(
                        text = "Try selecting another genre to explore Benks Cinema.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextSecondary
                    )
                }
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("movie_grid")
            ) {
                val columns = when {
                    maxWidth >= 900.dp -> 4
                    maxWidth >= 600.dp -> 3
                    else -> 2
                }
                val rows = movies.chunked(columns)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowMovies ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowMovies.forEach { movie ->
                                MovieCard(
                                    movie = movie,
                                    isOwned = movie.id in ownedMovieIds,
                                    isWatchlisted = movie.id in watchlistIds,
                                    onClick = { onMovieClick(movie) },
                                    onToggleWatchlist = { onToggleWatchlist(movie.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowMovies.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderBadge(
    provider: PaymentProvider,
    modifier: Modifier = Modifier
) {
    val bg = if (provider == PaymentProvider.MTN_MOMO) MtnYellow else AirtelRed
    val fg = if (provider == PaymentProvider.MTN_MOMO) MtnNavy else AirtelWhite
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = provider.shortName,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AvatarBadge(
    avatar: CinemaAvatar,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val (bgColor, iconTint, icon) = when (avatar) {
        CinemaAvatar.GOLD_REEL -> Triple(CinemaGold.copy(alpha = 0.2f), CinemaGold, Icons.Default.LocalMovies)
        CinemaAvatar.CRIMSON_TICKET -> Triple(CinemaCrimson.copy(alpha = 0.22f), CinemaCrimson, Icons.Default.ConfirmationNumber)
        CinemaAvatar.STAR_DIRECTOR -> Triple(Color(0xFF06B6D4).copy(alpha = 0.2f), Color(0xFF22D3EE), Icons.Default.Star)
        CinemaAvatar.PROJECTOR_PRO -> Triple(Color(0xFFA855F7).copy(alpha = 0.22f), Color(0xFFC084FC), Icons.Default.Videocam)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, iconTint.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = avatar.label,
            tint = iconTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}
