package com.khedemti.app

import android.app.Application
import com.khedemti.app.data.database.KhedemtiDatabase
import com.khedemti.app.data.repository.KhedemtiRepository

class KhedemtiApp : Application() {
    val database: KhedemtiDatabase by lazy { KhedemtiDatabase.getInstance(this) }
    val repository: KhedemtiRepository by lazy { KhedemtiRepository(database) }
}
