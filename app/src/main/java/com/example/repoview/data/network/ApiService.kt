package com.example.repoview.data.network

import com.example.repoview.data.model.GHRepo
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class RepoSearchResponse(
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("incomplete_results") val incompleteResults: Boolean,
    @SerializedName("items") val items: List<GHRepo>
)
// Retrofit API service for GitHub repository endpoints
interface ApiService {
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("per_page") perPage: Int = 50,
        @Query("page") page: Int = 1
    ): Response<RepoSearchResponse>

    @GET("repositories/{id}")
    suspend fun getRepoById(@Path("id") repoId: Long): Response<GHRepo>

}
