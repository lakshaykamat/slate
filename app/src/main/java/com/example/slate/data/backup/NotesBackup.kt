package com.example.slate.data.backup

import com.example.slate.data.notes.NoteJsonCodec
import com.example.slate.domain.model.Note
import org.json.JSONException
import org.json.JSONObject

object NotesBackup {
    private const val FORMAT = "slate-notes-backup"
    private const val VERSION = 1

    fun encode(notes: List<Note>): String {
        return JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("notes", NoteJsonCodec.encode(notes))
            .toString(2)
    }

    fun decode(source: String): List<Note> {
        try {
            val backup = JSONObject(source)
            require(backup.optString("format") == FORMAT && backup.optInt("version") == VERSION) {
                "Choose a Slate backup file."
            }
            return NoteJsonCodec.decode(backup.getJSONArray("notes"))
        } catch (error: JSONException) {
            throw IllegalArgumentException("This file isn't a valid Slate backup.", error)
        }
    }
}
