package com.spy.ghost

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

object Shell {

    fun run(cmd: String, cwd: String? = null, timeout: Long = 20): String {
        return try {
            val pb = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true)
            if (cwd != null) pb.directory(File(cwd))
            val p = pb.start()
            val sb = StringBuilder()
            val t = Thread {
                BufferedReader(InputStreamReader(p.inputStream)).use { br ->
                    var line: String?
                    while (br.readLine().also { line = it } != null) {
                        if (sb.length < 200_000) sb.append(line).append('\n')
                    }
                }
            }
            t.start()
            if (!p.waitFor(timeout, TimeUnit.SECONDS)) { p.destroy(); t.interrupt(); return "timeout" }
            t.join(1000)
            sb.toString()
        } catch (e: Exception) {
            "err: ${e.message}"
        }
    }

    fun ls(path: String): String {
        val d = File(path.ifEmpty { "/sdcard" })
        if (!d.exists()) return "not found"
        return d.listFiles()?.sortedBy { it.name }?.joinToString("\n") { f ->
            (if (f.isDirectory) "D " else "F ") + f.length() + "  " + f.name
        } ?: "empty"
    }
}
