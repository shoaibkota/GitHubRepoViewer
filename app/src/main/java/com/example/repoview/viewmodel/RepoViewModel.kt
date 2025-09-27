package com.example.repoview.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.repoview.data.model.GHRepo
import com.example.repoview.repository.RepoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val repos: List<GHRepo>) : UiState()
    data class Error(val message: String) : UiState()
    object NoResults : UiState()
    data class LoadingMore(val repos: List<GHRepo>) : UiState()
}

open class RepoViewModel(private val repo: RepoRepository?) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private var currentPage = 1
    private var isLoadingMore = false
    private var allRepos = mutableListOf<GHRepo>()


    fun setQuery(q: String) {
        _searchQuery.value = q
    }


    fun performSearchOrFilter() {
        val query = _searchQuery.value.trim()

        viewModelScope.launch {
            try {
                // Reset the current page
                if (query.isNotEmpty()) {
                    currentPage = 1
                    allRepos.clear()
                }
                //  Load cached data only if query is empty (show initial cached data)
                if (query.isEmpty()) {
                    val cached = repo?.observeCached()?.firstOrNull().orEmpty()

                    Log.d("RepoViewModel", "Cached data: $cached")
                    if (cached.isNotEmpty()) {
                        allRepos.clear()
                        allRepos.addAll(cached)
                        _uiState.value = UiState.Success(allRepos.toList())
                    } else {
                        _uiState.value = UiState.NoResults
                    }
                }

                //  Fetch from network always if query is not empty OR cache is empty
                if (query.isNotEmpty() || allRepos.isEmpty()) {
                    _uiState.value = UiState.Loading
                    Log.d("kkkp", "$query")
                    val res = repo?.refreshFromNetwork(query, currentPage)
                    if (res != null && res.isSuccess) {
                        val networkRepos = res.getOrDefault(emptyList())
                        val newRepos = networkRepos.filter { repo ->
                            repo.name.contains(
                                query,
                                ignoreCase = true
                            ) || repo.id.toString() == query
                        }
                        if (newRepos.isEmpty()) {
                            _uiState.value = UiState.NoResults
                        } else {
                            // Update cache with the filtered results (this prevents duplicates)
                            repo?.bumpReposToTop(newRepos)

                            // Use the filtered results directly, don't re-query cache
                            allRepos.clear()
                            allRepos.addAll(newRepos)
                            _uiState.value = UiState.Success(allRepos.toList())
                            currentPage++
                        }
                    } else if (allRepos.isEmpty()) {
                        val ex = res?.exceptionOrNull()
                        val errMsg = ex?.localizedMessage ?: "No results found"

                        if (errMsg.contains("404")) {
                            _uiState.value = UiState.NoResults
                        } else {
                            _uiState.value = UiState.Error(errMsg)
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.localizedMessage ?: "Error")
            }
        }
    }

    /**
     * Load more for pagination
     */
    fun loadMoreFromNetwork(query: String) {
        if (isLoadingMore) return
        isLoadingMore = true
        _uiState.value = UiState.LoadingMore(allRepos.toList())

        viewModelScope.launch {
            // Use currentPage instead of hardcoded 1
            val res = repo?.refreshFromNetwork(query, currentPage)
            if (res != null && res.isSuccess) {
                val newRepos = res.getOrDefault(emptyList()).filter { repo ->
                    repo.name.contains(query, ignoreCase = true) || repo.id.toString() == query
                }

                // Remove duplicates before adding
                val uniqueNewRepos = newRepos.filter { newRepo ->
                    allRepos.none { existingRepo -> existingRepo.id == newRepo.id }
                }

                allRepos.addAll(uniqueNewRepos)
                _uiState.value = UiState.Success(allRepos.toList())
                if (uniqueNewRepos.isNotEmpty()) currentPage++
            } else if (allRepos.isEmpty()) {
                _uiState.value = UiState.Error("No internet and no cached data")
            } else {
                // Keep existing data, just stop loading more
                _uiState.value = UiState.Success(allRepos.toList())
            }
            isLoadingMore = false
        }
    }
}
