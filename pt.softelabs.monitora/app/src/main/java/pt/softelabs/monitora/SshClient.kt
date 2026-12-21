package pt.softelabs.monitora

import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.HostKey
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SshClient {

    data class Result(val output: String, val error: String)

    suspend fun execute(
        host: String, port: Int, user: String, password: String,
        commands: List<String>
    ): Result = withContext(Dispatchers.IO) {
        val jsch = JSch()
        val session: Session = try {
            jsch.setKnownHosts(null)
            val s = jsch.getSession(user, host, port)
            s.setPassword(password)
            s.config.put("StrictHostKeyChecking", "no")
            s.timeout = 10000
            s.connect(10000)
            s
        } catch (e: Exception) {
            return@withContext Result("", e.message ?: "SSH connection failed")
        }

        try {
            val sb = StringBuilder()
            val errSb = StringBuilder()
            for (cmd in commands) {
                val channel: ChannelExec = try {
                    val c = session.openChannel("exec") as ChannelExec
                    c.setCommand(cmd)
                    c.timeout = 15000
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
                    channel.inputStream.use { input ->
                        input.copyTo(out)
                    }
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
            val jsch = JSch()
            val session: Session = try {
                jsch.setKnownHosts(null)
                val s = jsch.getSession(user, host, port)
                s.setPassword(password)
                s.config.put("StrictHostKeyChecking", "no")
                s.timeout = 10000
                s.connect(10000)
                s
            } catch (e: Exception) {
                return@withContext null
            }
            try {
                val key = session.hostKey
                if (key == null) return@withContext null
                val md = MessageDigest.getInstance("SHA-256")
                val hash = md.digest(key)n                return@withContext android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)
            } finally {
                session.disconnect()
            }
        }
}
