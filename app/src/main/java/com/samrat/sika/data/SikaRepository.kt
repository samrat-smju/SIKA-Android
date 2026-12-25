package com.samrat.sika.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class SikaRepository(context: Context) {
    private val dao = SikaDatabase.get(context).dao()

    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val messages: Flow<List<ChatMessageEntity>> = dao.observeMessages()

    suspend fun saveNote(id: Long?, title: String, content: String) {
        val now = System.currentTimeMillis()
        val existing = id?.let { dao.findNote(it) }
        dao.upsertNote(
            NoteEntity(
                id = existing?.id ?: 0,
                title = title.trim(),
                content = content.trim(),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }

    suspend fun deleteNote(note: NoteEntity) = dao.deleteNote(note)

    suspend fun addTurn(userContent: String, assistantContent: String) {
        val timestamp = System.currentTimeMillis()
        dao.insertMessages(
            listOf(
                ChatMessageEntity(role = "user", content = userContent, timestamp = timestamp),
                ChatMessageEntity(role = "assistant", content = assistantContent, timestamp = timestamp),
            ),
        )
    }

    suspend fun clearMessages() = dao.clearMessages()
}
