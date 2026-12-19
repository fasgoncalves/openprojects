package pt.softelabs.garantias

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [GarantiaEntity::class, AlertaEntity::class], version = 1, exportSchema = false)
abstract class GarantiaDatabase : RoomDatabase() {
    abstract fun garantiaDao(): GarantiaDao
    abstract fun alertaDao(): AlertaDao
    
    companion object {
        @Volatile
        private var INSTANCE: GarantiaDatabase? = null
        
        fun getDatabase(context: Context): GarantiaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GarantiaDatabase::class.java,
                    "garantias_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class AlertaWorker : android.app.Worker("pt.softelabs.garantias", this) {
    override fun doWork(): Result {
        val data = androidx.work.Data.Builder().putInt("data_expiracao", System.currentTimeMillis()).build()
        val date = java.util.Date(data.getLong("data_expiracao"))
        val hoje = java.util.Date()
        if (date.after(hoje)) {
            return Result.success()
        }
        val manager = getSystemService(android.content.Context.NOTIFICATION_SERVICE)
        val intent = android.content.Intent(this, MainActivity::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        val pendingIntent = androidx.work.PendingIntent.getActivity(this, 0, intent, androidx.work.PendingIntent.FLAG_IMMUTABLE)
        val notification = androidx.app.NotificationCompat.Builder(this, "garantias_channel")
            .setContentTitle("Garantia Expirada")
            .setContentText("A sua garantia expirou.")
            .setSmallIcon(R.drawable.ic_voltaire)
            .setContentIntent(pendingIntent)
            .build()
        manager.notify(1, notification)
        return Result.success()
    }
}

import java.util.Locale