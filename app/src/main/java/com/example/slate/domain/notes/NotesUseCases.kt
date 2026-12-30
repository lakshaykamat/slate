package com.example.slate.domain.notes

import com.example.slate.domain.model.Note

class NotesUseCases(private val repository: NotesRepository) {
    fun load(): List<Note> = repository.load()

    fun search(notes: List<Note>, query: String): List<Note> {
        val term = query.trim()
        return notes.filter {
            it.title.contains(term, ignoreCase = true) || it.body.contains(term, ignoreCase = true)
        }.sortedByDescending { it.updatedAt }
    }

    fun update(note: Note): Note = note.copy(updatedAt = System.currentTimeMillis())

    fun save(current: List<Note>, changes: List<Note>): List<Note> {
        val ids = changes.mapTo(mutableSetOf()) { it.id }
        return (current.filterNot { it.id in ids } + changes).also(repository::save)
    }

    fun delete(current: List<Note>, ids: Set<String>): Pair<List<Note>, List<Note>> {
        val deleted = current.filter { it.id in ids }
        val remaining = current.filterNot { it.id in ids }
        repository.save(remaining)
        return remaining to deleted
    }
}
