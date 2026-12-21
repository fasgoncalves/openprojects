package pt.softelabs.medicacao

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.color.DynamicColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Calendar
import androidx.core.view.forEach

class MainActivity : AppCompatActivity() {
    private lateinit var vm: AppViewModel
    private lateinit var tabs: com.google.android.material.tabs.TabLayout
    private lateinit var viewpager: androidx.viewpager2.widget.ViewPager2

    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) NotifWorker.ensureChannel(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        vm = androidx.lifecycle.ViewModelProvider(this)[AppViewModel::class.java]
        vm.gerarTomasParaHoje()

        tabs = findViewById(R.id.tabs)
        viewpager = findViewById(R.id.viewpager)

        val adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 4
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> HojeFragment()
                1 -> MedsFragment()
                else -> when (position) {
                    2 -> HistFragment()
                    else -> DefFragment()
                }
            }
        }
        viewpager.adapter = adapter

        TabLayoutMediator(tabs, viewpager) { tab, pos ->
            tab.text = when (pos) {
                0 -> getString(R.string.tab_hoje)
                1 -> getString(R.string.tab_medicamentos)
                2 -> getString(R.string.tab_historico)
                else -> getString(R.string.tab_definicoes)
            }
        }.attach()

        findViewById<com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton>(R.id.fab_novo)
            .setOnClickListener { showMedDialog(null) }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appbar)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, bars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        requestNotifPermission()
        handleNotificationAction(intent)
    }

    private fun handleNotificationAction(intent: android.content.Intent?) {
        if (intent?.action == null) return
        val acao = intent.getStringExtra("acao") ?: return
        val medId = intent.getLongExtra("medId", -1)
        if (medId == -1L) return
        val med = vm.medsAtivos.value.firstOrNull { it.id == medId } ?: return
        val hora = intent.getStringExtra("hora") ?: return
        val tomas = vm.tomasHoje.value.filter { it.nomeMedicamento == med.nome && it.horaPrevista == hora }
        val t = tomas.firstOrNull() ?: return
        lifecycleScope.launch {
            when (acao) {
                "tomei" -> vm.marcarToma(t, EstadoToma.TOMADA)
                "adiar" -> vm.adiarToma(t)
            }
        }
        intent.action = null
    }

    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        NotifWorker.ensureChannel(this)
    }

    fun applyTema(v: Int) {
        val mode = when (v) {
            0 -> androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
            1 -> androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
            else -> androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun confirmDeleteMed(med: Medicamento) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Apagar medicamento")
            .setMessage("Apagar " + med.nome + "?")
            .setPositiveButton(R.string.apagar) { _, _ ->
                lifecycleScope.launch { vm.deleteMedicamento(med) }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    fun showMedDialog(med: Medicamento?) {
        val view = layoutInflater.inflate(R.layout.dialog_medicamento, null)
        val etNome = view.findViewById<TextInputEditText>(R.id.et_nome)
        val etDose = view.findViewById<TextInputEditText>(R.id.et_dose)
        val etNotas = view.findViewById<TextInputEditText>(R.id.et_notas)
        val llHorarios = view.findViewById<LinearLayout>(R.id.ll_horarios)
        val btnAdd = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_add_horario)
        val llCores = view.findViewById<LinearLayout>(R.id.ll_cores)

        if (med != null) {
            etNome.setText(med.nome)
            etDose.setText(med.dose)
            etNotas.setText(med.notas)
            med.horarios.forEach { addHorarioView(llHorarios, it) }
        } else {
            addHorarioView(llHorarios, Horario())
        }

        val cores = intArrayOf(0xFFE57373.toInt(), 0xFF64B5F6.toInt(), 0xFF81C784.toInt(), 0xFFBA68C8.toInt(), 0xFFFFB74D.toInt(), 0xFF4DB6AC.toInt())
        var selectedCor = med?.cor ?: cores[0]
        cores.forEach { cor ->
            val v = View(this)
            v.layoutParams = LinearLayout.LayoutParams(48, 48)
            (v.layoutParams as LinearLayout.LayoutParams).marginEnd = 16
            v.setBackgroundColor(cor)
            v.setOnClickListener {
                selectedCor = cor
                llCores.forEach { (it as View).alpha = if (it == v) 1f else 0.5f }
            }
            v.alpha = if (cor == selectedCor) 1f else 0.5f
            llCores.addView(v)
        }

        btnAdd.setOnClickListener { addHorarioView(llHorarios, Horario()) }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (med == null) getString(R.string.novo_medicamento) else getString(R.string.editar))
            .setView(view)
            .setPositiveButton(R.string.salvar) { _, _ ->
                val nome = etNome.text.toString().trim()
                if (nome.isEmpty()) {
                    view.findViewById<TextInputLayout>(R.id.til_nome).error = getString(R.string.nome_obrigatorio)
                    return@setPositiveButton
                }
                val horarios = mutableListOf<Horario>()
                for (i in 0 until llHorarios.childCount) {
                    val child = llHorarios.getChildAt(i)
                    val etHora = child.findViewById<TextInputEditText>(R.id.et_hora)
                    val rg = child.findViewById<android.widget.RadioGroup>(R.id.rg_dias)
                    val hora = etHora.text.toString().trim()
                    if (hora.isEmpty() || !hora.matches(Regex("\\d{1,2}:\\d{2}"))) continue
                    val dias = when (rg.checkedRadioButtonId) {
                        R.id.rb_todos -> (1..7).toList()
                        R.id.rb_util -> listOf(1, 2, 3, 4, 5)
                        R.id.rb_fds -> listOf(6, 7)
                        R.id.rb_pers -> {
                            val ll = child.findViewById<LinearLayout>(R.id.ll_dias_pers)
                            val cbs = listOf(
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_seg),
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_ter),
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_qua),
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_qui),
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_sex),
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_sab),
                                child.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_dom)
                            )
                            cbs.mapIndexedNotNull { i, cb -> if (cb.isChecked) i + 1 else null }
                        }
                        else -> emptyList()
                    }
                    if (dias.isNotEmpty()) horarios.add(Horario(nome = nome, hora = hora, dias = dias))
                }
                if (horarios.isEmpty()) {
                    Toast.makeText(this, R.string.pelo_menos_horario, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val novo = (med ?: Medicamento(nome)).copy(
                    nome = nome,
                    dose = etDose.text.toString().trim(),
                    notas = etNotas.text.toString().trim(),
                    cor = selectedCor,
                    horarios = horarios
                )
                lifecycleScope.launch {
                    if (med == null) vm.addMedicamento(novo) else vm.updateMedicamento(novo)
                    vm.gerarTomasParaHoje()
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nome = etNome.text.toString().trim()
                if (nome.isEmpty()) {
                    view.findViewById<TextInputLayout>(R.id.til_nome).error = getString(R.string.nome_obrigatorio)
                    return@setOnClickListener
                }
                dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick()
            }
        }

        dialog.show()
    }

    private fun addHorarioView(parent: LinearLayout, h: Horario) {
        val v = layoutInflater.inflate(R.layout.item_horario, parent, false)
        val etHora = v.findViewById<TextInputEditText>(R.id.et_hora)
        val rg = v.findViewById<android.widget.RadioGroup>(R.id.rg_dias)
        val llPers = v.findViewById<LinearLayout>(R.id.ll_dias_pers)

        etHora.setText(h.hora)
        when {
            h.dias == (1..7).toList() -> rg.check(R.id.rb_todos)
            h.dias == listOf(1, 2, 3, 4, 5) -> rg.check(R.id.rb_util)
            h.dias == listOf(6, 7) -> rg.check(R.id.rb_fds)
            else -> {
                rg.check(R.id.rb_pers)
                llPers.visibility = View.VISIBLE
                val cbs = listOf(
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_seg),
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_ter),
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_qua),
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_qui),
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_sex),
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_sab),
                    v.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cb_dom)
                )
                cbs.forEachIndexed { i, cb -> cb.isChecked = h.dias.contains(i + 1) }
            }
        }

        rg.setOnCheckedChangeListener { _, id ->
            llPers.visibility = if (id == R.id.rb_pers) View.VISIBLE else View.GONE
        }

        v.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_remover).setOnClickListener {
            parent.removeView(v)
        }

        parent.addView(v)
    }
}
