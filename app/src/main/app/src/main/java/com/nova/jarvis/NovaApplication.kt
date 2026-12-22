package com.nova.jarvis

import android.app.Application
import com.nova.jarvis.ai.AssistantRouter
import com.nova.jarvis.ai.OfflineAssistant
import com.nova.jarvis.ai.ProxyAiClient
import com.nova.jarvis.data.local.NovaDatabase
import com.nova.jarvis.data.repository.NoteRepository
import com.nova.jarvis.data.repository.TaskRepository

class NovaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/**
 * Simple manual dependency container. Lightweight for a 4 GB device, no DI framework needed.
 * The online proxy URL is empty for now. It will be set from Settings in a later milestone.
 * No API keys are ever stored in the app.
 */
class AppContainer(app: Application) {
    private val db by lazy { NovaDatabase.get(app) }
    val tasks by lazy { TaskRepository(db.taskDao()) }
    val notes by lazy { NoteRepository(db.noteDao()) }
    val assistant by lazy {
        AssistantRouter(
            context = app,
            online = ProxyAiClient(proxyUrl = ""),
            offline = OfflineAssistant(app, tasks)
        )
    }
}
