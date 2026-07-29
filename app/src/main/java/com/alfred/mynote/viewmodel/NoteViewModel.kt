package com.alfred.mynote.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.alfred.mynote.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPreferences = application.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _notes = MutableStateFlow<List<Note>>(loadNotes())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private var nextId = if (_notes.value.isEmpty()) 1L else (_notes.value.maxOf { it.id } + 1)

    private fun loadNotes(): List<Note> {
        val json = sharedPreferences.getString("notes_list", null) ?: return emptyList()
        val type = object : TypeToken<List<Note>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveNotesToPrefs(notesList: List<Note>) {
        val json = gson.toJson(notesList)
        sharedPreferences.edit().putString("notes_list", json).apply()
    }

    fun getNoteById(id: Long): Note? = _notes.value.find { it.id == id }

    fun saveNote(id: Long?, content: String, colorHex: String = "0xFFFFF9C4") {
        if (content.isBlank()) return

        _notes.update { currentList ->
            val newList = if (id == null) {
                listOf(Note(id = nextId++, content = content.trim(), colorHex = colorHex)) + currentList
            } else {
                currentList.map { note ->
                    if (note.id == id) {
                        note.copy(
                            content = content.trim(),
                            colorHex = colorHex,
                            updatedAt = System.currentTimeMillis()
                        )
                    } else {
                        note
                    }
                }
            }
            saveNotesToPrefs(newList)
            newList
        }
    }

    fun deleteNote(id: Long) {
        _notes.update { currentList ->
            val newList = currentList.filterNot { it.id == id }
            saveNotesToPrefs(newList)
            newList
        }
    }
}
