package com.example.schedulewidget

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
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

    private val colorNames = arrayOf("Чёрный", "Тёмно-серый", "Тёмно-синий", "Тёмно-зелёный", "Бордовый", "Фиолетовый")
    private val colorHexes = arrayOf("#121212", "#263238", "#0D253F", "#1B3B2B", "#3E1B24", "#2A1B3D")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinner = findViewById<Spinner>(R.id.spinner_day)
        val editText = findViewById<EditText>(R.id.et_schedule)
        val spinnerColor = findViewById<Spinner>(R.id.spinner_bg_color)
        val seekAlpha = findViewById<SeekBar>(R.id.seek_alpha)
        val tvAlpha = findViewById<TextView>(R.id.tv_alpha_label)
        val btnSave = findViewById<Button>(R.id.btn_save)
        val prefs = getSharedPreferences("schedule_prefs", Context.MODE_PRIVATE)

        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dayNames)
        spinnerColor.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, colorNames)

        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val todayIndex = dayConstants.indexOf(today).coerceAtLeast(0)
        spinner.setSelection(todayIndex)

        val savedHex = prefs.getString("bg_color", "#121212")
        val savedColorIndex = colorHexes.indexOf(savedHex).coerceAtLeast(0)
        spinnerColor.setSelection(savedColorIndex)

        val savedAlpha = prefs.getInt("bg_alpha", 85)
        seekAlpha.progress = savedAlpha
        tvAlpha.text = "Непрозрачность фона: $savedAlpha%"

        seekAlpha.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvAlpha.text = "Непрозрачность фона: $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                val key = "day_${dayConstants[pos]}"
                editText.setText(prefs.getString(key, ""))
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnSave.setOnClickListener {
            val selectedDay = dayConstants[spinner.selectedItemPosition]
            val selectedHex = colorHexes[spinnerColor.selectedItemPosition]
            prefs.edit()
                .putString("day_$selectedDay", editText.text.toString())
                .putString("bg_color", selectedHex)
                .putInt("bg_alpha", seekAlpha.progress)
                .apply()
            ScheduleWidget.updateAllWidgets(this)
            Toast.makeText(this, "Сохранено, виджет обновлён", Toast.LENGTH_SHORT).show()
        }
    }
}
