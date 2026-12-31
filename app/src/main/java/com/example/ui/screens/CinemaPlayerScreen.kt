package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Movie
import com.example.ui.components.MoviePosterArt
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSuccess
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import kotlinx.coroutines.delay

@Composable
fun CinemaPlayerScreen(
    movie: Movie,
    isOwned: Boolean,
    onBack: () -> Unit,
    onUnlockFullMovie: () -> Unit
) {
    BackHandler(onBack = onBack)

    val totalSeconds = remember(movie, isOwned) {
        if (isOwned) movie.durationMinutes * 60f else 15f
    }
    var currentSeconds by remember { mutableFloatStateOf(0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var isHd by remember { mutableStateOf(true) }
    var captionsEnabled by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying, totalSeconds) {
        while (isPlaying && currentSeconds < totalSeconds) {
            delay(1000L)
            currentSeconds = (currentSeconds + 1f).coerceAtMost(totalSeconds)
            if (currentSeconds >= totalSeconds) {
                isPlaying = false
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "cinema_glow")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Screening Room Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("player_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Exit Cinema Player",
                        tint = CinemaTextPrimary
                    )
                }
                Column {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = CinemaTextPrimary
                    )
                    Text(
                        text = if (isOwned) "BENKS Screening Room • Full Movie" else "15s Preview Mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwned) CinemaSuccess else CinemaGold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = { isHd = !isHd }) {
                    Icon(
                        imageVector = Icons.Default.HighQuality,
                        contentDescription = "Toggle HD quality",
                        tint = if (isHd) CinemaGold else CinemaTextSecondary
                    )
                }
                IconButton(onClick = { captionsEnabled = !captionsEnabled }) {
                    Icon(
                        imageVector = Icons.Default.ClosedCaption,
                        contentDescription = "Toggle captions",
                        tint = if (captionsEnabled) CinemaGold else CinemaTextSecondary
                    )
                }
            }
        }

        // Theater Screen Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, CinemaGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
        ) {
            MoviePosterArt(
                movie = movie,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isPlaying) 0.9f else 0.55f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(
                                CinemaGold.copy(alpha = if (isPlaying) glowAlpha * 0.25f else 0f),
                                CinemaObsidian.copy(alpha = 0.5f)
                            )
                        )
                    )
            )

            Surface(
                color = CinemaObsidian.copy(alpha = 0.78f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Text(
                    text = if (isHd) "1080p HD" else "480p Saver",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinemaGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            if (captionsEnabled) {
                Surface(
                    color = CinemaObsidian.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "\"${movie.tagline}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Playback Controls & Timeline
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CinemaSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CinemaOutline, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Slider(
                    value = currentSeconds,
                    onValueChange = { currentSeconds = it },
                    valueRange = 0f..totalSeconds,
                    colors = SliderDefaults.colors(
                        thumbColor = CinemaGold,
                        activeTrackColor = CinemaGold,
                        inactiveTrackColor = CinemaSurfaceElevated
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatPlaybackTime(currentSeconds.toInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaTextSecondary
                    )
                    Text(
                        text = formatPlaybackTime(totalSeconds.toInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaTextSecondary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { currentSeconds = (currentSeconds - 10f).coerceAtLeast(0f) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay10,
                            contentDescription = "Rewind 10 seconds",
                            tint = CinemaTextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    IconButton(
                        onClick = {
                            if (currentSeconds >= totalSeconds) currentSeconds = 0f
                            isPlaying = !isPlaying
                        },
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(CinemaGold)
                            .testTag("player_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = CinemaOnGold,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    IconButton(
                        onClick = { currentSeconds = (currentSeconds + 10f).coerceAtMost(totalSeconds) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forward10,
                            contentDescription = "Forward 10 seconds",
                            tint = CinemaTextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                if (!isOwned) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onUnlockFullMovie,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = CinemaOnGold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("player_unlock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalActivity,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Unlock Full Movie • UGX 2,000",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private fun formatPlaybackTime(totalSeconds: Int): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
