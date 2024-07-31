package com.example.randomchat.phoneauthfragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.randomchat.models.Users
import com.example.randomchat.Utils
import com.example.randomchat.activity.MainActivity
import com.example.randomchat.databinding.FragmentOTPBinding
import com.example.randomchat.intro.UserNameActivity
import com.example.randomchat.viewmodel.AuthPhone
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
//fragment ko extend krke requiredContext() use krkste ho aur jaha recieve krrhe ho waha pr context
//pass krdo function argument mei aur use krlo context jaha bhi required h jaise taost dikahne mei

//                                Main activity
//                                    |
//                     otp.xml<--OTPfragment-->viewmodel
//                                    |
//                                    SignInfragment

class OTPFragment :  Fragment() {
    private val viewModel: AuthPhone by viewModels()
    private lateinit var binding: FragmentOTPBinding
    private lateinit var userNumber: String
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOTPBinding.inflate(layoutInflater)
        lifecycleScope.launch {
            getUserNumber()
        }
        customizeOtp()
        sendOtp()
        lifecycleScope.launch {
            database = Firebase.database.reference.child("Users").child("UserInfo")
        }
        onLoginClick()
        auth = Firebase.auth
        return binding.root
    }
    private fun onLoginClick() {
        binding.btnLogin.setOnClickListener{
//            Utils.showDialog(requireContext(), "Signing you...")
            val editTexts = arrayOf(binding.etOtp1,binding.etOtp2,binding.etOtp3,binding.etOtp4,binding.etOtp5,binding.etOtp6)
            val otp = editTexts.joinToString("") {
                it.text.toString()
            }
            if(otp.length < editTexts.size){
                Utils.hideDialog()
                Utils.showToast(requireContext(), "Please enter right otp")
            }
            else{
                editTexts.forEach { it.text?.clear() ; it.clearFocus() }
                verifyOtp(otp)
            }
        }
    }

private fun verifyOtp(otp: String) {
    val user = Users(uid = null, userPhoneNumber = userNumber, status = true)

    viewModel.signInWithPhoneAuthCredential(requireContext(), otp, userNumber, user)
    lifecycleScope.launch {
        delay(500) // 500 milliseconds delay, adjust as needed
        Utils.showDialog(requireContext(), "Signing you...")
        viewModel.isSignedInSuccess.collect { success ->
            if (success) {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val userRef = database.child(currentUser.uid).child("Name").child("userName")
                    userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            if (snapshot.exists()) {
                                val username = snapshot.getValue(String::class.java)
                                println("Username exists: $username")
                                if (username != null) {
                                    binding.etOtp1.requestFocus()
                                    val intent = Intent(requireContext(), MainActivity::class.java)
                                    startActivity(intent)

                                } else {
                                    // Username does not exist or is blank/null
                                    val intent = Intent(requireContext(), UserNameActivity::class.java)
                                    startActivity(intent)
                                }
                                requireActivity().finish()
                            } else {
                                // Username does not exist for the authenticated user
                                val intent = Intent(requireContext(), UserNameActivity::class.java)
                                startActivity(intent)
                                requireActivity().finish()
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {
                            println("Failed to read username: ${error.message}")
                        }
                    })
                } else {
                    // Handle scenario where currentUser is null
                    // This case should ideally not happen if signInWithPhoneAuthCredential was successful
                }
            }
            else {
                // Handle sign-in failure scenario
                binding.etOtp1.requestFocus()
            }
        }
    }
}

    private fun sendOtp() {
        Utils.showDialog(requireContext(), "Sending OTP...")
        viewModel.sendOTP(userNumber , requireActivity())
        viewModel.apply {
            sendOTP(userNumber,requireActivity())
            lifecycleScope.launch {
                otpSent.collect{
                    if(it){
                        Utils.hideDialog()
                        Utils.showToast(requireContext(), "OTP sent..")
                    }
                }
            }

        }
    }
    private fun customizeOtp() {
        val editTexts = arrayOf(binding.etOtp1,binding.etOtp2,binding.etOtp3,binding.etOtp4,binding.etOtp5,binding.etOtp6)
        for(i in editTexts.indices){
            editTexts[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun afterTextChanged(s: Editable?) {
                    if(s?.length == 1){
                        if(i< editTexts.size-1){
                            editTexts[i+1].requestFocus()
                        }

                    }
                    else if (s?.length==0) {
                        if(i>0){
                            editTexts[i-1].requestFocus()
                        }
                    }
                }

            })
        }
    }
    private fun getUserNumber() {
        val bundle = arguments
        userNumber = bundle?.getString("number").toString()
        binding.tvUserNumber.text = userNumber
    }

}



//    private fun verifyOtp(otp : String) {
//        val user = Users(uid=null, userPhoneNumber = userNumber , status = true)
//
//        viewModel.signInWithPhoneAuthCredential(requireContext(),otp,userNumber,user)
//        lifecycleScope.launch {
//            viewModel.isSignedInSuccess.collect{
//                if(it){
//                    binding.etOtp1.requestFocus()
//                    Utils.hideDialog()
//                    Utils.showToast(requireContext(), "Logged In...")
//                    startActivity(Intent(requireActivity() , UserNameActivity::class.java))
//                    requireActivity().finish()
//                }
//                else{
//                    binding.etOtp1.requestFocus()
//
//                }
//            }
//        }
//
////        if (currentUser != null) {
////            val user = Users(uid = null, userPhoneNumber = userNumber, status = true)
////            val userRef = database.child(currentUser.uid).child("Name").child("userName")
////            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
////                override fun onDataChange(snapshot: DataSnapshot) {
////
////                    if (snapshot.exists()) {
////                        val username = snapshot.getValue(String::class.java)
////                        println("Username exists: $username")
////                        if (username!=null) {
////                            // Username exists for the given UID
////                            val usernameactivity = Intent(requireContext(), MainActivity::class.java)
////                            startActivity(usernameactivity)
////                            println("Username exists: $username")
////                        } else {
////                            val usernameactivity = Intent(requireContext(), UserNameActivity::class.java)
////                            startActivity(usernameactivity)
////                            // Username exists but is blank or null
////                            println("Username exists but is blank or null")
////                        }
////                    }
////                    else {
////                        val usernameactivity = Intent(requireContext(), UserNameActivity::class.java)
////                        startActivity(usernameactivity)
////                        // Username does not exist for the given UID
////                        println("Username does not exist for UID: ${currentUser.uid}")
////                    }
////                }
////
////                override fun onCancelled(error: DatabaseError) {
////                    println("Failed to read username: ${error.message}")
////                }
////
////            })
//////        viewModel.signInWithPhoneAuthCredential(requireContext(),otp,userNumber,user)
//////        lifecycleScope.launch {
//////            viewModel.isSignedInSuccess.collect{
//////                if(it){
//////                    binding.etOtp1.requestFocus()
//////                    Utils.hideDialog()
//////                    Utils.showToast(requireContext(), "Logged In...")
//////                    startActivity(Intent(requireActivity() , UserNameActivity::class.java))
//////                    requireActivity().finish()
//////                }
//////                else{
//////                    binding.etOtp1.requestFocus()
//////
//////                }
//////            }
//////        }
////        }
//    }