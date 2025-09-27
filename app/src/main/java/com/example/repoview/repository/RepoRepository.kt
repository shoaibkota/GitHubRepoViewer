package com.example.repoview.repository

import android.util.Log
import com.example.repoview.data.local.Caches.Cacher
import com.example.repoview.data.model.GHRepo
import com.example.repoview.data.network.NetworkService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Combines network fetches and local caching logic
class RepoRepository(
    private val network: NetworkService,
    private val cacher: Cacher
) {

    suspend fun refreshFromNetwork(query: String, page: Int): Result<List<GHRepo>> {

        val res = network.fetchRepos(query, page)

        if (res.isSuccess) {
            val list = res.getOrNull() ?: emptyList()
            if (page == 1) {
                cacher.cacheRepos(list)
            } else {
                cacher.appendRepos(list) // implement append in cacher
            }
            return Result.success(list)
        }
        return Result.failure(res.exceptionOrNull() ?: Exception("Unknown network error"))
    }


    fun observeCached(): Flow<List<GHRepo>> =
        cacher.observeAll().map { it.map { e -> e.toModel() } }

    suspend fun bumpReposToTop(repos: List<GHRepo>) {
        cacher.bumpReposToTop(repos)
    }


}


