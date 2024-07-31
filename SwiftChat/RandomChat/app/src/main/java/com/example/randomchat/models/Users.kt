package com.example.randomchat.models

data class Users(
    var uid : String ? = null,
    val userPhoneNumber : String ? = null,
    val status : Boolean ? = null,
    val userName : String ? = null,
    val lastseen: String ?=null,
    val email: String? =null,
//    val adminTokenNum : String ? = null
)

