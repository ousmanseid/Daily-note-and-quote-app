package com.example.dailynotesquoteapp.api

import android.os.Handler
import android.os.Looper
import com.example.dailynotesquoteapp.models.Quote
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

object QuoteApiClient {

    private const val API_URL = "https://api.quotable.io/random"
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun fetchQuote(callback: (Quote?) -> Unit) {
        executor.execute {
            val result = try {
                val url = URL(API_URL)
                val urlConnection = url.openConnection() as HttpURLConnection
                urlConnection.requestMethod = "GET"
                urlConnection.connectTimeout = 8000
                urlConnection.readTimeout = 8000
                urlConnection.setRequestProperty("Accept", "application/json")

                val responseCode = urlConnection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(urlConnection.inputStream))
                    val response = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()
                    parseQuoteData(response.toString())
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            mainHandler.post {
                callback(result)
            }
        }
    }

    fun parseQuoteData(jsonString: String): Quote? {
        return try {
            val jsonObject = JSONObject(jsonString)
            val content = jsonObject.getString("content")
            val author = jsonObject.getString("author")
            Quote(content, author)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
