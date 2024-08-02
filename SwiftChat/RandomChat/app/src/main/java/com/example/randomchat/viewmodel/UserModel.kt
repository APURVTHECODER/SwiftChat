package com.example.randomchat.viewmodel

import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.randomchat.Utils
import com.example.randomchat.models.UserList
import com.example.randomchat.models.UserRoomData
import com.example.randomchat.models.Users
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.lang.reflect.Array

class UserModel: ViewModel()  {
    private val _isProductSaved = MutableStateFlow(false)
    var isProductSaved: StateFlow<Boolean> = _isProductSaved
    private val _isImagesUploaded = MutableStateFlow(false)
    var isImagesUploaded: StateFlow<Boolean> = _isImagesUploaded
    private val _downloadUrls = MutableStateFlow<ArrayList<String?>>(arrayListOf())
    val downloadUrls: StateFlow<ArrayList<String?>> = _downloadUrls
    fun getAllUsers(): Flow<List<Users>> = callbackFlow {
        val db = FirebaseDatabase.getInstance().getReference("Users").child("UserInfo")
        val eventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userList = ArrayList<Users>()

                // Iterate through each child node under "UserInfo" (which are UIDs)
                for (userSnapshot in snapshot.children) {
                    val uid = userSnapshot.key ?: continue

                    // Navigate to the "Name" and "Sensitive" child nodes
                    val nameNode = userSnapshot.child("Name")
                    val sensitiveNode = userSnapshot.child("Sensitive")

                    // Check if both "Name" and "Sensitive" nodes exist and have data
                    if (nameNode.exists() && sensitiveNode.exists()) {
                        // Retrieve the username from "Name" node
                        val username = nameNode.child("userName").getValue(String::class.java)

                        // Retrieve other relevant user data from "Sensitive" node
                        val email = sensitiveNode.child("email").getValue(String::class.java)
                        val lastSeen = sensitiveNode.child("lastseen").getValue(String::class.java)
                        val status = sensitiveNode.child("status").getValue(Boolean::class.java)

                        // Create Users object and add to list
                        val user = Users(uid, email, status ?: false, username ,
                            lastSeen.toString(),email
                        )
                        userList.add(user)
                    }
                }

                // Emit the list of users to the Flow
                trySend(userList)
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle cancellation if needed
            }
        }

        db.addValueEventListener(eventListener)

        // Remove the event listener when the flow is closed
        awaitClose { db.removeEventListener(eventListener) }
    }
    fun getAllUsersWithMessageID(): Flow<List<String>> = callbackFlow {
        val dbUsers = FirebaseDatabase.getInstance().getReference("Users").child("UserInfo")
        val dbMessages = FirebaseDatabase.getInstance().getReference("messages")
        val currentUserId = Utils.getCurrentUserId()

//        val userList = mutableListOf<Users>()
        val roomIds = ArrayList<String>()

        // Listener to get room IDs
        val messagesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                roomIds.clear()
                for (roomSnapshot in snapshot.children) {
                    val roomId = roomSnapshot.key ?: continue
                    roomIds.add(roomId)
                }
                trySend(roomIds)
            }

            override fun onCancelled(error: DatabaseError) {

            }
        }
        dbMessages.addValueEventListener(messagesListener)
        awaitClose {
            dbMessages.removeEventListener(messagesListener)
        }
    }

    fun deleteUser(userRoom1: String , userRoom2:String) {
        // Assuming you have a repository or a way to access the database
        viewModelScope.launch {
            // Perform the deletion operation, e.g. Firebase, Room, etc.
            // Example for Firebase:
            val userRef = FirebaseDatabase.getInstance().getReference("messages").child(userRoom2)
            userRef.removeValue().await()
        }
        viewModelScope.launch {
            // Perform the deletion operation, e.g. Firebase, Room, etc.
            // Example for Firebase:
            val userRef = FirebaseDatabase.getInstance().getReference("messages").child(userRoom1)
            userRef.removeValue().await()
        }
    }
    fun logoutUser(){
        FirebaseAuth.getInstance().signOut()
    }
    val sharedData = MutableLiveData<Bundle>()

    fun setSharedData(bundle: Bundle) {
        sharedData.value = bundle
    }
//    fun markMessageAsRead(messageId: String) {
//        viewModelScope.launch {
//            val messageRef = FirebaseDatabase.getInstance().getReference("messages").child(messageId)
//            messageRef.child("isRead").setValue(true).await()
//        }
//    }

}