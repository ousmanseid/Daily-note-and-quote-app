package com.example.dailynotesquoteapp.activities

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.dailynotesquoteapp.R
import com.example.dailynotesquoteapp.database.DatabaseHelper
import com.example.dailynotesquoteapp.models.Note
import com.google.android.material.button.MaterialButton

class EditDeleteActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var btnUpdate: MaterialButton
    private lateinit var btnDelete: MaterialButton
    private lateinit var btnBack: ImageButton
    private lateinit var dbHelper: DatabaseHelper
    private var currentNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_delete)

        dbHelper = DatabaseHelper(this)

        etTitle = findViewById(R.id.et_edit_title)
        etContent = findViewById(R.id.et_edit_content)
        btnUpdate = findViewById(R.id.btn_update_note)
        btnDelete = findViewById(R.id.btn_delete_note)
        btnBack = findViewById(R.id.btn_back)

        // Retrieve note passed from the list activity
        @Suppress("DEPRECATION")
        currentNote = intent.getSerializableExtra("EXTRA_NOTE") as? Note

        if (currentNote == null) {
            Toast.makeText(this, "Error loading note.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Populate fields
        etTitle.setText(currentNote?.title)
        etContent.setText(currentNote?.content)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        btnUpdate.setOnClickListener {
            updateNote()
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun updateNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (!validateInput(title, content)) {
            return
        }

        currentNote?.let { note ->
            val result = dbHelper.updateNote(note.id, title, content)
            if (result > 0) {
                Toast.makeText(this, "Note updated successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to update note. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note? This action cannot be undone.")
            .setPositiveButton("Delete") { dialog, _ ->
                deleteNote()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun deleteNote() {
        currentNote?.let { note ->
            val result = dbHelper.deleteNote(note.id)
            if (result > 0) {
                Toast.makeText(this, "Note deleted successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to delete note. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateInput(title: String, content: String): Boolean {
        if (title.isEmpty()) {
            etTitle.error = "Title cannot be empty"
            etTitle.requestFocus()
            return false
        }
        if (title.length > 50) {
            etTitle.error = "Title is too long (max 50 chars)"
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
