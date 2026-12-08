package com.example.system

import java.util.concurrent.TimeUnit

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
) {
    val isSuccess: Boolean get() = exitCode == 0
}

object SystemPropertyReader {

    fun get(key: String, defaultValue: String = ""): String {
        val reflected = runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            method.invoke(null, key, defaultValue) as? String
        }.getOrNull()

        if (!reflected.isNullOrBlank()) return reflected.trim()

        val propResult = runCatching {
            val process = ProcessBuilder("getprop", key).start()
            val finished = process.waitFor(800, TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroyForcibly()
                return@runCatching null
            }
            process.inputStream.bufferedReader().use { it.readText().trim() }
        }.getOrNull()

        return if (!propResult.isNullOrBlank()) propResult else defaultValue
    }

    fun runSystemPropertyWrite(key: String, value: String): ShellResult {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("set", String::class.java, String::class.java)
            method.invoke(null, key, value)
            val readBack = get(key, "")
            if (readBack == value) {
                ShellResult(0, "SystemProperties.set($key=$value) verified", "")
            } else {
                ShellResult(1, "", "SystemProperties.set did not persist (readBack='$readBack')")
            }
        } catch (e: Exception) {
            val causeMsg = e.cause?.message ?: e.message ?: "SystemProperties.set rejected"
            ShellResult(-1, "", causeMsg)
        }
    }
}
