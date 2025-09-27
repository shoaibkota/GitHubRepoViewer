package com.example.repoview.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.repoview.data.local.RepoDao.RepoDao
import com.example.repoview.data.local.RepoEntity.RepoEntity
// Main Room database class that holds the RepoEntity table and provides DAO access.
@Database(entities = [RepoEntity::class], version =1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun repoDao(): RepoDao
}