package com.example.todolist

import android.os.Bundle
import android.widget.Adapter
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var addButton: Button
    private lateinit var inputText: EditText
    private lateinit var listview: ListView

    var todoItems = ArrayList<String>()
//    private lateinit var adapter: ArrayAdapter<String>

    var fileHelper = FileHelper()
    override fun onCreate(savedInstanceState: Bundle?) {
        // dont care about this
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Performance action
        addButton = findViewById(R.id.button)
        inputText = findViewById(R.id.editText)
        listview = findViewById(R.id.listview)

        todoItems = fileHelper.readData(this)
        var arrayAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_expandable_list_item_1,
            android.R.id.text1,
            todoItems
        )
        listview.adapter = arrayAdapter

        addButton.setOnClickListener {
            val text = inputText.text.toString().trim()
            if (text.isNotEmpty()) {
                todoItems.add(text)
                fileHelper.writeData(todoItems, this)
                arrayAdapter.notifyDataSetChanged()
                inputText.text.clear()
            }
        }
    }
}

