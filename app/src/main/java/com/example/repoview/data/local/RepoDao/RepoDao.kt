package com.example.repoview.data.local.RepoDao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.repoview.data.local.RepoEntity.RepoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RepoDao {
    // Inserts a list of repos into the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RepoEntity>)
    // Returns all repos as a Flow, ordered by lastUsed
    @Query("SELECT * FROM repos ORDER BY lastUsed DESC")
    fun getAllFlow(): Flow<List<RepoEntity>>
    // Retrieves a single repo by its ID
    @Query("SELECT * FROM repos WHERE id = :id")
    suspend fun getById(id: Long): RepoEntity?
   // Deletes all repos from the database
    @Query("DELETE FROM repos")
    suspend fun clearAll()
    // Searches repos by name or ID
    @Query("SELECT * FROM repos WHERE name LIKE :query OR id LIKE :query ORDER BY name ASC")
    fun searchFlow(query: String): Flow<List<RepoEntity>>
}