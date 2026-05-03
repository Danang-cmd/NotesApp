package com.example.notesapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.notesapp.model.Note

class NoteDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "notes.db"
        const val DATABASE_VERSION = 1

        const val TABLE_NOTES = "notes"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_CONTENT = "content"
        const val COL_CATEGORY = "category"
        const val COL_CREATED_AT = "created_at"

        private const val CREATE_TABLE = """
            CREATE TABLE $TABLE_NOTES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_CONTENT TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_CREATED_AT TEXT NOT NULL
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    // CREATE
    fun insertNote(note: Note): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, note.title)
            put(COL_CONTENT, note.content)
            put(COL_CATEGORY, note.category)
            put(COL_CREATED_AT, note.createdAt)
        }
        val id = db.insert(TABLE_NOTES, null, values)
        db.close()
        return id
    }

    // READ - All
    fun getAllNotes(): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTES, null, null, null, null, null,
            "$COL_CREATED_AT DESC"
        )
        with(cursor) {
            while (moveToNext()) {
                notes.add(
                    Note(
                        id = getInt(getColumnIndexOrThrow(COL_ID)),
                        title = getString(getColumnIndexOrThrow(COL_TITLE)),
                        content = getString(getColumnIndexOrThrow(COL_CONTENT)),
                        category = getString(getColumnIndexOrThrow(COL_CATEGORY)),
                        createdAt = getString(getColumnIndexOrThrow(COL_CREATED_AT))
                    )
                )
            }
            close()
        }
        db.close()
        return notes
    }

    fun searchNotes(query: String): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTES,
            null,
            "$COL_TITLE LIKE ? OR $COL_CONTENT LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null, null,
            "$COL_CREATED_AT DESC"
        )
        with(cursor) {
            while (moveToNext()) {
                notes.add(
                    Note(
                        id = getInt(getColumnIndexOrThrow(COL_ID)),
                        title = getString(getColumnIndexOrThrow(COL_TITLE)),
                        content = getString(getColumnIndexOrThrow(COL_CONTENT)),
                        category = getString(getColumnIndexOrThrow(COL_CATEGORY)),
                        createdAt = getString(getColumnIndexOrThrow(COL_CREATED_AT))
                    )
                )
            }
            close()
        }
        db.close()
        return notes
    }

    fun updateNote(note: Note): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, note.title)
            put(COL_CONTENT, note.content)
            put(COL_CATEGORY, note.category)
        }
        val rows = db.update(TABLE_NOTES, values, "$COL_ID = ?", arrayOf(note.id.toString()))
        db.close()
        return rows
    }

    fun deleteNote(id: Int): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_NOTES, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }
}
