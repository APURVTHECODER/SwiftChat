package com.example.randomchat.authactivity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.randomchat.R
import com.example.randomchat.Utils
import com.example.randomchat.activity.MainActivity
import com.example.randomchat.databinding.ActivityMainBinding
import com.example.randomchat.intro.UserNameActivity
import com.example.randomchat.models.Users
import com.example.randomchat.viewmodel.AuthPhone
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class GoogleAuthActivity : AppCompatActivity() {

    private val RC_SIGN_IN: Int = 123
    private val TAG = "SignInActivity Tag"
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var binding: ActivityMainBinding
    private val viewModel: AuthPhone by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        auth = Firebase.auth
        binding.btnContinue.setOnClickListener {
            startActivity(Intent(this, PhoneSignActivity::class.java))
        }
        lifecycleScope.launch {
            database = Firebase.database.reference.child("Users").child("UserInfo")
        }
        binding.signInButton.setOnClickListener {
            signIn()
        }
    }

    override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        updateUI(currentUser)
    }
    private fun signIn() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Utils.showDialog(this, "Logging in...")
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task)
        }
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account =
                completedTask.getResult(ApiException::class.java)!!
            Log.d(TAG, "firebaseAuthWithGoogle:" + account.id)
            firebaseAuthWithGoogle(account.idToken!!)
        } catch (e: ApiException) {
            Log.w(TAG, "signInResult:failed code=" + e.statusCode)

        }
    }
    private fun firebaseAuthWithGoogle(idToken: String) {

        val credential = GoogleAuthProvider.getCredential(idToken, null)
        GlobalScope.launch(Dispatchers.IO) {
            val auth = auth.signInWithCredential(credential).await()
            val firebaseUser = auth.user
            withContext(Dispatchers.Main) {
                updateUI(firebaseUser)
            }
        }

    }
    private fun updateUI(firebaseUser: FirebaseUser?) {
        if(firebaseUser != null) {
            val email = firebaseUser.email.toString()
            val status = false
            val user = Users(firebaseUser.uid , email, status)
            viewModel.addUserInfoGoogle(user,email,status)
            val userRef = database.child(firebaseUser.uid).child("Name").child("userName")
//            val usersDao = UserDao()
//            usersDao.addUser(user)
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {

                    if (snapshot.exists()) {
                        val username = snapshot.getValue(String::class.java)
                        println("Username exists: $username")
                        if (username!=null) {
                            // Username exists for the given UID
                            val usernameactivity = Intent(this@GoogleAuthActivity, MainActivity::class.java)
                            startActivity(usernameactivity)
                            finish()
                            println("Username exists: $username")
                        } else {
                            val usernameactivity = Intent(this@GoogleAuthActivity, UserNameActivity::class.java)
                            startActivity(usernameactivity)
                            finish()
                            // Username exists but is blank or null
                            println("Username exists but is blank or null")
                        }
                    } else {
                        val usernameactivity = Intent(this@GoogleAuthActivity, UserNameActivity::class.java)
                        startActivity(usernameactivity)
                        finish()
                        // Username does not exist for the given UID
                        println("Username does not exist for UID: ${firebaseUser.uid}")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    println("Failed to read username: ${error.message}")
                }

            })

        } else {
            // agar firebase user nhi aaya toh dobara sign in page pr fek do
//            signInButton.visibility = View.VISIBLE
//            progressBar.visibility = View.GONE
        }
    }

}