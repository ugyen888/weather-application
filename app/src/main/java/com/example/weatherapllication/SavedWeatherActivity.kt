package com.example.weatherapllication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SavedWeatherActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_weather)

        databaseHelper = DatabaseHelper(this)

        recyclerView =
            findViewById(R.id.weatherRecyclerView)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        loadWeather()
    }

    private fun loadWeather() {

        val weatherList =
            databaseHelper.getAllWeather()

        val adapter = WeatherAdapter(
            weatherList,

            onEdit = { weather ->

                val intent = Intent(
                    this,
                    EditWeatherActivity::class.java
                )

                intent.putExtra(
                    "id",
                    weather.id
                )

                startActivity(intent)
            },

            onDelete = { weather ->

                val deleted =
                    databaseHelper.deleteWeather(weather.id)

                if (deleted) {

                    Toast.makeText(
                        this,
                        "Weather deleted",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadWeather()
                }
            }
        )

        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadWeather()
    }
}