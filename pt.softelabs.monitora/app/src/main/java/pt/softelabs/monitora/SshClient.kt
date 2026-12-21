package pt.softelabs.monitora

import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import com.jcraft.jsch.ChannelExec
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SshClient {

    data class Result(val output: String, val error: String)

    private fun connect(host: String, port: Int, user: String, password: String): Session? {
        val jsch = JSch()
        return try {
            val s = jsch.getSession(user, host, port)
            s.setPassword(password)
            s.setConfig("StrictHostKeyChecking", "no")
            s.connect(10000)
            s
        } catch (e: Exception) {
            null
        }
    }

    suspend fun execute(
        host: String, port: Int, user: String, password: String,
        commands: List<String>
    ): Result = withContext(Dispatchers.IO) {
        val session = connect(host, port, user, password) ?: return@withContext Result("", "SSH connection failed")
        try {
            val sb = StringBuilder()
            val errSb = StringBuilder()
            for (cmd in commands) {
                val channel: ChannelExec = try {
                    val c = session.openChannel("exec") as ChannelExec
                    c.setCommand(cmd)
                    c.connect(10000)
                    c
                } catch (e: Exception) {
                    errSb.appendLine(e.message)
                    continue
                }
                try {
                    val out = ByteArrayOutputStream()
                    val err = ByteArrayOutputStream()
                    channel.setErrStream(err)
                    channel.inputStream.use { input -> input.copyTo(out) }
                    sb.appendLine(out.toString(Charsets.UTF_8))
                    errSb.appendLine(err.toString(Charsets.UTF_8))
                } finally {
                    channel.disconnect()
                }
            }
            Result(sb.toString(), errSb.toString())
        } finally {
            session.disconnect()
        }
    }

    suspend fun getFingerprint(host: String, port: Int, user: String, password: String): String? =
        withContext(Dispatchers.IO) {
            val session = connect(host, port, user, password) ?: return@withContext null
            try {
                val key = session.hostKey ?: return@withContext null
                val md = MessageDigest.getInstance("SHA-256")
                val hash = md.digest(android.util.Base64.decode(key.key, android.util.Base64.DEFAULT))
                android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)
            } finally {
                session.disconnect()
            }
        }
}
