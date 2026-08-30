package com.example.weatherapllication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WeatherAdapter(
    private val weatherList: ArrayList<WeatherModel>,
    private val onEdit: (WeatherModel) -> Unit,
    private val onDelete: (WeatherModel) -> Unit
) : RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {

    class WeatherViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val location: TextView =
            itemView.findViewById(R.id.itemLocation)

        val temperature: TextView =
            itemView.findViewById(R.id.itemTemperature)

        val condition: TextView =
            itemView.findViewById(R.id.itemCondition)

        val humidity: TextView =
            itemView.findViewById(R.id.itemHumidity)

        val wind: TextView =
            itemView.findViewById(R.id.itemWind)

        val edit: Button =
            itemView.findViewById(R.id.editButton)

        val delete: Button =
            itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WeatherViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_weather,
                parent,
                false
            )

        return WeatherViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WeatherViewHolder,
        position: Int
    ) {

        val weather = weatherList[position]

        holder.location.text = weather.location
        holder.temperature.text =
            "Temperature: ${weather.temperature}"

        holder.condition.text =
            "Condition: ${weather.condition}"

        holder.humidity.text =
            "Humidity: ${weather.humidity}"

        holder.wind.text =
            "Wind: ${weather.windSpeed}"

        holder.edit.setOnClickListener {
            onEdit(weather)
        }

        holder.delete.setOnClickListener {
            onDelete(weather)
        }
    }

    override fun getItemCount(): Int {
        return weatherList.size
    }
}