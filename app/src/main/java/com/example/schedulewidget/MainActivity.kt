package com.example.schedulewidget

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private val dayNames = arrayOf(
        "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"
    )
    private val dayConstants = arrayOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
        Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinner = findViewById<Spinner>(R.id.spinner_day)
        val editText = findViewById<EditText>(R.id.et_schedule)
        val btnSave = findViewById<Button>(R.id.btn_save)
        val prefs = getSharedPreferences("schedule_prefs", Context.MODE_PRIVATE)

        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dayNames)

        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val todayIndex = dayConstants.indexOf(today).coerceAtLeast(0)
        spinner.setSelection(todayIndex)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                val key = "day_${dayConstants[pos]}"
                editText.setText(prefs.getString(key, ""))
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnSave.setOnClickListener {
            val selectedDay = dayConstants[spinner.selectedItemPosition]
            prefs.edit().putString("day_$selectedDay", editText.text.toString()).apply()
            ScheduleWidget.updateAllWidgets(this)
            Toast.makeText(this, "Сохранено, виджет обновлён", Toast.LENGTH_SHORT).show()
        }
    }
}
