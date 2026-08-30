package com.example.weatherapllication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditWeatherActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    private var weatherId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_weather)

        databaseHelper = DatabaseHelper(this)

        weatherId = intent.getIntExtra("id", -1)

        val location =
            findViewById<EditText>(R.id.editLocation)

        val temperature =
            findViewById<EditText>(R.id.editTemperature)

        val condition =
            findViewById<EditText>(R.id.editCondition)

        val humidity =
            findViewById<EditText>(R.id.editHumidity)

        val wind =
            findViewById<EditText>(R.id.editWind)

        val updateButton =
            findViewById<Button>(R.id.updateButton)

        val weather =
            databaseHelper.getWeather(weatherId)

        if (weather != null) {

            location.setText(weather.location)
            temperature.setText(weather.temperature)
            condition.setText(weather.condition)
            humidity.setText(weather.humidity)
            wind.setText(weather.windSpeed)
        }

        updateButton.setOnClickListener {

            if (location.text.isEmpty() ||
                temperature.text.isEmpty() ||
                condition.text.isEmpty() ||
                humidity.text.isEmpty() ||
                wind.text.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val updatedWeather = WeatherModel(
                id = weatherId,
                location = location.text.toString(),
                temperature = temperature.text.toString(),
                condition = condition.text.toString(),
                humidity = humidity.text.toString(),
                windSpeed = wind.text.toString()
            )

            val success =
                databaseHelper.updateWeather(updatedWeather)

            if (success) {

                Toast.makeText(
                    this,
                    "Weather updated successfully",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {

                Toast.makeText(
                    this,
                    "Update failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}