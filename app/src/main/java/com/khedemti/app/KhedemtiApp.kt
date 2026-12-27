package com.khedemti.app

import android.app.Application
import androidx.work.Configuration
import com.khedemti.app.data.database.KhedemtiDatabase
import com.khedemti.app.data.repository.KhedemtiRepository

class KhedemtiApp : Application(), Configuration.Provider {
    val database: KhedemtiDatabase by lazy { KhedemtiDatabase.getInstance(this) }
    val repository: KhedemtiRepository by lazy { KhedemtiRepository(database) }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
