package com.example.randomchat.phoneauthfragment

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.randomchat.R
import com.example.randomchat.Utils
import com.example.randomchat.authactivity.GoogleAuthActivity
import com.example.randomchat.activity.MainActivity
import com.example.randomchat.databinding.FragmentSplashBinding
import com.example.randomchat.intro.UserNameActivity
import com.example.randomchat.viewmodel.AuthPhone
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {
    private lateinit var binding: FragmentSplashBinding
    private val viewModel: AuthPhone by viewModels()
    private lateinit var databaseReference: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSplashBinding.inflate(layoutInflater)
        setStatusBarColor()

        // Get Firebase database reference
        lifecycleScope.launch {
            databaseReference = FirebaseDatabase.getInstance().reference.child("Users").child("UserInfo")
        }
        // Delayed execution to show splash screen
        Handler(Looper.getMainLooper()).postDelayed({

            // Use lifecycleScope to safely launch coroutine in Fragment
            lifecycleScope.launch{
                // Check if user is logged in
                if (FirebaseAuth.getInstance().currentUser != null) {
                    // User is logged in, check if username exists in Firebase
                    checkUsernameExists()
                } else {
                    // User is not logged in, navigate to GoogleAuthActivity or any other auth activity
                    startActivity(Intent(requireActivity(), GoogleAuthActivity::class.java))
                    requireActivity().finish()
                }
            }

        }, 1000) // Delay for 1.5 seconds

        return binding.root
    }

    private fun checkUsernameExists() {
        val user = FirebaseAuth.getInstance().currentUser?.uid
        val userRef = databaseReference.child(user ?: "")
        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    // Username exists in Firebase
                    val username = snapshot.child("Name").child("userName").getValue(String::class.java)
                    if (!username.isNullOrBlank()) {
                        Utils.showToast(requireContext(), "Username found: $username")
                        startActivity(Intent(requireActivity(), MainActivity::class.java))
                        requireActivity().finish()
                    } else {
                        // Username is blank or null
                        navigateToUserNameActivity()
                    }
                } else {
                    // Username does not exist in Firebase
                    navigateToAuthActivity()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Utils.showToast(requireContext(), "Failed to read username: ${error.message}")
                navigateToUserNameActivity()
            }
        })
    }

    private fun navigateToUserNameActivity() {
        Utils.showToast(requireContext(), "Username not found")
        startActivity(Intent(requireActivity(), UserNameActivity::class.java))
        requireActivity().finish()
    }
    private fun navigateToAuthActivity() {
        Utils.showToast(requireContext(), "Username not found")
        startActivity(Intent(requireActivity(), GoogleAuthActivity::class.java))
        requireActivity().finish()
    }

    private fun setStatusBarColor() {
        activity?.window?.apply {
            val statusBarColors = ContextCompat.getColor(requireContext(), R.color.pink)
            statusBarColor = statusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }
}
