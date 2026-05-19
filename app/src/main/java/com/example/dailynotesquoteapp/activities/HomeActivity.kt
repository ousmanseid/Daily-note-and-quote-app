package com.example.dailynotesquoteapp.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.dailynotesquoteapp.R

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val cardViewNotes = findViewById<CardView>(R.id.card_view_notes)
        val cardAddNote = findViewById<CardView>(R.id.card_add_note)
        val cardViewQuote = findViewById<CardView>(R.id.card_view_quote)

        cardViewNotes.setOnClickListener {
            val intent = Intent(this, NotesListActivity::class.java)
            startActivity(intent)
        }

        cardAddNote.setOnClickListener {
            val intent = Intent(this, AddNoteActivity::class.java)
            startActivity(intent)
        }

        cardViewQuote.setOnClickListener {
            val intent = Intent(this, QuoteActivity::class.java)
            startActivity(intent)
        }
    }
}
