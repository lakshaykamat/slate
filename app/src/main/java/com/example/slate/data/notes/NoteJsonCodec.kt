package com.example.slate.data.notes

import com.example.slate.domain.model.Note
import org.json.JSONArray
import org.json.JSONObject

/** Shared JSON representation for notes stored locally and in backup files. */
object NoteJsonCodec {
    fun encode(notes: List<Note>): JSONArray = JSONArray().apply {
        notes.forEach { put(it.toJson()) }
    }

    fun decode(records: JSONArray): List<Note> = (0 until records.length()).map { index ->
        records.getJSONObject(index).toNote()
    }

    private fun Note.toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("body", body)
        .put("updatedAt", updatedAt)
        .put("isMarkdown", isMarkdown)

    private fun JSONObject.toNote(): Note = Note(
        id = getString("id"),
        title = optString("title"),
        body = optString("body"),
        updatedAt = optLong("updatedAt"),
        isMarkdown = optBoolean("isMarkdown", false)
    )
}
