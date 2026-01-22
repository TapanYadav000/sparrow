package com.opensociety.sparrow

import android.content.ContentValues
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CollegeDataActivity : AppCompatActivity() {
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var spinnerColleges: Spinner
    private lateinit var editTextCollegeName: EditText
    private lateinit var buttonSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_college_data)

        // Initialize views
        spinnerColleges = findViewById(R.id.spinner_colleges)
        editTextCollegeName = findViewById(R.id.edittext_college_name)
        buttonSave = findViewById(R.id.button_save)

        // Initialize database helper
        databaseHelper = DatabaseHelper(this)

        // Load colleges into spinner
        loadCollegeSpinner()

        // Set save button listener
        buttonSave.setOnClickListener {
            val selectedCollege = editTextCollegeName.text.toString().trim()

            if (selectedCollege.isEmpty()) {
                Toast.makeText(this, "Please enter a college name", Toast.LENGTH_SHORT).show()
            } else {
                saveCollegeName(selectedCollege)
            }
        }
    }

    private fun loadCollegeSpinner() {
        val collegeList = databaseHelper.getAllApprovedColleges()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, collegeList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerColleges.adapter = adapter

        spinnerColleges.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                editTextCollegeName.setText(collegeList[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }
    }

    private fun saveCollegeName(collegeName: String) {
        val db = databaseHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_NAME, collegeName)
            put(DatabaseHelper.COLUMN_APPROVED, 1) // Set approved to 1 by default
        }
        val newRowId = db.insert(DatabaseHelper.TABLE_COLLEGE, null, values)

        if (newRowId == -1L) {
            Toast.makeText(this, "Error saving college", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "College saved successfully", Toast.LENGTH_SHORT).show()
            loadCollegeSpinner() // Refresh spinner with the new college list
        }
    }
}
