package com.example.mobiltjava24kevinluapiintegrationv5

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject
import android.text.Editable
import android.text.TextWatcher
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import android.Manifest

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

var locationText: EditText? = null

/**
 * A simple [Fragment] subclass.
 * Use the [weather.newInstance] factory method to
 * create an instance of this fragment.
 */
class weather : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private var notificationPending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_weather, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        var lat: Double? = null
        var lon: Double? = null
        locationText = view.findViewById<EditText>(R.id.locationInput)
        createNotificationChannel()

        locationText?.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Optional: code before text changes
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // This runs *as* the text is changing
                fetchWeather(locationText!!.text.toString())
            }


            private fun fetchWeather(location: String) {
                var locationUrl = "https://api.openweathermap.org/geo/1.0/direct?q=$location&limit=5&appid=997aafc7de5b3495febe8a634ca250b1"
                val rq: RequestQueue = Volley.newRequestQueue( /* context = */ requireContext())
                var temperature = view.findViewById<TextView>(R.id.temperature)
                var location = view.findViewById<TextView>(R.id.locationName)
                var request = StringRequest(
                    Request.Method.GET, locationUrl,
                    { res ->
                        try{
                            val jsonArray = JSONArray(res)
                            val firstObj = jsonArray.getJSONObject(0)
                            lat = firstObj.getDouble("lat")
                            lon = firstObj.getDouble("lon")
                            Log.d("Weather", "Latitude: $lat, Longitude: $lon")
                            val weatherUrl = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=997aafc7de5b3495febe8a634ca250b1&units=metric"
                            val weatherRequest = StringRequest(
                                Request.Method.GET, weatherUrl,
                                { weatherRes -> try {
                                    val weatherObj = JSONObject(weatherRes)
                                    val name = weatherObj.getString("name")
                                    location.setText(name)
                                    val main = weatherObj.getJSONObject("main")
                                    val temp = main.getDouble("temp")
                                    temperature.setText("Temperature: " + temp + "℃")
                                    checkAndRequestNotificationPermission()
                                    val feelsLike = main.getDouble("feels_like")

                                    var pressure = view.findViewById<TextView>(R.id.pressure)
                                    if (showPressure) {
                                        pressure.visibility = VISIBLE
                                        val pressureValue = weatherObj.getJSONObject("main").getInt("pressure")
                                        Log.d("Weather", "Pressure: $pressure hPa")
                                        pressure.setText("Pressure: " + pressureValue + " hpa")
                                    }else{
                                        pressure.visibility = GONE
                                    }

                                    var minMax = view.findViewById<TextView>(R.id.minMax)
                                    if (showTempMinMax) {
                                        minMax.visibility = VISIBLE
                                        val minValue = weatherObj.getJSONObject("main").getInt("temp_min")
                                        Log.d("Weather", "Min Value: $minValue ℃")
                                        val maxValue = weatherObj.getJSONObject("main").getInt("temp_max")
                                        Log.d("Weather", "Max Value: $maxValue ℃")
                                        minMax.setText("Min temp: " + minValue + " ℃ Max temp: " + maxValue + " ℃")
                                    }else{
                                        minMax.visibility = GONE
                                    }

                                    var humidity = view.findViewById<TextView>(R.id.humidity)
                                    if (showHumidity) {
                                        humidity.visibility = VISIBLE
                                        val humidityValue = weatherObj.getJSONObject("main").getInt("humidity")
                                        Log.d("Weather", "Humidity: $humidityValue hPa")
                                        humidity.setText("Humidity: " + humidityValue + " %")
                                    }else{
                                        humidity.visibility = GONE
                                    }

                                    var wind = view.findViewById<TextView>(R.id.wind)
                                    if (showWind) {
                                        wind.visibility = VISIBLE
                                        val windValue = weatherObj.getJSONObject("wind").getInt("speed")
                                        Log.d("Weather", "Wind: $windValue m/s")
                                        wind.setText("Wind: " + windValue + " m/s")
                                    }else{
                                        wind.visibility = GONE
                                    }

                                    Log.d("Weather", "Temp: $temp°C, Feels like: $feelsLike°C")

                                } catch (e: Exception) {
                                    Log.e("Weather", "Weather JSON Parse Error: ${e.message}")
                                }}, { err -> }
                            )
                            rq.add(weatherRequest)


                        } catch(e:Exception){
                            Log.e("Weather", "JSON Parsing Error: ${e.message}")

                        }
                        Log.d("Weather", res.toString()) },
                    { err -> Log.e("Weather", err.toString()) }
                )

                rq.add(request)


            }

            override fun afterTextChanged(s: Editable?) {
                // This runs *after* the text has changed
                val input = s.toString()
                Log.d("EditTextChange", "User typed: $input")
            }

            val prefs = requireContext().getSharedPreferences("weather_settings", Context.MODE_PRIVATE)
            val showTempMinMax = prefs.getBoolean("show_temp_min_max", false)
            val showPressure = prefs.getBoolean("show_pressure", false)
            val showHumidity = prefs.getBoolean("show_humidity", false)
            val showWind = prefs.getBoolean("show_wind", false)
        })



    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "WeatherChannel"
            val descriptionText = "Shows weather updates"
            val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
            val channel = android.app.NotificationChannel("my_channel_id", name, importance).apply {
                description = descriptionText
            }

            val notificationManager: android.app.NotificationManager =
                requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                sendNotification(requireContext())
            } else if (!notificationPending) {
                notificationPending = true
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            sendNotification(requireContext()) // No need to check for older Android versions
        }
    }

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                sendNotification(requireContext())
            } else {
                Toast.makeText(requireContext(), "Notification permission denied", Toast.LENGTH_SHORT).show()
            }
            notificationPending = false
        }


    private fun sendNotification(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, "my_channel_id")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Add your own icon
            .setContentTitle("Data from API fetched")
            .setContentText("Weather from ${locationText?.text.toString()} is fetched")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            @Suppress("MissingPermission")
            with(NotificationManagerCompat.from(context)) {
                notify(1001, builder.build())
            }
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment weather.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            weather().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}