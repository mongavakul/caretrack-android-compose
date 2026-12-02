package com.caretrack.app.core.common

import android.util.Log

/**
 * Structured logger for CareTrack.
 * Safely guards against unmocked android.util.Log in pure JVM unit tests.
 */
object CareTrackLogger {
    private const val PREFIX = "CareTrack"

    fun d(tag: String, message: String) {
        runCatching { Log.d("$PREFIX/$tag", message) }
    }

    fun i(tag: String, message: String) {
        runCatching { Log.i("$PREFIX/$tag", message) }
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        runCatching {
            if (throwable != null) {
                Log.w("$PREFIX/$tag", message, throwable)
            } else {
                Log.w("$PREFIX/$tag", message)
            }
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        runCatching {
            if (throwable != null) {
                Log.e("$PREFIX/$tag", message, throwable)
            } else {
                Log.e("$PREFIX/$tag", message)
            }
        }
    }
}
