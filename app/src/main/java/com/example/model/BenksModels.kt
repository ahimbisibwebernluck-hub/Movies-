package com.example.model

import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val MOVIE_PRICE_UGX = 2000L

enum class PaymentProvider(
    val displayName: String,
    val shortName: String,
    val ussdCode: String,
    val prefixHint: String
) {
    MTN_MOMO(
        displayName = "MTN Mobile Money",
        shortName = "MTN MoMo",
        ussdCode = "*165#",
        prefixHint = "077, 078, 076, 039"
    ),
    AIRTEL_MONEY(
        displayName = "Airtel Money",
        shortName = "Airtel Money",
        ussdCode = "*185#",
        prefixHint = "070, 075, 074"
    );

    companion object {
        fun safeFromName(raw: String?): PaymentProvider {
            return entries.firstOrNull { it.name == raw } ?: MTN_MOMO
        }
    }
}

sealed interface PhoneValidationResult {
    data class Valid(val normalizedNumber: String) : PhoneValidationResult
    data class Invalid(val reason: String) : PhoneValidationResult
}

fun validateUgandanPhone(rawInput: String, provider: PaymentProvider): PhoneValidationResult {
    val cleaned = rawInput.trim().replace(" ", "").replace("-", "")
    if (cleaned.isEmpty()) {
        return PhoneValidationResult.Invalid("Enter your ${provider.shortName} phone number")
    }
    val local = when {
        cleaned.startsWith("+256") -> "0" + cleaned.removePrefix("+256")
        cleaned.startsWith("256") && cleaned.length == 12 -> "0" + cleaned.removePrefix("256")
        cleaned.startsWith("0") -> cleaned
        else -> return PhoneValidationResult.Invalid("Use a valid Ugandan number (e.g. 0772123456 or +256772123456)")
    }
    if (local.length != 10 || !local.all { it.isDigit() }) {
        return PhoneValidationResult.Invalid("Phone number must be 10 digits (e.g. 0772123456)")
    }
    val prefix = local.substring(0, 3)
    val mtnPrefixes = setOf("077", "078", "076", "039")
    val airtelPrefixes = setOf("070", "075", "074")

    return when (provider) {
        PaymentProvider.MTN_MOMO -> {
            if (prefix in mtnPrefixes) {
                PhoneValidationResult.Valid(local)
            } else if (prefix in airtelPrefixes) {
                PhoneValidationResult.Invalid("$prefix is an Airtel prefix. Switch to Airtel Money or enter an MTN number (${provider.prefixHint}).")
            } else {
                PhoneValidationResult.Invalid("Enter a valid MTN number starting with ${provider.prefixHint}.")
            }
        }
        PaymentProvider.AIRTEL_MONEY -> {
            if (prefix in airtelPrefixes) {
                PhoneValidationResult.Valid(local)
            } else if (prefix in mtnPrefixes) {
                PhoneValidationResult.Invalid("$prefix is an MTN prefix. Switch to MTN MoMo or enter an Airtel number (${provider.prefixHint}).")
            } else {
                PhoneValidationResult.Invalid("Enter a valid Airtel number starting with ${provider.prefixHint}.")
            }
        }
    }
}

fun maskPhoneNumber(phone: String): String {
    val clean = phone.trim()
    return if (clean.length >= 7) {
        "${clean.take(3)} ••• ${clean.takeLast(3)}"
    } else {
        clean
    }
}

enum class CinemaAvatar(
    val id: String,
    val label: String
) {
    GOLD_REEL("gold_reel", "Golden Reel"),
    CRIMSON_TICKET("crimson_ticket", "VIP Pass"),
    STAR_DIRECTOR("star_director", "Director"),
    PROJECTOR_PRO("projector_pro", "Cinephile");

    companion object {
        fun fromId(id: String?): CinemaAvatar {
            return entries.firstOrNull { it.id == id } ?: GOLD_REEL
        }
    }
}

enum class PosterStyle(val gradientStart: Long, val gradientEnd: Long, val accent: Long) {
    CRIMSON_NOIR(0xFF3A0A1E, 0xFF0E111A, 0xFFE11D48),
    EMERALD_MIST(0xFF0B3B2E, 0xFF0B1117, 0xFF34D399),
    AMBER_DRIFT(0xFF4A2504, 0xFF12101A, 0xFFF5B700),
    COBALT_PULSE(0xFF0E2954, 0xFF0A0E17, 0xFF38BDF8)
}

@Keep
@IgnoreExtraProperties
data class Movie(
    @DocumentId val id: String = "",
    val title: String = "",
    val tagline: String = "",
    val description: String = "",
    val genre: String = "",
    val director: String = "",
    val cast: List<String> = emptyList(),
    val language: String = "English",
    val releaseYear: Long = 2026L,
    val durationMinutes: Long = 110L,
    val rating: Double = 4.8,
    val ageRating: String = "PG-13",
    val posterUrl: String = "",
    val posterKey: String = "",
    val priceUgx: Long = MOVIE_PRICE_UGX,
    val published: Boolean = true,
    val featured: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val posterRes: Int?
        get() = when (posterKey) {
            "img_poster_kampala_nights" -> R.drawable.img_poster_kampala_nights
            "img_poster_nile_horizon" -> R.drawable.img_poster_nile_horizon
            "img_poster_cyber_victoria" -> R.drawable.img_poster_cyber_victoria
            "img_poster_rolex_heist" -> R.drawable.img_poster_rolex_heist
            else -> null
        }

    @get:Exclude
    val fallbackStyle: PosterStyle
        get() = when (id) {
            "entebbe_protocol" -> PosterStyle.CRIMSON_NOIR
            "equator_echoes" -> PosterStyle.COBALT_PULSE
            "kigezi_mist" -> PosterStyle.EMERALD_MIST
            else -> PosterStyle.AMBER_DRIFT
        }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val preferredProvider: String = PaymentProvider.MTN_MOMO.name,
    val favoriteGenre: String = "Action",
    val avatarId: String = CinemaAvatar.GOLD_REEL.id,
    val bio: String = "",
    val watchlistIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MoviePurchase(
    @DocumentId val id: String = "",
    val userId: String = "",
    val movieId: String = "",
    val movieTitle: String = "",
    val amountUgx: Long = MOVIE_PRICE_UGX,
    val paymentProvider: String = PaymentProvider.MTN_MOMO.name,
    val phoneNumber: String = "",
    val transactionRef: String = "",
    val status: String = "COMPLETED",
    @ServerTimestamp val purchasedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
