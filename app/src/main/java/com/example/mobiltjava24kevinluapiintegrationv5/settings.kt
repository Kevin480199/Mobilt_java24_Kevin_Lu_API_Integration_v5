package com.example.mobiltjava24kevinluapiintegrationv5

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Switch
import androidx.navigation.fragment.findNavController
import com.google.android.material.switchmaterial.SwitchMaterial

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [settings.newInstance] factory method to
 * create an instance of this fragment.
 */
class settings : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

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
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        val switch1 = view.findViewById<SwitchMaterial>(R.id.switch1)
        val switch2 = view.findViewById<SwitchMaterial>(R.id.switch2)
        val switch3 = view.findViewById<SwitchMaterial>(R.id.switch3)
        val switch4 = view.findViewById<SwitchMaterial>(R.id.switch4)

        val sharedPrefs = requireContext().getSharedPreferences("weather_settings", Context.MODE_PRIVATE)

        // Load previous values
        switch1.isChecked = sharedPrefs.getBoolean("show_temp_min_max", false)
        switch2.isChecked = sharedPrefs.getBoolean("show_pressure", false)
        switch3.isChecked = sharedPrefs.getBoolean("show_humidity", false)
        switch4.isChecked = sharedPrefs.getBoolean("show_wind", false)

        // Save values on toggle
        switch1.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean("show_temp_min_max", isChecked).apply()
        }

        switch2.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean("show_pressure", isChecked).apply()
        }

        switch3.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean("show_humidity", isChecked).apply()
        }

        switch4.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean("show_wind", isChecked).apply()
        }



        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment settings.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            settings().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}