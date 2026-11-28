package com.example

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class NotesRepository(context: Context) {

    private val prefs = context.getSharedPreferences(
        "my_notes_database",
        Context.MODE_PRIVATE
    )

    fun getAll(): MutableList<Note> {

        val result = mutableListOf<Note>()

        try {

            val data = prefs.getString("notes", "[]") ?: "[]"
            val array = JSONArray(data)

            for (i in 0 until array.length()) {

                val item = array.getJSONObject(i)

                result.add(
                    Note(
                        id = item.getLong("id"),
                        title = item.optString("title"),
                        content = item.optString("content"),
                        color = item.optInt("color", -1),
                        pinned = item.optBoolean("pinned"),
                        archived = item.optBoolean("archived"),
                        deleted = item.optBoolean("deleted"),
                        createdAt = item.optLong("createdAt"),
                        updatedAt = item.optLong("updated")
                    )
                )
            }

        } catch (e: Exception) {
            result.clear()
        }

        return result
    }

    fun saveAll(notes: List<Note>) {

        val array = JSONArray()

        notes.forEach { note ->

            val item = JSONObject()

            item.put("id", note.id)
            item.put("title", note.title)
            item.put("content", note.content)
            item.put("color", note.color)
            item.put("pinned", note.pinned)
            item.put("archived", note.archived)
            item.put("deleted", note.deleted)
            item.put("createdAt", note.createdAt)
            item.put("updated", note.updatedAt)

            array.put(item)
        }

        prefs.edit()
            .putString("notes", array.toString())
            .apply()
    }

    fun save(note: Note) {

        val notes = getAll()
        val index = notes.indexOfFirst { it.id == note.id }

        if (index >= 0) {
            notes[index] = note
        } else {
            notes.add(note)
        }

        saveAll(notes)
    }

    fun delete(id: Long) {

        val notes = getAll()

        notes.find { it.id == id }?.apply {
            deleted = true
            updatedAt = System.currentTimeMillis()
        }

        saveAll(notes)
    }

    fun restore(id: Long) {

        val notes = getAll()

        notes.find { it.id == id }?.apply {
            deleted = false
            updatedAt = System.currentTimeMillis()
        }

        saveAll(notes)
    }

    fun permanentlyDelete(id: Long) {
        saveAll(getAll().filter { it.id != id })
    }

    fun togglePin(id: Long) {

        val notes = getAll()

        notes.find { it.id == id }?.apply {
            pinned = !pinned
        }

        saveAll(notes)
    }

    fun toggleArchive(id: Long) {

        val notes = getAll()

        notes.find { it.id == id }?.apply {
            archived = !archived
        }

        saveAll(notes)
    }
}