package com.example.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class RevelacionRepository(
    private val db: FirebaseFirestore
) {
    fun generateNoteId(): String = db.collection(COLLECTION_NOTES).document().id

    fun observeNotes(): Flow<List<StudyNote>> = callbackFlow {
        val registration = db.collection(COLLECTION_NOTES)
            .orderBy("fechaActualizacion", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, COLLECTION_NOTES)
                    close(error)
                    return@addSnapshotListener
                }
                val notes = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    StudyNote(
                        id = (data["id"] as? String)?.ifBlank { doc.id } ?: doc.id,
                        titulo = data["titulo"] as? String ?: "",
                        contenido = data["contenido"] as? String ?: "",
                        fechaActualizacion = (data["fechaActualizacion"] as? Number)?.toLong() ?: 0L
                    )
                }.orEmpty()
                trySend(notes)
            }
        awaitClose { registration.remove() }
    }

    suspend fun saveNote(
        id: String,
        titulo: String,
        contenido: String
    ): Result<StudyNote> {
        val docId = id.ifBlank { generateNoteId() }
        val docPath = "$COLLECTION_NOTES/$docId"
        return try {
            val cleanTitulo = titulo.trim().take(160)
            val cleanContenido = contenido.trim().take(20000)
            require(cleanTitulo.isNotEmpty()) { "El título de la nota no puede estar vacío." }
            require(cleanContenido.isNotEmpty()) { "El contenido de la nota no puede estar vacío." }

            val now = System.currentTimeMillis()
            val payload = mapOf(
                "id" to docId,
                "titulo" to cleanTitulo,
                "contenido" to cleanContenido,
                "fechaActualizacion" to now
            )

            db.collection(COLLECTION_NOTES)
                .document(docId)
                .set(payload)
                .await()

            Result.success(
                StudyNote(
                    id = docId,
                    titulo = cleanTitulo,
                    contenido = cleanContenido,
                    fechaActualizacion = now
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        val docPath = "$COLLECTION_NOTES/$noteId"
        return try {
            require(noteId.isNotBlank()) { "El ID de la nota es obligatorio." }
            db.collection(COLLECTION_NOTES)
                .document(noteId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        const val COLLECTION_NOTES = "notas_estudio"
    }
}
