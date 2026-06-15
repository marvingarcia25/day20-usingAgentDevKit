package com.skincare.tracker.data

import android.content.Context
import com.skincare.tracker.data.local.AppDatabase
import com.skincare.tracker.data.repository.DefaultSkincareRepository
import com.skincare.tracker.data.repository.SkincareRepository

/**
 * Minimal manual dependency container. Built once from [Context.getApplicationContext]
 * and shared via [com.skincare.tracker.SkincareTrackerApplication].
 */
class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)

    val repository: SkincareRepository =
        DefaultSkincareRepository(
            database.productDao(),
            database.dailyLogDao(),
            database.routineCompletionDao(),
            database.progressPhotoDao()
        )

    /** Base directory for files persisted by the app (e.g. check-in photos). */
    val filesDir: java.io.File = context.filesDir
}
