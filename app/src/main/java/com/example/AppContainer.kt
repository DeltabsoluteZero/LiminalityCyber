package com.example

import android.content.Context
import com.example.data.ai.VulnerabilityAiService
import com.example.data.local.LiminalityDatabase
import com.example.data.remote.NetworkModule
import com.example.data.repository.VulnerabilityRepository

class AppContainer(context: Context) {
    private val database: LiminalityDatabase by lazy {
        LiminalityDatabase.getInstance(context)
    }

    private val aiService: VulnerabilityAiService by lazy {
        VulnerabilityAiService()
    }

    val repository: VulnerabilityRepository by lazy {
        VulnerabilityRepository(
            nvdApi = NetworkModule.nvdApi,
            osvApi = NetworkModule.osvApi,
            cisaKevApi = NetworkModule.cisaKevApi,
            aiService = aiService,
            watchlistDao = database.watchlistDao()
        )
    }
}
