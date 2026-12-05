package com.mathadventure.app

import android.app.Application
import androidx.room.Room
import com.mathadventure.app.data.content.GradeCatalogRepository
import com.mathadventure.app.data.content.GradeRuntimeRepository
import com.mathadventure.app.data.content.PilotContentRepository
import com.mathadventure.app.data.content.SelectedGradeStore
import com.mathadventure.app.data.local.MathAdventureDatabase
import com.mathadventure.app.data.progress.PilotProgressRepository

class MathAdventureApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Minimal local-first dependency container; no account, API or sync services are started. */
class AppContainer(application: Application) {
    val database: MathAdventureDatabase = Room.databaseBuilder(
        application,
        MathAdventureDatabase::class.java,
        MathAdventureDatabase.DATABASE_NAME,
    ).addMigrations(*MathAdventureDatabase.ALL_MIGRATIONS).build()

    val contentRepository = PilotContentRepository(application)
    val progressRepository = PilotProgressRepository(database)
    val gradeCatalogRepository = GradeCatalogRepository(application)
    val selectedGradeStore = SelectedGradeStore(application)
    val gradeRuntimeRepository = GradeRuntimeRepository(application)
}
