package com.example.practica2.data

import com.google.gson.annotations.SerializedName

data class SimpsonsResponseDto(
    @SerializedName("count")
    val count: Int? = null,
    @SerializedName("next")
    val next: String? = null,
    @SerializedName("prev")
    val prev: String? = null,
    @SerializedName("pages")
    val pages: Int? = null,
    @SerializedName("results")
    val results: List<SimpsonsCharacterDto>? = null
)

data class SimpsonsCharacterDto(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("gender")
    val gender: String? = null
)