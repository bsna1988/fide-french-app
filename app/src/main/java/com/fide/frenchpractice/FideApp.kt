package com.fide.frenchpractice

import android.app.Application
import com.fide.frenchpractice.data.TaskSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FideApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Seed the 100 writing tasks into Room on first launch.
        appScope.launch {
            TaskSeeder.seedIfEmpty(this@FideApp, container.taskDao)
        }
    }
}
