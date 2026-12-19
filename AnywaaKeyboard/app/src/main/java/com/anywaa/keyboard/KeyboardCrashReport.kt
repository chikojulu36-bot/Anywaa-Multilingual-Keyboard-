package com.anywaa.keyboard

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import java.io.IOException

internal fun readRecentKeyboardCrashReport(context: Context): String? {
    val savedCrashReport = try {
        context.openFileInput(AnywaaKeyboardApplication.CRASH_REPORT_FILE)
            .bufferedReader()
            .use { it.readText() }
    } catch (_: IOException) {
        null
    }
    if (!savedCrashReport.isNullOrBlank()) {
        return savedCrashReport.takeLast(MAX_CRASH_TRACE_CHARACTERS)
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
    val activityManager = context.getSystemService(ActivityManager::class.java) ?: return null
    val exitInfo = activityManager.getHistoricalProcessExitReasons(
        context.packageName,
        0,
        10
    ).firstOrNull {
        it.timestamp >= System.currentTimeMillis() - CRASH_REPORT_MAX_AGE_MS &&
                (it.reason == ApplicationExitInfo.REASON_CRASH ||
                        it.reason == ApplicationExitInfo.REASON_ANR)
    } ?: return null

    val trace = try {
        exitInfo.traceInputStream?.bufferedReader()?.use { it.readText() }
    } catch (error: IOException) {
        "Could not read the Android crash trace: ${error.message}"
    }

    return buildString {
        appendLine("Process exit reason: ${exitInfo.reason}")
        exitInfo.description?.let { appendLine(it) }
        if (!trace.isNullOrBlank()) {
            appendLine(trace.takeLast(MAX_CRASH_TRACE_CHARACTERS))
        } else {
            appendLine("Android did not provide a crash trace.")
        }
    }
}

private const val MAX_CRASH_TRACE_CHARACTERS = 12_000
private const val CRASH_REPORT_MAX_AGE_MS = 24 * 60 * 60 * 1_000L
