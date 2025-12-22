package com.example.hw_3.data

data class Profile(
    val fullName: String = "",
    val avatarUri: String = "", // URI фотографии на устройстве
    val resumeUrl: String = "", // URL на резюме в сети
    val position: String = "" // Должность (дополнительное поле)
)

