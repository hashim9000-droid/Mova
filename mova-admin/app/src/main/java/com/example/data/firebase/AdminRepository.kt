package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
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
import java.util.UUID

const val PRIMARY_ADMIN_EMAIL = "hashim.neama.996zx@gmail.com"

class AdminRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Firestore.")
    }

    fun isCurrentUserAdminEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun verifyAdminAccess(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        if (isCurrentUserAdminEmail()) return true
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists() && snap.getString("role") == "admin"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    fun observeAdmobConfig(): Flow<AdmobRemoteConfig?> = flow {
        val uid = requireUserId()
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
        val uid = requireUserId()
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

    fun observeContents(): Flow<List<AdminContentRecord>> = flow {
        val uid = requireUserId()
        val isAdmin = isCurrentUserAdminEmail()
        val query = if (isAdmin) {
            db.collection("contents")
        } else {
            db.collection("contents").whereEqualTo("status", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(AdminContentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "contents")
                    }
                    throw error
                }
        )
    }

    fun observeLegalDocs(): Flow<List<LegalDocRecord>> = flow {
        val uid = requireUserId()
        val isAdmin = isCurrentUserAdminEmail()
        val query = if (isAdmin) {
            db.collection("legal_docs")
        } else {
            db.collection("legal_docs").whereEqualTo("isPublished", true)
        }
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(LegalDocRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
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

    fun observeUsers(): Flow<List<AdminUserRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(AdminUserRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "users")
                    }
                    throw error
                }
        )
    }

    fun observeActivityLogs(): Flow<List<ActivityLogRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("activity_logs")
                .snapshots()
                .map { snap -> snap.toObjects(ActivityLogRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "activity_logs")
                    }
                    throw error
                }
        )
    }

    suspend fun saveContent(content: AdminContentRecord, isNew: Boolean): Result<Unit> {
        val docId = content.id.ifBlank { "${content.type}_${UUID.randomUUID().toString().take(8)}" }
        val path = "contents/$docId"
        return try {
            requireUserId()
            val ref = db.collection("contents").document(docId)
            if (isNew) {
                ref.set(content.toCreateMap()).await()
            } else {
                ref.update(content.toUpdateMap()).await()
            }
            logActivity(if (isNew) "Created ${content.type}" else "Updated ${content.type}", "content", content.title)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteContent(contentId: String): Result<Unit> {
        val path = "contents/$contentId"
        return try {
            requireUserId()
            db.collection("contents").document(contentId).delete().await()
            logActivity("Deleted content", "content", contentId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdmobConfig(config: AdmobRemoteConfig): Result<Unit> {
        val path = "app_config/admob"
        return try {
            requireUserId()
            db.collection("app_config").document("admob").set(config.toMap()).await()
            logActivity("Updated AdMob Config", "admob", "Enabled=${config.enabled}, Test=${config.testMode}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTmdbConfig(config: TmdbRemoteConfig, syncedNow: Boolean = false): Result<Unit> {
        val path = "app_config/tmdb"
        return try {
            requireUserId()
            db.collection("app_config").document("tmdb").set(config.toMap(includeSyncNow = syncedNow)).await()
            logActivity(if (syncedNow) "TMDB Sync Completed" else "Updated TMDB Settings", "tmdb", config.defaultLanguage)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLegalDoc(docId: String, doc: LegalDocRecord): Result<Unit> {
        val path = "legal_docs/$docId"
        return try {
            requireUserId()
            val actor = auth.currentUser?.email ?: PRIMARY_ADMIN_EMAIL
            db.collection("legal_docs").document(docId).set(doc.toMap(actor)).await()
            logActivity("Updated Legal Doc", "legal", "$docId (${doc.version})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserModeration(user: AdminUserRecord, isPremium: Boolean, status: String): Result<Unit> {
        val path = "users/${user.userId}"
        return try {
            requireUserId()
            db.collection("users").document(user.userId).update(
                mapOf(
                    "isPremium" to isPremium,
                    "status" to if (status == "banned") "banned" else "active",
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logActivity("Moderated User", "users", "${user.displayName}: $status, Premium=$isPremium")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun logActivity(action: String, category: String, detail: String) {
        val actor = auth.currentUser?.email ?: PRIMARY_ADMIN_EMAIL
        val id = "log_${System.currentTimeMillis()}"
        runCatching {
            db.collection("activity_logs").document(id).set(
                mapOf(
                    "action" to action.take(120),
                    "category" to category.take(40),
                    "actor" to actor.take(160),
                    "detail" to detail.take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }
}
