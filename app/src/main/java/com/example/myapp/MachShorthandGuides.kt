package com.example.myapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class MachShorthandGuides : AppCompatActivity() {
    private val tableData = mutableListOf<List<String>>()
    private lateinit var tableLayout: TableLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_machshorthand_guides)

        val backToMachineShorthand = findViewById<ImageButton>(R.id.backToMachShorthandButton)
        backToMachineShorthand.setOnClickListener {
            val nextPage = Intent(this, MachineShorthand::class.java)
            startActivity(nextPage)
        }

        tableLayout = findViewById(R.id.combinationTable)
        val searchBar = findViewById<EditText>(R.id.searchBar)

        // Load CSV
        loadCsv()

        // Search bar
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterTable(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCsv() {
        try {
            val inputStream = assets.open("mach_shorthnd.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            var line: String?

            var isFirstRow = true // Skip the first row kase panggulo
            while (reader.readLine().also { line = it } != null) {
                if (isFirstRow) {
                    isFirstRow = false
                }
                val data = splitByLastComma(line!!)
                if (data.size >= 2) {
                    tableData.add(data)
                }
            }
            reader.close()

            // Sort the data alphabetically
            tableData.sortBy { it[0] }

            filterTable("") // Insert the data to table
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun splitByLastComma(input: String): List<String> {
        val lastCommaIndex = input.lastIndexOf(',')
        return if (lastCommaIndex != -1) {
            // Remove quotes from CSV File
            listOf(
                input.substring(0, lastCommaIndex).replace("\"", "").trim(),
                input.substring(lastCommaIndex + 1).replace("\"", "").trim()
            )
        }
        else {
            listOf(input.replace("\"", "").trim()) // Remove quotes and trim if no comma is found
        }
    }

    private fun filterTable(query: String) {
        tableLayout.removeAllViews() // Clear existing rows
        val filteredData = if (query.isEmpty()) {
            tableData
        }
        else {
            tableData.filter { it[0].contains(query, true) || it[1].contains(query, true) }
        }

        for (row in filteredData) {
            val tableRow = TableRow(this)

            // Word column
            val wordView = createTextView(row[0])
            tableRow.addView(wordView)

            // Kewy Combination column
            val combinationView = createTextView(row[1])
            tableRow.addView(combinationView)

            tableLayout.addView(tableRow)
        }
    }

    @SuppressLint("NewApi")
    private fun createTextView(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            this.setPadding(16, 16, 16, 16)
            this.textSize = 20f
            this.setTextColor(getColor(R.color.black))
            this.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
    }
}
