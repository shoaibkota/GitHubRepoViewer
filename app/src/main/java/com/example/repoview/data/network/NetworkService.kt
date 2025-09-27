package com.example.repoview.data.network


import com.example.repoview.data.model.GHRepo
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Handles network communication with GitHub API using Retrofit
class NetworkService {
    private val retrofit: Retrofit
    val api: ApiService

    init {
        val client = OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(ApiService::class.java)
    }
    suspend fun fetchRepos(query: String, page: Int = 1, perPage: Int = 50): Result<List<GHRepo>> {
        return try {
            val cleanedQuery = query.trim()
            // If the query is ID
            if (cleanedQuery.all { it.isDigit() } && cleanedQuery.isNotEmpty() ) {
                val id = cleanedQuery.toLong()
                val resp: Response<GHRepo> = api.getRepoById(id)
                if (resp.isSuccessful) {
                    resp.body()?.let { Result.success(listOf(it)) } ?: Result.success(emptyList())
                } else {
                    Result.failure(Exception("HTTP ${resp.code()} ${resp.message()}"))
                }
            } else {
                // Normal search by name
                val searchResp = api.searchRepositories(
                    query = cleanedQuery.ifEmpty { "stars:>0" },
                    perPage = perPage,
                    page = page
                )
                if (searchResp.isSuccessful) {
                    val body = searchResp.body()
                    Result.success(body?.items ?: emptyList())
                } else {
                    Result.failure(Exception("HTTP ${searchResp.code()} ${searchResp.message()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}