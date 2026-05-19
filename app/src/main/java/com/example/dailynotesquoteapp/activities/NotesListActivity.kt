package com.example.dailynotesquoteapp.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dailynotesquoteapp.R
import com.example.dailynotesquoteapp.adapter.NotesAdapter
import com.example.dailynotesquoteapp.database.DatabaseHelper

class NotesListActivity : AppCompatActivity() {

    private lateinit var rvNotes: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var btnBack: ImageButton
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes_list)

        dbHelper = DatabaseHelper(this)

        rvNotes = findViewById(R.id.rv_notes)
        layoutEmptyState = findViewById(R.id.layout_empty_state)
        btnBack = findViewById(R.id.btn_back)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        rvNotes.layoutManager = LinearLayoutManager(this)
        
        // Retrieve notes from database
        val notesList = dbHelper.getAllNotes()
        
        adapter = NotesAdapter(notesList) { selectedNote ->
            // Click handler: Navigate to Edit/Delete screen
            val intent = Intent(this@NotesListActivity, EditDeleteActivity::class.java).apply {
                putExtra("EXTRA_NOTE", selectedNote)
            }
            startActivity(intent)
        }
        
        rvNotes.adapter = adapter
        checkEmptyState(notesList.isEmpty())
    }

    private fun checkEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            rvNotes.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            rvNotes.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh notes list when coming back from Add or Edit/Delete screens
        val updatedNotes = dbHelper.getAllNotes()
        adapter.updateData(updatedNotes)
        checkEmptyState(updatedNotes.isEmpty())
    }
}
