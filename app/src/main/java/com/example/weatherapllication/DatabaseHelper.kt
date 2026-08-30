package com.example.weatherapllication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "WeatherDatabase", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE weather (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                location TEXT,
                temperature TEXT,
                condition TEXT,
                humidity TEXT,
                windSpeed TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS weather")
        onCreate(db)
    }

    fun insertWeather(weather: WeatherModel): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("location", weather.location)
            put("temperature", weather.temperature)
            put("condition", weather.condition)
            put("humidity", weather.humidity)
            put("windSpeed", weather.windSpeed)
        }

        val result = db.insert("weather", null, values)

        return result != -1L
    }

    fun getAllWeather(): ArrayList<WeatherModel> {

        val list = ArrayList<WeatherModel>()

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM weather ORDER BY id DESC",
            null
        )

        if (cursor.moveToFirst()) {

            do {

                list.add(
                    WeatherModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("location")
                        ),
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("temperature")
                        ),
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("condition")
                        ),
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("humidity")
                        ),
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("windSpeed")
                        )
                    )
                )

            } while (cursor.moveToNext())
        }

        cursor.close()

        return list
    }

    fun getWeather(id: Int): WeatherModel? {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM weather WHERE id = ?",
            arrayOf(id.toString())
        )

        var weather: WeatherModel? = null

        if (cursor.moveToFirst()) {

            weather = WeatherModel(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(
                    cursor.getColumnIndexOrThrow("location")
                ),
                cursor.getString(
                    cursor.getColumnIndexOrThrow("temperature")
                ),
                cursor.getString(
                    cursor.getColumnIndexOrThrow("condition")
                ),
                cursor.getString(
                    cursor.getColumnIndexOrThrow("humidity")
                ),
                cursor.getString(
                    cursor.getColumnIndexOrThrow("windSpeed")
                )
            )
        }

        cursor.close()

        return weather
    }

    fun updateWeather(weather: WeatherModel): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("location", weather.location)
            put("temperature", weather.temperature)
            put("condition", weather.condition)
            put("humidity", weather.humidity)
            put("windSpeed", weather.windSpeed)
        }

        val result = db.update(
            "weather",
            values,
            "id = ?",
            arrayOf(weather.id.toString())
        )

        return result > 0
    }

    fun deleteWeather(id: Int): Boolean {

        val db = writableDatabase

        val result = db.delete(
            "weather",
            "id = ?",
            arrayOf(id.toString())
        )

        return result > 0
    }
}