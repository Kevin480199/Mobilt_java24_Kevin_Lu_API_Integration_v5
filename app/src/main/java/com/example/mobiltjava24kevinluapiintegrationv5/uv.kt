package com.example.mobiltjava24kevinluapiintegrationv5

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class uv : Fragment() {

    private var locationText: EditText? = null
    private var lat: Double? = null
    private var lon: Double? = null

    private val OPENUV_API_KEY = "openuv-1fsgzhrmffgc15u-io" // Replace with your actual key

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_uv, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        locationText = view.findViewById(R.id.editTextText4)

        locationText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                fetchUV(locationText!!.text.toString(), view)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun fetchUV(location: String, view: View) {
        val locationUrl =
            "https://api.openweathermap.org/geo/1.0/direct?q=$location&limit=1&appid=997aafc7de5b3495febe8a634ca250b1"
        val rq: RequestQueue = Volley.newRequestQueue(requireContext())
        val uvLabel = view.findViewById<TextView>(R.id.UV)
        val uvMaxLabel = view.findViewById<TextView>(R.id.UVMax)
        val ozoneLabel = view.findViewById<TextView>(R.id.Ozone)

        val locationRequest = StringRequest(
            Request.Method.GET, locationUrl,
            { res ->
                try {
                    val jsonArray = JSONArray(res)
                    if (jsonArray.length() > 0) {
                        val firstObj = jsonArray.getJSONObject(0)
                        lat = firstObj.getDouble("lat")
                        lon = firstObj.getDouble("lon")
                        Log.d("Location", "Lat: $lat, Lon: $lon")

                        val uvUrl = "https://api.openuv.io/api/v1/uv?lat=$lat&lng=$lon"

                        val uvRequest = object : StringRequest(
                            Method.GET, uvUrl,
                            { uvRes ->
                                try {
                                    val uvObject = JSONObject(uvRes)
                                    val uv = uvObject.getJSONObject("result").getDouble("uv")
                                    uvLabel.text = "UV Index: $uv mW/cm2"
                                    val maxuv = uvObject.getJSONObject("result").getDouble("uv_max")
                                    uvMaxLabel.text = "Max UV Index: $maxuv mW/cm2"
                                    val ozone = uvObject.getJSONObject("result").getDouble("ozone")
                                    ozoneLabel.text = "Ozone levels: $ozone DU"
                                    Log.d("UV", "UV Index: $uv")
                                } catch (e: Exception) {
                                    Log.e("UV", "Parsing error: ${e.message}")
                                    uvLabel.text = "UV data error"
                                }
                            },
                            { err ->
                                Log.e("UV", "Request failed: ${err.message}")
                                uvLabel.text = "Failed to get UV"
                            }
                        ) {
                            override fun getHeaders(): MutableMap<String, String> {
                                val headers = HashMap<String, String>()
                                headers["x-access-token"] = OPENUV_API_KEY
                                return headers
                            }
                        }

                        rq.add(uvRequest)
                    } else {
                        uvLabel.text = "Location not found"
                    }
                } catch (e: Exception) {
                    Log.e("Geocoding", "Parse error: ${e.message}")
                    uvLabel.text = "Failed to parse location"
                }
            },
            { err ->
                Log.e("Geocoding", "Request error: ${err.message}")
                uvLabel.text = "Failed to fetch location"
            }
        )

        rq.add(locationRequest)
    }
}
