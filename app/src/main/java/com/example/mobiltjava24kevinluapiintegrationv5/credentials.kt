package com.example.mobiltjava24kevinluapiintegrationv5

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [credentials.newInstance] factory method to
 * create an instance of this fragment.
 */
class credentials : Fragment() {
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
        return inflater.inflate(R.layout.fragment_credentials, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val saveBtn = view.findViewById<Button>(R.id.button7)
        val firstName = view.findViewById<EditText>(R.id.editTextText2)
        val lastName = view.findViewById<EditText>(R.id.editTextText3)

        val db = Firebase.firestore
        val user = FirebaseAuth.getInstance().currentUser
        val uid = user?.uid

        loadFromDB(db,firstName, lastName, uid)


        saveBtn.setOnClickListener {

            val strFirstName = firstName.text.toString()
            val strLastName = lastName.text.toString()

            val userData = hashMapOf(
                "First name" to strFirstName,
                "Last name" to strLastName,
            )
            db.collection("weatherUsers").document(uid!!)
                .set(userData)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "User data saved", Toast.LENGTH_SHORT).show()
                    Log.d("Firestore", "DocumentSnapshot successfully written!")
                }
                .addOnFailureListener { e ->
                    Log.w("Firestore", "Error writing document", e)
                    Toast.makeText(requireContext(), "Failed to save user data", Toast.LENGTH_SHORT).show()
                }
        }

    }

    private fun loadFromDB(
        db: FirebaseFirestore, firstName: EditText,
        lastName: EditText, uid: String?
    ) {
        db.collection("weatherUsers").document(uid!!)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val fname = document.getString("First name")
                    val lname = document.getString("Last name")
                    firstName.setText(fname ?: "")
                    lastName.setText(lname ?: "")
                }
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Error fetching user data", e)
            }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment credentials.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            credentials().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}