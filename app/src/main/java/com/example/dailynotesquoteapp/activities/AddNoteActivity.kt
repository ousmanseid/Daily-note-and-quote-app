package com.example.dailynotesquoteapp.activities

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dailynotesquoteapp.R
import com.example.dailynotesquoteapp.database.DatabaseHelper
import com.google.android.material.button.MaterialButton

class AddNoteActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnBack: ImageButton
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        dbHelper = DatabaseHelper(this)

        etTitle = findViewById(R.id.et_note_title)
        etContent = findViewById(R.id.et_note_content)
        btnSave = findViewById(R.id.btn_save_note)
        btnBack = findViewById(R.id.btn_back)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        btnSave.setOnClickListener {
            saveNote()
        }
    }

    private fun saveNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (!validateInput(title, content)) {
            return
        }

        val result = dbHelper.saveNote(title, content)
        if (result != -1L) {
            Toast.makeText(this, "Note saved successfully!", Toast.LENGTH_SHORT).show()
            
            // Navigate directly to the NotesListActivity
            val intent = Intent(this, NotesListActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Failed to save note. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInput(title: String, content: String): Boolean {
        if (title.isEmpty()) {
            etTitle.error = "Title cannot be empty"
            etTitle.requestFocus()
            return false
        }
        if (content.isEmpty()) {
            etContent.error = "Content cannot be empty"
            etContent.requestFocus()
            return false
        }
        return true
    }
}
