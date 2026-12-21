package com.example.data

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

class RevelacionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para acceder a tus datos.")
    }

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión activa cambió; rechazando consulta cruzada." }
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createNote(
        title: String,
        verseRef: String,
        bibleVersion: String,
        content: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(160)
            val cleanContent = content.trim().take(20000)
            val cleanRef = verseRef.trim().take(100)
            val cleanVersion = bibleVersion.trim().take(30)
            require(cleanTitle.isNotEmpty()) { "El título de la nota no puede estar vacío." }
            require(cleanContent.isNotEmpty()) { "El contenido de la nota no puede estar vacío." }

            val docRef = db.collection("users").document(uid).collection("notes").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "verseRef" to cleanRef.ifEmpty { null },
                "bibleVersion" to cleanVersion.ifEmpty { null },
                "content" to cleanContent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateNote(
        noteId: String,
        title: String,
        verseRef: String,
        bibleVersion: String,
        content: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank()) { "El ID de la nota es obligatorio." }
            val cleanTitle = title.trim().take(160)
            val cleanContent = content.trim().take(20000)
            val cleanRef = verseRef.trim().take(100)
            val cleanVersion = bibleVersion.trim().take(30)
            require(cleanTitle.isNotEmpty()) { "El título de la nota no puede estar vacío." }
            require(cleanContent.isNotEmpty()) { "El contenido de la nota no puede estar vacío." }

            val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
            docPath = docRef.path

            val updates = mapOf(
                "title" to cleanTitle,
                "verseRef" to cleanRef,
                "bibleVersion" to cleanVersion,
                "content" to cleanContent,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank()) { "El ID de la nota es obligatorio." }
            val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeCustomBibleVersions(userId: String): Flow<List<CustomBibleVersion>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión activa cambió; rechazando consulta cruzada." }
        val path = "users/$uid/bibleVersions"
        emitAll(
            db.collection("users").document(uid).collection("bibleVersions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomBibleVersion::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.code }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCustomBibleVersion(
        code: String,
        name: String,
        description: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bibleVersions"
        return try {
            val uid = requireUserId()
            val cleanCode = code.trim().uppercase().take(20)
            val cleanName = name.trim().take(120)
            val cleanDesc = description.trim().take(300)
            require(cleanCode.length >= 2) { "La sigla debe tener al menos 2 caracteres." }
            require(cleanName.length >= 2) { "El nombre debe tener al menos 2 caracteres." }

            val docRef = db.collection("users").document(uid).collection("bibleVersions").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "code" to cleanCode,
                "name" to cleanName,
                "description" to cleanDesc.ifEmpty { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomBibleVersion(versionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bibleVersions/$versionId"
        return try {
            val uid = requireUserId()
            require(versionId.isNotBlank()) { "El ID de versión es obligatorio." }
            val docRef = db.collection("users").document(uid).collection("bibleVersions").document(versionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
