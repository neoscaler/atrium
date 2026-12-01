package app.atrium.core.common

import android.util.Log

object AppLogger {
    fun d(tag: String, message: String) {
        if (Log.isLoggable(tag, Log.DEBUG)) Log.d(tag, message)
    }

    fun i(tag: String, message: String) = Log.i(tag, message)

    fun e(tag: String, message: String, throwable: Throwable? = null) = Log.e(tag, message, throwable)
}
