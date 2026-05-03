package com.example.notesapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.notesapp.database.NoteDbHelper
import com.example.notesapp.model.Note
import java.text.SimpleDateFormat
import java.util.*

class AddNoteActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnSave: Button
    private lateinit var dbHelper: NoteDbHelper

    private var noteId: Int = -1
    private var isEditMode = false

    private val categories = arrayOf("Pribadi", "Pekerjaan", "Ide", "Belanja", "Lainnya")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        dbHelper = NoteDbHelper(this)

        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        btnSave = findViewById(R.id.btnSave)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        // Check if edit mode
        noteId = intent.getIntExtra("note_id", -1)
        if (noteId != -1) {
            isEditMode = true
            supportActionBar?.title = "Edit Catatan"
            etTitle.setText(intent.getStringExtra("note_title"))
            etContent.setText(intent.getStringExtra("note_content"))
            val category = intent.getStringExtra("note_category") ?: "Lainnya"
            val categoryIndex = categories.indexOf(category)
            if (categoryIndex >= 0) spinnerCategory.setSelection(categoryIndex)
            btnSave.text = "Update"
        } else {
            supportActionBar?.title = "Tambah Catatan"
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        btnSave.setOnClickListener { saveNote() }
    }

    private fun saveNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        // Validasi input
        if (title.isEmpty()) {
            etTitle.error = "Judul tidak boleh kosong"
            etTitle.requestFocus()
            return
        }
        if (content.isEmpty()) {
            etContent.error = "Isi catatan tidak boleh kosong"
            etContent.requestFocus()
            return
        }

        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        val currentDate = dateFormat.format(Date())

        if (isEditMode) {
            val updatedNote = Note(
                id = noteId,
                title = title,
                content = content,
                category = category,
                createdAt = currentDate
            )
            dbHelper.updateNote(updatedNote)
            Toast.makeText(this, "Catatan berhasil diperbarui!", Toast.LENGTH_SHORT).show()
        } else {
            val newNote = Note(
                title = title,
                content = content,
                category = category,
                createdAt = currentDate
            )
            dbHelper.insertNote(newNote)
            Toast.makeText(this, "Catatan berhasil disimpan!", Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}