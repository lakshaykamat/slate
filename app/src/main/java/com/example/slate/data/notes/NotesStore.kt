package com.example.slate.data.notes

import android.content.Context
import androidx.core.content.edit
import com.example.slate.domain.model.Note
import com.example.slate.domain.notes.NotesRepository
import org.json.JSONArray

class NotesStore(context: Context) : NotesRepository {
    private val preferences = context.getSharedPreferences("slate_notes", Context.MODE_PRIVATE)

    override fun load(): List<Note> {
        val records = JSONArray(preferences.getString("notes", "[]") ?: "[]")
        return NoteJsonCodec.decode(records)
    }

    override fun save(notes: List<Note>) {
        preferences.edit { putString("notes", NoteJsonCodec.encode(notes).toString()) }
    }
}
