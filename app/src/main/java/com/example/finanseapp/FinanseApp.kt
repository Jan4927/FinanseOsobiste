package com.example.finanseapp

import android.app.Application
import com.example.finanseapp.data.local.AppDatabase
import com.example.finanseapp.data.repository.BackupManager
import com.example.finanseapp.data.repository.CloudRepository
import com.example.finanseapp.data.repository.FinanceRepository
import com.example.finanseapp.data.repository.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FinanseApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { FinanceRepository(database) }
    val cloudRepository by lazy { CloudRepository() }
    val backupManager by lazy { BackupManager(repository, cloudRepository) }
    val settingsStore by lazy { SettingsStore(this) }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            repository.ensureDefaultCategories()
        }
    }
}
