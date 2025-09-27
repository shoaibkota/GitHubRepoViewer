
package com.example.repoview.view.UI

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.repoview.data.local.AppDatabase
import com.example.repoview.data.local.Caches.Cacher
import com.example.repoview.data.network.NetworkService
import com.example.repoview.repository.RepoRepository
import com.example.repoview.ui.theme.RepoViewTheme
import com.example.repoview.ui.theme.ThemeManager
import com.example.repoview.viewmodel.RepoViewModel

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: RepoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Room database
        val db = androidx.room.Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "exam.db"
        ).build()
        val network = NetworkService()
        val cacher = Cacher(db.repoDao())
        val repository = RepoRepository(network, cacher)
        viewModel = RepoViewModel(repository)

        setContent {
            var isDarkTheme by remember { mutableStateOf(ThemeManager.isDarkTheme) }

            RepoViewTheme(darkTheme = isDarkTheme) {
                RepoListScreen(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = {
                        isDarkTheme = !isDarkTheme
                        ThemeManager.isDarkTheme = isDarkTheme
                    }
                ) { repo ->
                    val i = Intent(this, WebViewActivity::class.java).apply {
                        putExtra("url", repo.repoURL)
                        putExtra("name", repo.name)
                    }
                    startActivity(i)
                }
            }
        }
    }
}