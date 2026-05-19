package com.example.dailynotesquoteapp.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dailynotesquoteapp.R
import com.example.dailynotesquoteapp.api.QuoteApiClient
import com.example.dailynotesquoteapp.models.Quote
import com.example.dailynotesquoteapp.utils.NetworkUtils
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class QuoteActivity : AppCompatActivity() {

    private lateinit var tvQuoteContent: TextView
    private lateinit var tvQuoteAuthor: TextView
    private lateinit var pbLoading: ProgressBar
    private lateinit var btnPrev: MaterialButton
    private lateinit var btnNext: MaterialButton
    private lateinit var btnBack: ImageButton

    // Navigable quote history states
    private val quoteHistory = ArrayList<Quote>()
    private var currentHistoryIndex = -1

    // Beautiful hardcoded list of offline fallback quotes in case there is no internet
    private val offlineQuotes = listOf(
        Quote("Act as if what you do makes a difference. It does.", "William James"),
        Quote("Success is not final, failure is not fatal: it is the courage to continue that counts.", "Winston Churchill"),
        Quote("Never bend your head. Always hold it high. Look the world straight in the eye.", "Helen Keller"),
        Quote("What you get by achieving your goals is not as important as what you become by achieving your goals.", "Zig Ziglar"),
        Quote("Believe you can and you're halfway there.", "Theodore Roosevelt"),
        Quote("Light tomorrow with today!", "Elizabeth Barrett Browning"),
        Quote("The limit of your present is not the limit of your possibilities.", "Unknown")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quote)

        tvQuoteContent = findViewById(R.id.tv_quote_content)
        tvQuoteAuthor = findViewById(R.id.tv_quote_author)
        pbLoading = findViewById(R.id.pb_loading_quote)
        btnPrev = findViewById(R.id.btn_prev_quote)
        btnNext = findViewById(R.id.btn_next_quote)
        btnBack = findViewById(R.id.btn_back)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        btnPrev.setOnClickListener {
            navigatePrevious()
        }

        btnNext.setOnClickListener {
            navigateNext()
        }

        // Restoring state if screen rotation occurred
        if (savedInstanceState != null) {
            @Suppress("UNCHECKED_CAST")
            val restoredHistory = savedInstanceState.getSerializable("KEY_QUOTE_HISTORY") as? ArrayList<Quote>
            val restoredIndex = savedInstanceState.getInt("KEY_HISTORY_INDEX", -1)
            
            if (restoredHistory != null && restoredIndex != -1 && restoredIndex < restoredHistory.size) {
                quoteHistory.clear()
                quoteHistory.addAll(restoredHistory)
                currentHistoryIndex = restoredIndex
                displayQuote(quoteHistory[currentHistoryIndex])
                updateNavigationButtons()
            } else {
                fetchNewQuote()
            }
        } else {
            // First time load
            fetchNewQuote()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Store quote list history and active index to survive orientation shifts
        outState.putSerializable("KEY_QUOTE_HISTORY", quoteHistory)
        outState.putInt("KEY_HISTORY_INDEX", currentHistoryIndex)
    }

    private fun navigatePrevious() {
        if (currentHistoryIndex > 0) {
            currentHistoryIndex--
            displayQuote(quoteHistory[currentHistoryIndex])
            updateNavigationButtons()
        }
    }

    private fun navigateNext() {
        // If we are scrolling forward but already fetched quotes in history, just navigate forward in list
        if (currentHistoryIndex < quoteHistory.size - 1) {
            currentHistoryIndex++
            displayQuote(quoteHistory[currentHistoryIndex])
            updateNavigationButtons()
        } else {
            // Otherwise, fetch a brand new quote
            fetchNewQuote()
        }
    }

    private fun fetchNewQuote() {
        // Toggle UI loading state
        setLoadingState(true)

        // Validate Internet Connectivity
        if (!NetworkUtils.isInternetAvailable(this)) {
            Toast.makeText(this, "Offline mode: showing local inspirational quote", Toast.LENGTH_SHORT).show()
            val randomQuote = offlineQuotes[Random.nextInt(offlineQuotes.size)]
            addQuoteToHistory(randomQuote)
            setLoadingState(false)
            return
        }

        // Query Quotable API asynchronously
        QuoteApiClient.fetchQuote { parsedQuote ->
            setLoadingState(false)
            if (parsedQuote != null) {
                addQuoteToHistory(parsedQuote)
            } else {
                Toast.makeText(this, "API request limit exceeded or server error. Using fallback.", Toast.LENGTH_SHORT).show()
                val randomQuote = offlineQuotes[Random.nextInt(offlineQuotes.size)]
                addQuoteToHistory(randomQuote)
            }
        }
    }

    private fun addQuoteToHistory(quote: Quote) {
        quoteHistory.add(quote)
        currentHistoryIndex = quoteHistory.size - 1
        displayQuote(quote)
        updateNavigationButtons()
    }

    private fun displayQuote(quote: Quote) {
        tvQuoteContent.text = "“${quote.content}”"
        tvQuoteAuthor.text = "- ${quote.author}"
    }

    private fun updateNavigationButtons() {
        // "Previous" button is active only if we are past the first quote in history
        btnPrev.isEnabled = currentHistoryIndex > 0
        btnNext.isEnabled = true
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            pbLoading.visibility = View.VISIBLE
            tvQuoteContent.visibility = View.INVISIBLE
            tvQuoteAuthor.visibility = View.INVISIBLE
            btnNext.isEnabled = false
            btnPrev.isEnabled = false
        } else {
            pbLoading.visibility = View.GONE
            tvQuoteContent.visibility = View.VISIBLE
            tvQuoteAuthor.visibility = View.VISIBLE
            updateNavigationButtons()
        }
    }
}
