package pt.softelabs.gastos

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.color.DynamicColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val vm: DespesaViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return DespesaViewModel(AppDatabase.get(this@MainActivity).despesaDao()) as T
            }
        }
    }

    private val nf = NumberFormat.getNumberInstance(Locale("pt", "PT")).apply {
        minimumFractionDigits = 2; maximumFractionDigits = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fabNova)) { v, insets ->
            val b = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            v.translationY = b.toDouble()
            insets
        }

        val pager = findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewPager)
        pager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 2
            override fun createFragment(position: Int): Fragment =
                if (position == 0) ListaFragment() else ResumoFragment()
        }
        TabLayoutMediator(findViewById(R.id.tabLayout), pager) { tab, pos ->
            tab.text = if (pos == 0) getString(R.string.app_name) else getString(R.string.resumo)
        }.attach()

        findViewById<com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton>(R.id.fabNova)
            .setOnClickListener { mostrarFormulario(null) }

        lifecycleScope.launch { vm.lista.collect { l -> atualizarTotal(l) } }
    }

    private fun atualizarTotal(lista: List<Despesa>) {
        val cal = Calendar.getInstance()
        val prefixo = String.format("%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        val total = lista.filter { it.data.startsWith(prefixo) }.sumOf { it.valor }
        findViewById<android.widget.TextView>(R.id.tvTotalMes).text = "${nf.format(total)} €"
    }

    private fun mostrarFormulario(existente: Despesa?) {
        val v = layoutInflater.inflate(R.layout.dialog_despesa, null)
        val etDesc = v.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescricao)
        val etValor = v.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etValor)
        val etCat = v.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCategoria)
        val etData = v.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etData)

        val cats = listOf("Casa", "Comida", "Transporte", "Saúde", "Lazer", "Outros")
        var catSel = existente?.categoria ?: cats[0]
        var dataSel = existente?.data ?: String.format("%04d-%02d-%02d", Calendar.getInstance().get(Calendar.YEAR), Calendar.getInstance().get(Calendar.MONTH) + 1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH))

        etDesc.setText(existente?.descricao ?: "")
        etValor.setText(existente?.valor?.let { nf.format(it) } ?: "")
        etCat.setText(catSel)
        etData.setText(dataSel)

        etCat.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.categoria)
                .setItems(cats.toTypedArray()) { _, i -> catSel = cats[i]; etCat.setText(catSel) }
                .show()
        }
        etData.setOnClickListener {
            val c = Calendar.getInstance()
            if (existente != null) {
                val p = dataSel.split("-")
                c.set(p[0].toInt(), p[1].toInt() - 1, p[2].toInt())
            }
            val dp = android.app.DatePickerDialog(this, { _, y, m, d ->
                dataSel = String.format("%04d-%02d-%02d", y, m + 1, d)
                etData.setText(dataSel)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dp.show()
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (existente == null) R.string.nova_despesa else R.string.editar_despesa)
            .setView(v)
            .setPositiveButton(R.string.guardar) { _, _ ->
                val desc = etDesc.text.toString().trim()
                val valorTxt = etValor.text.toString().replace(',', '.').trim()
                val valor = valorTxt.toDoubleOrNull()
                if (desc.isEmpty()) {
                    etDesc.error = getString(R.string.erro_descricao); return@setPositiveButton
                }
                if (valor == null || valor <= 0) {
                    etValor.error = getString(R.string.erro_valor); return@setPositiveButton
                }
                val d = Despesa(
                    id = existente?.id ?: 0,
                    descricao = desc,
                    valor = valor,
                    categoria = catSel,
                    data = dataSel
                )
                if (existente == null) vm.insere(d) else vm.atualiza(d)
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}
