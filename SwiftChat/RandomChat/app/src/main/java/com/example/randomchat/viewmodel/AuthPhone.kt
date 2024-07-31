package com.example.randomchat.viewmodel

import android.app.Activity
import android.content.Context
import android.provider.ContactsContract.CommonDataKinds.Email
import androidx.lifecycle.ViewModel
import com.example.randomchat.models.Users
import com.example.randomchat.Utils
import com.google.android.gms.common.api.Status
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.TimeUnit

class AuthPhone : ViewModel() {


    private val _verificationId = MutableStateFlow<String?>(null)
    private val _otpSent = MutableStateFlow(false)
    val otpSent = _otpSent
    private val _isSignedInSuccess = MutableStateFlow(false)
    val isSignedInSuccess = _isSignedInSuccess
    private val _isCurrentUser = MutableStateFlow(false)
    val isCurrentUser = _isCurrentUser

    init{
        Utils.getAuthInstance().currentUser?.let{
            _isCurrentUser.value = true
        }


    }

    fun signInWithPhoneAuthCredential(context: Context,otp: String, userNumber: String, user: Users) {
        val credential = PhoneAuthProvider.getCredential(_verificationId.value.toString(),otp )
        Utils.getAuthInstance().signInWithCredential(credential)
            .addOnCompleteListener{ task ->
                user.uid = Utils.getCurrentUserId()
                if (task.isSuccessful) {
                    _isSignedInSuccess.value = true
                    FirebaseDatabase.getInstance().getReference("Users").child("UserInfo").child(user.uid!!).child("Sensitive").setValue(user)
                } else {
                    Utils.hideDialog()
                    Utils.showToast(context, "Enter correct otp")

                }
            }
    }
    fun addUserInfoGoogle(user: Users, email: String , status: Boolean) {
        val userReference = FirebaseDatabase.getInstance().getReference("Users")
        val userInfoReference = userReference.child("UserInfo").child(user.uid!!).child("Sensitive")
        val userInfo = mapOf(
            "uid" to user.uid,
            "email" to email,
            "status" to status,
        )
        userInfoReference.setValue(userInfo)
    }
    fun sendOTP(userNumber : String, activity: Activity){
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {


            }

            override fun onVerificationFailed(e: FirebaseException) {

            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                _verificationId.value = verificationId
                _otpSent.value = true


            }
        }
        val options = PhoneAuthOptions.newBuilder(Utils.getAuthInstance())
            .setPhoneNumber("+91$userNumber") // Phone number to verify
            .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
            .setActivity(activity) // Activity (for callback binding)
            .setCallbacks(callbacks) // OnVerificationStateChangedCallbacks
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

}