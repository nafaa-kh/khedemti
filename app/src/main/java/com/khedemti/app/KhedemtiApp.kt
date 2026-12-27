package com.khedemti.app

import android.app.Application
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.work.Configuration
import com.khedemti.app.data.database.KhedemtiDatabase
import com.khedemti.app.data.repository.KhedemtiRepository
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

class KhedemtiApp : Application(), Configuration.Provider {
    val database: KhedemtiDatabase by lazy { KhedemtiDatabase.getInstance(this) }
    val repository: KhedemtiRepository by lazy { KhedemtiRepository(database) }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        val procName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) getProcessName() else ""
        if (!procName.endsWith(":crash")) {
            installCrashHandler()
        }
    }

    private fun installCrashHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                sw.append("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) - ${Build.MANUFACTURER} ${Build.MODEL}\n")
                sw.append("Thread: ${thread.name}\n\n")
                throwable.printStackTrace(PrintWriter(sw))
                val intent = Intent(this, CrashActivity::class.java).apply {
                    putExtra(CrashActivity.EXTRA_TRACE, sw.toString())
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(intent)
                android.os.Process.killProcess(android.os.Process.myPid())
                exitProcess(10)
            } catch (_: Throwable) {
                defaultHandler?.uncaughtException(thread, throwable)
            }
        }
    }
}
