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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Movie
import com.example.ui.components.MoviePosterArt
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSuccess
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary

@Composable
fun SearchScreen(
    query: String,
    results: List<Movie>,
    recentSearches: List<String>,
    ownedMovieIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onClearQuery: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onBuyOrWatchClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var ownedOnlyFilter by remember { mutableStateOf(false) }

    val displayedResults = remember(results, ownedOnlyFilter, ownedMovieIds) {
        if (ownedOnlyFilter) results.filter { it.id in ownedMovieIds } else results
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Search Benks",
                style = MaterialTheme.typography.headlineLarge,
                color = CinemaTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Find movies by title, genre, cast, director, or language",
                style = MaterialTheme.typography.bodyMedium,
                color = CinemaTextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Search Kampala, Thriller, 2026...",
                        color = CinemaTextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = CinemaGold
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = onClearQuery,
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = CinemaTextSecondary
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onCommitSearch(query)
                        focusManager.clearFocus()
                    }
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinemaGold,
                    unfocusedBorderColor = CinemaOutline,
                    focusedContainerColor = CinemaSurface,
                    unfocusedContainerColor = CinemaSurface,
                    focusedTextColor = CinemaTextPrimary,
                    unfocusedTextColor = CinemaTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Search & Owned Filter Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = ownedOnlyFilter,
                    onClick = { ownedOnlyFilter = !ownedOnlyFilter },
                    label = { Text("Owned Only") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CinemaSuccess,
                        selectedLabelColor = Color.White,
                        containerColor = CinemaSurfaceElevated,
                        labelColor = CinemaTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = ownedOnlyFilter,
                        borderColor = CinemaOutline,
                        selectedBorderColor = CinemaSuccess
                    ),
                    modifier = Modifier.testTag("search_owned_filter")
                )
            }
            items(recentSearches) { term ->
                AssistChip(
                    onClick = { onCommitSearch(term) },
                    label = { Text(term, style = MaterialTheme.typography.labelMedium) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = CinemaSurfaceElevated,
                        labelColor = CinemaTextPrimary
                    ),
                    border = AssistChipDefaults.assistChipBorder(
                        enabled = true,
                        borderColor = CinemaOutline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (query.isBlank() && !ownedOnlyFilter) "All Theater Releases" else "Search Results",
                style = MaterialTheme.typography.titleMedium,
                color = CinemaTextPrimary
            )
            Text(
                text = "${displayedResults.size} found",
                style = MaterialTheme.typography.labelMedium,
                color = CinemaGold
            )
        }

        if (displayedResults.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MovieFilter,
                    contentDescription = null,
                    tint = CinemaTextMuted,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No matching movies",
                    style = MaterialTheme.typography.titleLarge,
                    color = CinemaTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try searching another title, actor, or clear the filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinemaTextSecondary
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedResults, key = { it.id }) { movie ->
                    val isOwned = movie.id in ownedMovieIds
                    SearchMovieRow(
                        movie = movie,
                        isOwned = isOwned,
                        onClick = { onMovieClick(movie) },
                        onActionClick = { onBuyOrWatchClick(movie) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchMovieRow(
    movie: Movie,
    isOwned: Boolean,
    onClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CinemaSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("search_result_${movie.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MoviePosterArt(
                movie = movie,
                modifier = Modifier
                    .width(74.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CinemaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${movie.genre} • ${movie.releaseYear} • ${movie.durationMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaTextSecondary
                    )
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = movie.rating.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Dir. ${movie.director}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinemaTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOwned) CinemaSuccess else CinemaGold,
                        contentColor = if (isOwned) Color.White else CinemaOnGold
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isOwned) "Watch Now" else "UGX 2,000",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
