package uz.mrkhayrullo.demo.domain.models

data class User(
    val id: String,
    val fullName: String,
    val phoneNumber: String,
    val avatarUrl: String? = null
)