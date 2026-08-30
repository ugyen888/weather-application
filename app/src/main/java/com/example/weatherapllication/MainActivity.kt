package com.example.weatherapllication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPreferences: android.content.SharedPreferences

    private lateinit var locationText: TextView
    private lateinit var temperatureText: TextView
    private lateinit var conditionText: TextView
    private lateinit var humidityText: TextView
    private lateinit var windText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var unitSwitch: SwitchCompat
    private lateinit var citySearchEdit: android.widget.EditText

    private var currentWeather: WeatherModel? = null

    private val apiKey = BuildConfig.OPENWEATHER_API_KEY

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocation =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION]
                    ?: false

            val coarseLocation =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION]
                    ?: false

            if (fineLocation || coarseLocation) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission is required to get weather",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is logged in
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        databaseHelper = DatabaseHelper(this)
        sharedPreferences = getSharedPreferences("WeatherPrefs", MODE_PRIVATE)

        locationText = findViewById(R.id.locationText)
        temperatureText = findViewById(R.id.temperatureText)
        conditionText = findViewById(R.id.conditionText)
        humidityText = findViewById(R.id.humidityText)
        windText = findViewById(R.id.windText)
        progressBar = findViewById(R.id.progressBar)
        unitSwitch = findViewById(R.id.unitSwitch)
        citySearchEdit = findViewById(R.id.citySearchEdit)

        // Load unit preference
        val isFahrenheit = sharedPreferences.getBoolean("isFahrenheit", false)
        unitSwitch.isChecked = isFahrenheit

        unitSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("isFahrenheit", isChecked).apply()
            checkLocationPermission()
        }

        val refreshButton = findViewById<Button>(R.id.refreshButton)
        val saveButton = findViewById<Button>(R.id.saveButton)
        val savedButton = findViewById<Button>(R.id.savedButton)
        val shareButton = findViewById<Button>(R.id.shareButton)
        val logoutButton = findViewById<Button>(R.id.logoutButton)
        val searchButton = findViewById<Button>(R.id.searchButton)

        refreshButton.setOnClickListener {
            checkLocationPermission()
        }

        searchButton.setOnClickListener {
            val city = citySearchEdit.text.toString().trim()
            if (city.isNotEmpty()) {
                getWeatherByCity(city)
            } else {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }

        saveButton.setOnClickListener {
            saveWeather()
        }

        savedButton.setOnClickListener {
            startActivity(
                Intent(this, SavedWeatherActivity::class.java)
            )
        }

        shareButton.setOnClickListener {
            shareWeather()
        }

        logoutButton.setOnClickListener {

            FirebaseAuth.getInstance().signOut()

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

            finish()
        }

        checkLocationPermission()
    }

    private fun checkLocationPermission() {

        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            getCurrentLocation()
        } else {

            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocation() {

        if (!isInternetAvailable()) {

            Toast.makeText(
                this,
                "No internet connection",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val hasPermission =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            return
        }

        progressBar.visibility = ProgressBar.VISIBLE

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    getWeather(
                        location.latitude,
                        location.longitude
                    )

                } else {

                    progressBar.visibility = ProgressBar.GONE

                    Toast.makeText(
                        this,
                        "Unable to retrieve current location",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener {

                progressBar.visibility = ProgressBar.GONE

                Toast.makeText(
                    this,
                    "Location error",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun getWeatherByCity(cityName: String) {

        if (!isInternetAvailable()) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_LONG).show()
            return
        }

        progressBar.visibility = ProgressBar.VISIBLE

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApiService::class.java)

        val isFahrenheit = sharedPreferences.getBoolean("isFahrenheit", false)
        val units = if (isFahrenheit) "imperial" else "metric"

        api.getWeatherByCity(
            cityName,
            apiKey,
            units
        ).enqueue(object : Callback<WeatherResponse> {

            override fun onResponse(
                call: Call<WeatherResponse>,
                response: Response<WeatherResponse>
            ) {
                handleWeatherResponse(response)
            }

            override fun onFailure(
                call: Call<WeatherResponse>,
                t: Throwable
            ) {
                progressBar.visibility = ProgressBar.GONE
                Toast.makeText(this@MainActivity, "Weather API error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun getWeather(
        latitude: Double,
        longitude: Double
    ) {

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApiService::class.java)

        val isFahrenheit = sharedPreferences.getBoolean("isFahrenheit", false)
        val units = if (isFahrenheit) "imperial" else "metric"

        api.getWeather(
            latitude,
            longitude,
            apiKey,
            units
        ).enqueue(object : Callback<WeatherResponse> {

            override fun onResponse(
                call: Call<WeatherResponse>,
                response: Response<WeatherResponse>
            ) {
                handleWeatherResponse(response)
            }

            override fun onFailure(
                call: Call<WeatherResponse>,
                t: Throwable
            ) {

                progressBar.visibility = ProgressBar.GONE

                Toast.makeText(
                    this@MainActivity,
                    "Weather API error: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun handleWeatherResponse(response: Response<WeatherResponse>) {
        progressBar.visibility = ProgressBar.GONE

        val isFahrenheit = sharedPreferences.getBoolean("isFahrenheit", false)
        val unitLabel = if (isFahrenheit) "°F" else "°C"
        val windLabel = if (isFahrenheit) "mph" else "m/s"

        if (response.isSuccessful && response.body() != null) {

            val data = response.body()!!

            val weather = WeatherModel(
                location = data.name,
                temperature = "${data.main.temp} $unitLabel",
                condition = data.weather[0].description,
                humidity = "${data.main.humidity}%",
                windSpeed = "${data.wind.speed} $windLabel"
            )

            currentWeather = weather

            locationText.text = weather.location
            temperatureText.text = weather.temperature
            conditionText.text = weather.condition
            humidityText.text = "Humidity: ${weather.humidity}"
            windText.text = "Wind: ${weather.windSpeed}"

        } else {
            Toast.makeText(
                this@MainActivity,
                "Failed to retrieve weather",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun saveWeather() {

        val weather = currentWeather

        if (weather == null) {

            Toast.makeText(
                this,
                "No weather information to save",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val success = databaseHelper.insertWeather(weather)

        if (success) {

            Toast.makeText(
                this,
                "Weather saved successfully",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Toast.makeText(
                this,
                "Failed to save weather",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun shareWeather() {

        val weather = currentWeather

        if (weather == null) {

            Toast.makeText(
                this,
                "No weather information available",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val message = """
            Weather Information
            
            Location: ${weather.location}
            Temperature: ${weather.temperature}
            Condition: ${weather.condition}
            Humidity: ${weather.humidity}
            Wind Speed: ${weather.windSpeed}
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND)

        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, message)

        startActivity(
            Intent.createChooser(
                intent,
                "Share Weather"
            )
        )
    }

    private fun isInternetAvailable(): Boolean {

        val connectivityManager =
            getSystemService(CONNECTIVITY_SERVICE)
                    as ConnectivityManager

        val network =
            connectivityManager.activeNetwork ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)
                ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        )
    }
}