package pt.softelabs.garantias

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.Data
import androidx.work.Result

@Database(entities = [GarantiaEntity::class, AlertaEntity::class], version = 1, exportSchema = true)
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

class AlertaWorker : Worker("pt.softelabs.garantias", this) {
    override fun doWork(): Result<Nothing> {
        val data = Data.Builder().putInt("data_expiracao", System.currentTimeMillis()).build()
        val date = java.util.Date(data.getLong("data_expiracao"))
        val hoje = java.util.Date()
        if (date.after(hoje)) {
            return Result.success(Nothing)
        }
        val manager = getSystemService(Context.NOTIFICATION_SERVICE)
        val notification = androidx.app.NotificationCompat.Builder(this, "garantias_channel")
            .setContentTitle("Garantia Expirada")
            .setContentText("A sua garantia expirou.")
            .setSmallIcon(R.drawable.ic_voltaire)
            .setPriority(androidx.app.NotificationCompat.PRIORITY_HIGH)
            .build()
        manager.notify(1, notification)
        return Result.success(Nothing)
    }
}
