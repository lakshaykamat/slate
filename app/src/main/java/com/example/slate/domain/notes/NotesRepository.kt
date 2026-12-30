package com.example.slate.domain.notes

import com.example.slate.domain.model.Note

interface NotesRepository {
    fun load(): List<Note>
    fun save(notes: List<Note>)
}
