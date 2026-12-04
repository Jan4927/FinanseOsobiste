package com.example.finanseapp.data.repository

import kotlinx.coroutines.withTimeout

class BackupManager(
    private val repository: FinanceRepository,
    private val cloud: CloudRepository
) {
    suspend fun upload() {
        val data = repository.getBackupData()
        withTimeout(TIMEOUT_MS) {
            cloud.uploadBackup(data)
        }
    }

    suspend fun restore(): Boolean {
        val data = withTimeout(TIMEOUT_MS) {
            cloud.downloadBackup()
        }
        if (data.categories.isEmpty()) {
            return false
        }
        repository.replaceAllData(data)
        return true
    }

    companion object {
        private const val TIMEOUT_MS = 30_000L
    }
}
