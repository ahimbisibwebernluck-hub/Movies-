package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.CinemaAvatar
import com.example.model.MOVIE_PRICE_UGX
import com.example.model.MovieCatalog
import com.example.model.MoviePurchase
import com.example.model.PaymentProvider
import com.example.model.UserProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.theme.AirtelRed
import com.example.ui.theme.AirtelWhite
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.MtnNavy
import com.example.ui.theme.MtnYellow
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    purchases: List<MoviePurchase>,
    fallbackEmail: String,
    fallbackName: String,
    isSaving: Boolean,
    onSaveProfile: (
        displayName: String,
        phoneNumber: String,
        preferredProvider: PaymentProvider,
        favoriteGenre: String,
        avatarId: String,
        bio: String
    ) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var displayName by remember(userProfile?.displayName) {
        mutableStateOf(userProfile?.displayName?.ifBlank { fallbackName } ?: fallbackName)
    }
    var phoneNumber by remember(userProfile?.phoneNumber) {
        mutableStateOf(userProfile?.phoneNumber ?: "")
    }
    var preferredProvider by remember(userProfile?.preferredProvider) {
        mutableStateOf(PaymentProvider.safeFromName(userProfile?.preferredProvider))
    }
    var favoriteGenre by remember(userProfile?.favoriteGenre) {
        mutableStateOf(userProfile?.favoriteGenre?.ifBlank { "Action" } ?: "Action")
    }
    var selectedAvatarId by remember(userProfile?.avatarId) {
        mutableStateOf(userProfile?.avatarId?.ifBlank { CinemaAvatar.GOLD_REEL.id } ?: CinemaAvatar.GOLD_REEL.id)
    }
    var bio by remember(userProfile?.bio) {
        mutableStateOf(userProfile?.bio ?: "")
    }

    LaunchedEffect(userProfile) {
        if (userProfile != null) {
            if (userProfile.displayName.isNotBlank()) displayName = userProfile.displayName
            phoneNumber = userProfile.phoneNumber
            preferredProvider = PaymentProvider.safeFromName(userProfile.preferredProvider)
            favoriteGenre = userProfile.favoriteGenre.ifBlank { "Action" }
            selectedAvatarId = userProfile.avatarId.ifBlank { CinemaAvatar.GOLD_REEL.id }
            bio = userProfile.bio
        }
    }

    val totalSpentUgx = purchases.size * MOVIE_PRICE_UGX
    val formattedSpend = remember(totalSpentUgx) {
        NumberFormat.getNumberInstance(Locale.US).format(totalSpentUgx)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Text(
                    text = "Profile & Wallet",
                    style = MaterialTheme.typography.headlineLarge,
                    color = CinemaTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Manage your Benks cinema profile and Mobile Money number",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinemaTextSecondary
                )
            }
        }

        // Identity + Stats Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CinemaSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AvatarBadge(
                            avatar = CinemaAvatar.fromId(selectedAvatarId),
                            size = 64.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName.ifBlank { "Benks Member" },
                                style = MaterialTheme.typography.titleLarge,
                                color = CinemaTextPrimary
                            )
                            Text(
                                text = userProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatTile(
                            label = "Owned",
                            value = "${purchases.size}",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            label = "Spent (UGX)",
                            value = formattedSpend,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            label = "Watchlist",
                            value = "${userProfile?.watchlistIds?.size ?: 0}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Avatar Emblem Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Cinema Badge",
                    style = MaterialTheme.typography.titleMedium,
                    color = CinemaTextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CinemaAvatar.entries.forEach { avatar ->
                        val isSelected = avatar.id == selectedAvatarId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) CinemaGold.copy(alpha = 0.14f) else CinemaSurface,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) CinemaGold else CinemaOutline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedAvatarId = avatar.id }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AvatarBadge(avatar = avatar, size = 38.dp)
                                Text(
                                    text = avatar.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) CinemaGold else CinemaTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Editable Profile & Mobile Money Preferences
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CinemaSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Personal Details & Mobile Money",
                        style = MaterialTheme.typography.titleMedium,
                        color = CinemaTextPrimary
                    )

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { if (it.length <= 60) displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = profileFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Text(
                        text = "Preferred Payment Network",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaTextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProviderChoiceCard(
                            provider = PaymentProvider.MTN_MOMO,
                            selected = preferredProvider == PaymentProvider.MTN_MOMO,
                            onClick = { preferredProvider = PaymentProvider.MTN_MOMO },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_provider_mtn")
                        )
                        ProviderChoiceCard(
                            provider = PaymentProvider.AIRTEL_MONEY,
                            selected = preferredProvider == PaymentProvider.AIRTEL_MONEY,
                            onClick = { preferredProvider = PaymentProvider.AIRTEL_MONEY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_provider_airtel")
                        )
                    }

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { if (it.length <= 20) phoneNumber = it },
                        label = { Text("${preferredProvider.shortName} Phone Number") },
                        placeholder = { Text("e.g. 0772123456 or 0752123456") },
                        supportingText = {
                            Text(
                                text = "Accepted ${preferredProvider.shortName} prefixes: ${preferredProvider.prefixHint}",
                                color = CinemaTextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = CinemaGold
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        colors = profileFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_phone_input")
                    )

                    Text(
                        text = "Favorite Genre",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaTextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MovieCatalog.genres.filter { it != "All" }) { genre ->
                            val selected = genre == favoriteGenre
                            FilterChip(
                                selected = selected,
                                onClick = { favoriteGenre = genre },
                                label = { Text(genre) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CinemaGold,
                                    selectedLabelColor = CinemaOnGold,
                                    containerColor = CinemaSurfaceElevated,
                                    labelColor = CinemaTextSecondary
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 200) bio = it },
                        label = { Text("Cinema Bio") },
                        placeholder = { Text("Tell us your favorite kind of film...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = profileFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bio_input")
                    )

                    Button(
                        onClick = {
                            onSaveProfile(
                                displayName,
                                phoneNumber,
                                preferredProvider,
                                favoriteGenre,
                                selectedAvatarId,
                                bio
                            )
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = CinemaOnGold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_profile_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CinemaOnGold,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving Profile...", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Profile", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Sign Out Action
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFFCA5A5)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out of Benks",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaSurface,
        modifier = modifier.border(1.dp, CinemaOutline, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = CinemaGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CinemaTextSecondary
            )
        }
    }
}

@Composable
fun ProviderChoiceCard(
    provider: PaymentProvider,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentBg = if (provider == PaymentProvider.MTN_MOMO) MtnYellow else AirtelRed
    val accentFg = if (provider == PaymentProvider.MTN_MOMO) MtnNavy else AirtelWhite

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentBg else CinemaSurfaceElevated,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentBg else CinemaOutline,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = accentFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = provider.shortName,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accentFg else CinemaTextPrimary
            )
        }
    }
}

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CinemaGold,
    unfocusedBorderColor = CinemaOutline,
    focusedContainerColor = CinemaSurfaceElevated,
    unfocusedContainerColor = CinemaSurfaceElevated,
    focusedTextColor = CinemaTextPrimary,
    unfocusedTextColor = CinemaTextPrimary,
    focusedLabelColor = CinemaGold,
    unfocusedLabelColor = CinemaTextSecondary
)
