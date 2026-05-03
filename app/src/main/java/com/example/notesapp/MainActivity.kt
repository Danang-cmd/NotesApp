package com.example.notesapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.SearchView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapp.adapter.NoteAdapter
import com.example.notesapp.database.NoteDbHelper
import com.example.notesapp.model.Note
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var dbHelper: NoteDbHelper
    private lateinit var tvEmpty: TextView
    private lateinit var searchView: SearchView
    private val noteList = mutableListOf<Note>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = NoteDbHelper(this)

        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        searchView = findViewById(R.id.searchView)
        val fabAdd: FloatingActionButton = findViewById(R.id.fabAdd)

        noteAdapter = NoteAdapter(
            noteList,
            onItemClick = { note -> openEditNote(note) },
            onDeleteClick = { note, position -> showDeleteDialog(note, position) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = noteAdapter

        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                val results = if (newText.isNullOrBlank()) {
                    dbHelper.getAllNotes()
                } else {
                    dbHelper.searchNotes(newText)
                }
                noteAdapter.updateList(results)
                toggleEmptyState(results.isEmpty())
                return true
            }
        })
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    private fun loadNotes() {
        val notes = dbHelper.getAllNotes()
        noteAdapter.updateList(notes)
        toggleEmptyState(notes.isEmpty())
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            recyclerView.visibility = android.view.View.GONE
            tvEmpty.visibility = android.view.View.VISIBLE
        } else {
            recyclerView.visibility = android.view.View.VISIBLE
            tvEmpty.visibility = android.view.View.GONE
        }
    }

    private fun openEditNote(note: Note) {
        val intent = Intent(this, AddNoteActivity::class.java).apply {
            putExtra("note_id", note.id)
            putExtra("note_title", note.title)
            putExtra("note_content", note.content)
            putExtra("note_category", note.category)
        }
        startActivity(intent)
    }

    private fun showDeleteDialog(note: Note, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Catatan")
            .setMessage("Apakah kamu yakin ingin menghapus \"${note.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deleteNote(note.id)
                noteAdapter.removeAt(position)
                toggleEmptyState(noteAdapter.itemCount == 0)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}