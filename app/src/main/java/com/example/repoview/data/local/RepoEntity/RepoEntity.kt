package com.example.repoview.data.local.RepoEntity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.repoview.data.model.GHRepo

@Entity(tableName = "repos")
data class RepoEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val repoURL: String,
    val ownerLogin: String?,
    val ownerPhoto: String?,
    val lastUsed: Long = System.currentTimeMillis()
) {
    fun toModel() = GHRepo(
        id = id,
        name = name,
        repoURL = repoURL,
        owner = GHRepo.Owner(ownerLogin,ownerPhoto)
    )
}

fun GHRepo.toEntity() = RepoEntity(
    id = this.id,
    name = this.name,
    repoURL = this.repoURL,
    ownerLogin = this.owner?.login,
    ownerPhoto = this.owner?.photo,

)