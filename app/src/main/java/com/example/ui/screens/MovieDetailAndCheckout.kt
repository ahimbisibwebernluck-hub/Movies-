package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Movie
import com.example.model.PaymentProvider
import com.example.model.UserProfile
import com.example.ui.components.MoviePosterArt
import com.example.ui.components.ProviderBadge
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOnGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSuccess
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.viewmodel.CheckoutState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MovieDetailBottomSheet(
    movie: Movie,
    isOwned: Boolean,
    isWatchlisted: Boolean,
    onDismiss: () -> Unit,
    onBuyClick: () -> Unit,
    onWatchClick: () -> Unit,
    onToggleWatchlist: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CinemaSurface,
        contentColor = CinemaTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                MoviePosterArt(
                    movie = movie,
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, CinemaSurface)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = if (isOwned) CinemaSuccess else CinemaGold,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isOwned) "OWNED IN LIBRARY" else "ONLINE PASS • UGX 2,000",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isOwned) Color.White else CinemaOnGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = CinemaTextPrimary
                        )
                    }
                    IconButton(
                        onClick = onToggleWatchlist,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CinemaSurfaceElevated)
                            .testTag("detail_watchlist_button")
                    ) {
                        Icon(
                            imageVector = if (isWatchlisted) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Toggle Watchlist",
                            tint = if (isWatchlisted) CinemaGold else CinemaTextPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${movie.rating}/5",
                            style = MaterialTheme.typography.labelLarge,
                            color = CinemaGold
                        )
                    }
                    Text(
                        text = "${movie.releaseYear} • ${movie.durationMinutes} min • ${movie.ageRating}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextSecondary
                    )
                }

                Text(
                    text = movie.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CinemaTextPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Director: ${movie.director}  •  Language: ${movie.language}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaTextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        movie.cast.forEach { actor ->
                            Surface(
                                color = CinemaSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CinemaOutline)
                            ) {
                                Text(
                                    text = actor,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinemaTextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (isOwned) {
                    Button(
                        onClick = onWatchClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaSuccess,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("detail_watch_button")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Watch Movie Now", style = MaterialTheme.typography.titleMedium)
                    }
                } else {
                    Button(
                        onClick = onBuyClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = CinemaOnGold
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("detail_buy_button")
                    ) {
                        Icon(imageVector = Icons.Default.LocalActivity, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buy Online • UGX 2,000 (MTN / Airtel)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onWatchClick,
                        border = BorderStroke(1.dp, CinemaOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Watch Free 15s Cinema Preview",
                            style = MaterialTheme.typography.labelLarge,
                            color = CinemaTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileMoneyCheckoutSheet(
    movie: Movie,
    userProfile: UserProfile?,
    checkoutState: CheckoutState,
    onInitiatePayment: (PaymentProvider, String) -> Unit,
    onConfirmUssdPayment: () -> Unit,
    onDismiss: () -> Unit,
    onWatchPurchasedMovie: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedProvider by remember(userProfile?.preferredProvider) {
        mutableStateOf(PaymentProvider.safeFromName(userProfile?.preferredProvider))
    }
    var phoneInput by remember(userProfile?.phoneNumber) {
        mutableStateOf(userProfile?.phoneNumber ?: "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CinemaSurface,
        contentColor = CinemaTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (checkoutState) {
                is CheckoutState.ConfirmingUssd -> {
                    Surface(
                        color = CinemaSurfaceElevated,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CinemaGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProviderBadge(provider = checkoutState.provider)
                                Text(
                                    text = "Mobile Money Prompt",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CinemaTextPrimary
                                )
                            }
                            Text(
                                text = "Approve the ${checkoutState.provider.displayName} (${checkoutState.provider.ussdCode}) debit request:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextSecondary
                            )
                            Text(
                                text = "Merchant: BENKS MOVIE THEATER\nMovie: ${checkoutState.movie.title}\nNumber: ${checkoutState.phoneNumber}\nAmount: UGX 2,000",
                                style = MaterialTheme.typography.bodyLarge,
                                color = CinemaTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = onConfirmUssdPayment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = CinemaOnGold
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("checkout_confirm_button")
                    ) {
                        Text(
                            text = "Confirm & Pay UGX 2,000",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, CinemaOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = CinemaTextSecondary)
                    }
                }

                is CheckoutState.Processing -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = CinemaGold, modifier = Modifier.size(48.dp))
                        Text(
                            text = "Authorizing ${checkoutState.provider.shortName}...",
                            style = MaterialTheme.typography.titleLarge,
                            color = CinemaTextPrimary
                        )
                        Text(
                            text = "Processing UGX 2,000 for ${checkoutState.phoneNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is CheckoutState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = CinemaSuccess,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Payment Successful!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CinemaTextPrimary
                        )
                        Text(
                            text = "${checkoutState.purchase.movieTitle} is now unlocked in My Movies.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaTextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CinemaOutline, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ReceiptRow("Receipt Ref", checkoutState.purchase.transactionRef)
                                ReceiptRow(
                                    "Network",
                                    PaymentProvider.safeFromName(checkoutState.purchase.paymentProvider).displayName
                                )
                                ReceiptRow("Phone", checkoutState.purchase.phoneNumber)
                                ReceiptRow("Total Paid", "UGX 2,000")
                            }
                        }

                        Button(
                            onClick = onWatchPurchasedMovie,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaSuccess,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("checkout_watch_now_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Watch Movie Now", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                is CheckoutState.Idle, is CheckoutState.Error -> {
                    Text(
                        text = "Benks Mobile Money Checkout",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CinemaTextPrimary
                    )

                    Surface(
                        color = CinemaSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = movie.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CinemaTextPrimary
                                )
                                Text(
                                    text = "${movie.genre} • Online HD Cinema Pass",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CinemaTextSecondary
                                )
                            }
                            Surface(
                                color = CinemaGold,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "UGX 2,000",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CinemaOnGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Select Mobile Money Network",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaTextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProviderChoiceCard(
                            provider = PaymentProvider.MTN_MOMO,
                            selected = selectedProvider == PaymentProvider.MTN_MOMO,
                            onClick = { selectedProvider = PaymentProvider.MTN_MOMO },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_provider_mtn")
                        )
                        ProviderChoiceCard(
                            provider = PaymentProvider.AIRTEL_MONEY,
                            selected = selectedProvider == PaymentProvider.AIRTEL_MONEY,
                            onClick = { selectedProvider = PaymentProvider.AIRTEL_MONEY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_provider_airtel")
                        )
                    }

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { if (it.length <= 20) phoneInput = it },
                        label = { Text("${selectedProvider.shortName} Phone Number") },
                        placeholder = {
                            Text(
                                if (selectedProvider == PaymentProvider.MTN_MOMO) "0772123456"
                                else "0752123456"
                            )
                        },
                        supportingText = {
                            Text(
                                text = "Accepted ${selectedProvider.shortName} prefixes: ${selectedProvider.prefixHint}",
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
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CinemaGold,
                            unfocusedBorderColor = CinemaOutline,
                            focusedContainerColor = CinemaSurfaceElevated,
                            unfocusedContainerColor = CinemaSurfaceElevated,
                            focusedTextColor = CinemaTextPrimary,
                            unfocusedTextColor = CinemaTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_phone_input")
                    )

                    if (checkoutState is CheckoutState.Error) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = checkoutState.message,
                                color = Color(0xFFFCA5A5),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = CinemaTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Fixed UGX 2,000 fee • No hidden charges",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaTextSecondary
                        )
                    }

                    Button(
                        onClick = { onInitiatePayment(selectedProvider, phoneInput) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = CinemaOnGold
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("checkout_pay_button")
                    ) {
                        Text(
                            text = "Pay UGX 2,000 via ${selectedProvider.shortName}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = CinemaTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = CinemaTextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
