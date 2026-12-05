package com.example.pyrunner

import android.os.Handler
import android.os.Looper
import java.util.concurrent.LinkedBlockingQueue

/** Python <-> Kotlin bridge. Python eta call kore output pathay ar input ney. */
object Bridge {
    private val input = LinkedBlockingQueue<String>()
    private val main = Handler(Looper.getMainLooper())
    @Volatile var listener: ((String) -> Unit)? = null
    val history = StringBuilder()

    @JvmStatic
    fun write(text: String) {
        synchronized(history) {
            history.append(text)
            if (history.length > 200_000) history.delete(0, 50_000)
        }
        main.post { listener?.invoke(text) }
    }

    @JvmStatic
    fun readLine(): String = input.take()

    fun sendInput(line: String) {
        write("> $line\n")
        input.put(line)
    }

    fun clear() = synchronized(history) { history.setLength(0) }
}
