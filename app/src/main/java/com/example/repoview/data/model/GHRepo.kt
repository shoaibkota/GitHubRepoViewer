package com.example.repoview.data.model

import com.google.gson.annotations.SerializedName

// Data model representing a GitHub repository fetched from the API
data class GHRepo(
    @SerializedName("id")
    val id: Long,
    @SerializedName("name")
    val name: String,
    @SerializedName("html_url")
    val repoURL: String,
    // owner login needed for display
    @SerializedName("owner")
    val owner: Owner
) {
    data class Owner(
        @SerializedName("login") val login: String?,
        @SerializedName("avatar_url") val photo:String?,

    )
}
