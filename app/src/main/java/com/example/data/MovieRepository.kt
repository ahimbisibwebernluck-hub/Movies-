package com.example.data

import android.content.Context
import com.example.R
import com.example.model.MOVIE_PRICE_UGX
import com.example.model.Movie
import com.example.model.MovieCatalog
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

class MovieRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    /**
     * Real-time stream of all globally published movies (titles, details, posters) from Firestore.
     * Matches `firestore.rules` allow list: `existing().published == true`.
     */
    fun observePublishedMovies(): Flow<List<Movie>> = flow {
        val query = db.collection(COLLECTION_MOVIES)
            .whereEqualTo(FIELD_PUBLISHED, true)
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Movie::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<Movie> { it.featured }
                            .thenByDescending { it.rating }
                            .thenBy { it.title }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_MOVIES)
                    }
                    throw error
                }
        )
    }

    /**
     * One-shot fetch of all published movie titles, details, and posters from Firestore.
     */
    suspend fun fetchAllPublishedMovies(): Result<List<Movie>> {
        return try {
            val snapshot = db.collection(COLLECTION_MOVIES)
                .whereEqualTo(FIELD_PUBLISHED, true)
                .get()
                .await()
            val movies = snapshot.toObjects(
                Movie::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedWith(
                compareByDescending<Movie> { it.featured }
                    .thenByDescending { it.rating }
                    .thenBy { it.title }
            )
            Result.success(movies)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, COLLECTION_MOVIES)
            Result.failure(e)
        }
    }

    /**
     * Fetches full movie details (title, synopsis, cast, poster) for a specific movie document ID.
     */
    suspend fun fetchMovieDetails(movieId: String): Result<Movie?> {
        val docPath = "$COLLECTION_MOVIES/$movieId"
        return try {
            require(movieId.isNotBlank() && movieId.length <= 128) { "Invalid movie ID." }
            val snapshot = db.collection(COLLECTION_MOVIES)
                .document(movieId)
                .get()
                .await()
            val movie = if (snapshot.exists()) {
                snapshot.toObject(
                    Movie::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }
            Result.success(movie)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    /**
     * Real-time listener for a single movie's details, title, and poster metadata.
     */
    fun observeMovieDetails(movieId: String): Flow<Movie?> = flow {
        require(movieId.isNotBlank() && movieId.length <= 128) { "Invalid movie ID." }
        val docRef = db.collection(COLLECTION_MOVIES).document(movieId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            Movie::class.java,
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
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    /**
     * Searches published movies in real time by title, genre, director, cast, language, or year.
     */
    fun searchMovies(query: String): Flow<List<Movie>> {
        val trimmed = query.trim().lowercase()
        return observePublishedMovies().map { movies ->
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
        }
    }

    /**
     * Seeds the global public /movies catalog in Firestore if no published movies exist yet.
     */
    suspend fun seedGlobalCatalogIfEmpty(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(IllegalStateException("Authentication required to seed catalog."))
            val existing = db.collection(COLLECTION_MOVIES)
                .whereEqualTo(FIELD_PUBLISHED, true)
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) {
                return Result.success(Unit)
            }

            val batch = db.batch()
            MovieCatalog.movies.forEach { movie ->
                val docRef = db.collection(COLLECTION_MOVIES).document(movie.id)
                val payload = mapOf(
                    "title" to movie.title.take(100),
                    "tagline" to movie.tagline.take(160),
                    "description" to movie.description.take(1000),
                    "genre" to movie.genre.take(40),
                    "director" to movie.director.take(80),
                    "cast" to movie.cast.take(20),
                    "language" to movie.language.take(60),
                    "releaseYear" to movie.releaseYear,
                    "durationMinutes" to movie.durationMinutes,
                    "rating" to movie.rating,
                    "ageRating" to movie.ageRating.take(16),
                    "posterUrl" to movie.posterUrl.take(500),
                    "posterKey" to movie.posterKey.take(80),
                    "priceUgx" to MOVIE_PRICE_UGX,
                    "published" to true,
                    "featured" to movie.featured,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, COLLECTION_MOVIES)
            Result.failure(e)
        }
    }

    private companion object {
        const val COLLECTION_MOVIES = "movies"
        const val FIELD_PUBLISHED = "published"
    }
}
