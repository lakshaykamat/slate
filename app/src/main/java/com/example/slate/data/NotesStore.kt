package com.example.slate.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

class NotesStore(context: Context) {
    private val preferences = context.getSharedPreferences("slate_notes", Context.MODE_PRIVATE)

    fun load(): List<Note> {
        val records = JSONArray(preferences.getString("notes", "[]") ?: "[]")
        return (0 until records.length()).map { index ->
            val record = records.getJSONObject(index)
            Note(
                id = record.getString("id"),
                title = record.optString("title"),
                body = record.optString("body"),
                updatedAt = record.optLong("updatedAt"),
                isMarkdown = record.optBoolean("isMarkdown", false)
            )
        }
    }

    fun save(notes: List<Note>) {
        val records = JSONArray()
        notes.forEach { note ->
            records.put(JSONObject()
                .put("id", note.id)
                .put("title", note.title)
                .put("body", note.body)
                .put("updatedAt", note.updatedAt)
                .put("isMarkdown", note.isMarkdown))
        }
        preferences.edit { putString("notes", records.toString()) }
    }
}
