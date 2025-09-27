package com.example.repoview.data.local.Caches

import com.example.repoview.data.local.RepoDao.RepoDao
import com.example.repoview.data.local.RepoEntity.toEntity
import com.example.repoview.data.model.GHRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class Cacher(private val dao: RepoDao) {

    // Replaces the cache with a new list of repos (clears old data first).
    suspend fun cacheRepos(repos: List<GHRepo>) {
        withContext(Dispatchers.IO) {
            dao.clearAll()
            dao.insertAll(repos.map { it.toEntity() })
        }
    }
    // Updates given repos' lastUsed timestamp and re-inserts them
    suspend fun bumpReposToTop(repos: List<GHRepo>) {
        withContext(Dispatchers.IO) {
            val entities = repos.map { it.toEntity().copy(lastUsed = System.currentTimeMillis()) }
            dao.insertAll(entities)
        }
    }

    // Appends new repos to cache
    suspend fun appendRepos(repos: List<GHRepo>) {
        withContext(Dispatchers.IO) {
            val existing = dao.getAllFlow().firstOrNull().orEmpty()
            val existingIds = existing.map { it.id }.toSet()
            val newItems = repos.filter { it.id !in existingIds }
            dao.insertAll(newItems.map { it.toEntity() })
        }
    }
    // Observes all repos in cache as a Flow.
    fun observeAll() = dao.getAllFlow()

}