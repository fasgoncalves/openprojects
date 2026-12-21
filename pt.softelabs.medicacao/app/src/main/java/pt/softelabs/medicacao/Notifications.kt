package pt.softelabs.medicacao

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

class NotifWorker(private val ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val medId = inputData.getLong("medId", -1)
        val nome = inputData.getString("nome") ?: ""
        val dose = inputData.getString("dose") ?: ""
        val hora = inputData.getString("hora") ?: ""
        val dias = (inputData.getString("dias") ?: "").split(",").mapNotNull { it.toLongOrNull() }

        val nm = NotificationManagerCompat.from(ctx)
        if (nm.areNotificationsEnabled()) {
            val builder = NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(ctx.getString(R.string.notificacao_titulo))
                .setContentText("$nome $dose")
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .addAction(0, ctx.getString(R.string.tomei), actionIntent(ctx, medId, "tomei"))
                .addAction(0, ctx.getString(R.string.adiar), actionIntent(ctx, medId, "adiar"))
            nm.notify(medId.toInt(), builder.build())
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "medicacao_notifs"

        fun ensureChannel(ctx: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(CHANNEL_ID, "Notificações", NotificationManager.IMPORTANCE_HIGH)
                nm.createNotificationChannel(channel)
            }
        }

        fun actionIntent(ctx: Context, medId: Long, acao: String): PendingIntent {
            val intent = Intent(ctx, MainActivity::class.java).apply {
                action = "pt.softelabs.medicacao.$acao"
                putExtra("medId", medId)
                putExtra("acao", acao)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
            return PendingIntent.getActivity(ctx, (medId * 100 + acao.hashCode()).toInt(), intent, flags)
        }

        fun schedule(ctx: Context, medId: Long, nome: String, dose: String, hora: String, dias: List<Int>) {
            val (h, m) = hora.split(":").map { it.toInt() }
            val now = Calendar.getInstance()
            val target = Calendar.getInstance()
            target.set(Calendar.HOUR_OF_DAY, h)
            target.set(Calendar.MINUTE, m)
            target.set(Calendar.SECOND, 0)
            target.set(Calendar.MILLISECOND, 0)
            if (target.timeInMillis <= now.timeInMillis) target.add(Calendar.DAY_OF_YEAR, 1)
            if (dias.isNotEmpty() && !dias.contains(target.get(Calendar.DAY_OF_WEEK))) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            val delay = (target.timeInMillis - System.currentTimeMillis()).coerceAtLeast(0)

            val request = OneTimeWorkRequestBuilder<NotifWorker>()
                .setInputData(androidx.work.Data.Builder()
                    .putLong("medId", medId)
                    .putString("nome", nome)
                    .putString("dose", dose)
                    .putString("hora", hora)
                    .putString("dias", dias.joinToString(","))
                    .build())
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(ctx).enqueue(request)
        }

        fun cancelAll(ctx: Context) {
            WorkManager.getInstance(ctx).cancelAllWorkByTag("medicacao")
        }
    }
}
