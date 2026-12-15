package com.simpleworship.app

import android.app.Application
import com.simpleworship.app.data.local.AppDatabase
import com.simpleworship.app.data.repository.SettingsRepository
import com.simpleworship.app.data.repository.WorshipRepository
import com.simpleworship.app.display.ExternalDisplayManager
import com.simpleworship.app.server.LocalWebServer

class SimpleWorshipApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val worshipRepository: WorshipRepository by lazy { WorshipRepository(database) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val externalDisplayManager: ExternalDisplayManager by lazy { ExternalDisplayManager(this) }
    val localWebServer: LocalWebServer by lazy { LocalWebServer(this) }
}
