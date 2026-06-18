package com.example.divisionapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val inputA = findViewById<EditText>(R.id.inputA)
        val inputB = findViewById<EditText>(R.id.inputB)
        val btnDivide = findViewById<Button>(R.id.btnDivide)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnDivide.setOnClickListener {
            val textA = inputA.text.toString()
            val textB = inputB.text.toString()

            if (textA.isEmpty() || textB.isEmpty()) {
                tvResult.text = "Заповніть обидва поля"
                return@setOnClickListener
            }

            val a = textA.toDouble()
            val b = textB.toDouble()

            if (b == 0.0) {
                tvResult.text = "Помилка: ділення на нуль"
            } else {
                val result = a / b
                tvResult.text = "Результат: $a / $b = $result"
            }
        }
    }
}