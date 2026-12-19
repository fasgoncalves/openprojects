package pt.softelabs.garantias

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.DecimalFormat
import java.util.*
import kotlinx.coroutines.runBlocking
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var repository: GarantiaRepository
    private lateinit var adapterGarantias: GarantiaAdapter
    private lateinit var adapterAlertas: AlertaAdapter
    private lateinit var dao: GarantiaDao
    private val df = DecimalFormat("#0.00")
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            createNotificationChannel()
        } else {
            Toast.makeText(this, "Permissão de notificações negada", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        repository = GarantiaRepository(dao, pt.softelabs.garantias.GarantiaDatabase.getDatabase(this).alertaDao())
        adapterGarantias = GarantiaAdapter { garantia ->
            Toast.makeText(this, "Selecionado: ${garantia.cliente}", Toast.LENGTH_SHORT).show()
        }
        
        val rvGarantias = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rv_garantias)
        rvGarantias.layoutManager = LinearLayoutManager(this)
        rvGarantias.adapter = adapterGarantias
        
        loadGarantias()
        setupForm()
    }
    
    private fun loadGarantias() {
        runBlocking {
            val list = repository.getAll().collect { flow -> flow.collectList() }.getOrThrow()
            adapterGarantias.submitList(list)
        }
    }
    
    private fun loadAlertas() {
        runBlocking {
            val alertas = repository.getAlertas().collect { flow -> flow.collectList() }.getOrThrow()
            adapterAlertas.submitList(alertas)
        }
    }
    
    private fun setupForm() {
        findViewById<MaterialButton>(R.id.btn_salvar).setOnClickListener { view ->
            val cliente = findViewById<TextInputEditText>(R.id.et_cliente).text.toString().trim()
            val produto = findViewById<TextInputEditText>(R.id.et_produto).text.toString().trim()
            val descricao = findViewById<TextInputEditText>(R.id.et_descricao).text.toString().trim()
            val dataInicioStr = findViewById<TextInputEditText>(R.id.et_data_inicio).text.toString().trim()
            val dataFimStr = findViewById<TextInputEditText>(R.id.et_data_fim).text.toString().trim()
            val valorStr = findViewById<TextInputEditText>(R.id.et_valor).text.toString().trim()
            
            if (cliente.isEmpty() || produto.isEmpty() || descricao.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos obrigatórios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val dataInicio = try { java.util.Date(java.text.SimpleDateFormat("dd/MM/yyyy", Locale.PORTUGUESE).parse(dataInicioStr)!!.time) } catch (e: Exception) { return@setOnClickListener }
            val dataFim = try { java.util.Date(java.text.SimpleDateFormat("dd/MM/yyyy", Locale.PORTUGUESE).parse(dataFimStr)!!.time) } catch (e: Exception) { return@setOnClickListener }
            
            if (dataInicio.after(dataFim)) {
                Toast.makeText(this, "Data de início não pode ser posterior à data de fim", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val valor = try { df.parse(valorStr) } catch (e: Exception) { return@setOnClickListener }
            
            runBlocking {
                repository.add(Garantia(0, cliente, produto, descricao, dataInicio.toString(), dataFim.toString(), valor))
                Toast.makeText(this, "Garantia salva", Toast.LENGTH_SHORT).show()
                loadGarantias()
                checkAndCreateAlerts(dataFim)
            }
        }
    }
    
    private fun checkAndCreateAlerts(dataFim: java.util.Date) {
        val hoje = java.util.Date()
        if (dataFim.before(hoje)) {
            Toast.makeText(this, "Garantia já expirou!", Toast.LENGTH_SHORT).show()
            return
        }
        
        val diasRestantes = (dataFim.time - hoje.time) / (1000 * 60 * 60 * 24)
        if (diasRestantes <= 30) {
            runBlocking {
                val alerta = pt.softelabs.garantias.Alerta(
                    id = 0,
                    garantiaId = -1,
                    dataExpiracao = dataFim.toString(),
                    mensagem = "Alerta: Garantia expira em $diasRestantes dias"
                )
                pt.softelabs.garantias.GarantiaDatabase.getDatabase(this).alertaDao().insert(pt.softelabs.garantias.AlertaEntity(alerta.id, alerta.garantiaId, alerta.dataExpiracao, alerta.mensagem))
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "garantias_channel",
                "Garantias",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Notificações de expiração de garantias"
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun scheduleAlertNotification(dataFim: java.util.Date) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            createNotificationChannel()
        }

        val trigger = android.os.SystemClock.elapsedRealtime() + (dataFim.time - java.util.Date().time)
        val workRequest = PeriodicWorkRequestBuilder<AlertaWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "alerta_work",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }
}