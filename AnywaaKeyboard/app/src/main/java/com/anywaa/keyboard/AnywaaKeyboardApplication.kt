package com.anywaa.keyboard

import android.app.Application
import java.io.IOException

class AnywaaKeyboardApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            saveCrashReport(error)
            defaultHandler?.uncaughtException(thread, error)
        }
    }

    private fun saveCrashReport(error: Throwable) {
        try {
            openFileOutput(CRASH_REPORT_FILE, MODE_PRIVATE).bufferedWriter().use { writer ->
                var cause: Throwable? = error
                var depth = 0
                while (cause != null && depth < MAX_CAUSE_DEPTH) {
                    writer.appendLine("${cause.javaClass.name}: ${cause.message.orEmpty()}")
                    cause.stackTrace.take(MAX_STACK_FRAMES).forEach { frame ->
                        writer.appendLine("  at $frame")
                    }
                    cause = cause.cause
                    if (cause != null) writer.appendLine("Caused by:")
                    depth++
                }
            }
        } catch (_: IOException) {
            // Preserve the original crash handling if the diagnostic cannot be saved.
        }
    }

    companion object {
        const val CRASH_REPORT_FILE = "keyboard_crash_report.txt"
        private const val MAX_CAUSE_DEPTH = 8
        private const val MAX_STACK_FRAMES = 80
    }
}
