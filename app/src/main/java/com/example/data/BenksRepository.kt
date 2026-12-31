package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CinemaAvatar
import com.example.model.MOVIE_PRICE_UGX
import com.example.model.Movie
import com.example.model.MoviePurchase
import com.example.model.PaymentProvider
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class BenksRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "Benks Member" }.take(60)
                val safeEmail = email.trim().ifBlank { "member@benks.ug" }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "phoneNumber" to "",
                    "preferredProvider" to PaymentProvider.MTN_MOMO.name,
                    "favoriteGenre" to "Action",
                    "avatarId" to CinemaAvatar.GOLD_REEL.id,
                    "bio" to "",
                    "watchlistIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        phoneNumber: String,
        preferredProvider: PaymentProvider,
        favoriteGenre: String,
        avatarId: String,
        bio: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = displayName.trim()
            require(cleanName.length in 1..60) { "Display name must be between 1 and 60 characters." }
            val cleanPhone = phoneNumber.trim()
            require(cleanPhone.length <= 20) { "Phone number must be 20 characters or fewer." }
            val cleanGenre = favoriteGenre.trim().ifBlank { "Action" }.take(30)
            val cleanAvatar = avatarId.trim().ifBlank { CinemaAvatar.GOLD_REEL.id }.take(30)
            val cleanBio = bio.trim().take(200)

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "phoneNumber" to cleanPhone,
                    "preferredProvider" to preferredProvider.name,
                    "favoriteGenre" to cleanGenre,
                    "avatarId" to cleanAvatar,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleWatchlist(
        userId: String,
        movieId: String,
        currentWatchlist: List<String>
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(movieId.isNotBlank()) { "Movie ID must not be blank." }
            val updatedList = if (movieId in currentWatchlist) {
                currentWatchlist.filterNot { it == movieId }
            } else {
                (listOf(movieId) + currentWatchlist).distinct().take(50)
            }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "watchlistIds" to updatedList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observePurchases(userId: String): Flow<List<MoviePurchase>> = flow {
        val uid = requireUserId(userId)
        val colRef = db.collection("users").document(uid).collection("purchases")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MoviePurchase::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.purchasedAt ?: com.google.firebase.Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun purchaseMovie(
        userId: String,
        movie: Movie,
        provider: PaymentProvider,
        normalizedPhone: String
    ): Result<MoviePurchase> {
        var docPath = "users/$userId/purchases/${movie.id}"
        return try {
            val uid = requireUserId(userId)
            require(movie.id.isNotBlank() && movie.id.length <= 128) { "Invalid movie ID." }
            require(normalizedPhone.length in 9..20) { "Enter a valid Mobile Money phone number." }

            val prefix = if (provider == PaymentProvider.MTN_MOMO) "MOMO" else "AIRTEL"
            val randomDigits = Random.nextInt(100000, 999999)
            val transactionRef = "BNK-$prefix-$randomDigits"

            val docRef = db.collection("users").document(uid)
                .collection("purchases").document(movie.id)
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "movieId" to movie.id,
                "movieTitle" to movie.title.take(100),
                "amountUgx" to MOVIE_PRICE_UGX,
                "paymentProvider" to provider.name,
                "phoneNumber" to normalizedPhone,
                "transactionRef" to transactionRef,
                "status" to "COMPLETED",
                "purchasedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            Result.success(
                MoviePurchase(
                    id = movie.id,
                    userId = uid,
                    movieId = movie.id,
                    movieTitle = movie.title,
                    amountUgx = MOVIE_PRICE_UGX,
                    paymentProvider = provider.name,
                    phoneNumber = normalizedPhone,
                    transactionRef = transactionRef,
                    status = "COMPLETED",
                    purchasedAt = com.google.firebase.Timestamp.now()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
