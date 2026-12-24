package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * Read-only remote configuration repository for the main Mova user app.
 * Connects strictly to the shared Firebase Firestore database configured by Mova Admin.
 */
class MovaRemoteConfigRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String? = auth.currentUser?.uid

    fun observeAdmobConfig(): Flow<AdmobRemoteConfig?> = flow {
        val uid = requireUserId() ?: return@flow
        emitAll(
            db.collection("app_config").document("admob")
                .snapshots()
                .map { it.toObject(AdmobRemoteConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, "app_config/admob")
                    }
                    throw error
                }
        )
    }

    fun observeTmdbConfig(): Flow<TmdbRemoteConfig?> = flow {
        val uid = requireUserId() ?: return@flow
        emitAll(
            db.collection("app_config").document("tmdb")
                .snapshots()
                .map { it.toObject(TmdbRemoteConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, "app_config/tmdb")
                    }
                    throw error
                }
        )
    }

    fun observePrivacyPolicy(): Flow<LegalDocRecord?> = flow {
        val uid = requireUserId() ?: return@flow
        emitAll(
            db.collection("legal_docs")
                .whereEqualTo("isPublished", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LegalDocRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull { it.id == "privacy_policy" }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "legal_docs")
                    }
                    throw error
                }
        )
    }
}
