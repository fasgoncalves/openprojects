package pt.softelabs.medicacao

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.color.DynamicColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var vm: AppViewModel
    private lateinit var viewpager: ViewPager2
    private lateinit var fab: ExtendedFloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        vm = androidx.lifecycle.ViewModelProvider(this)[AppViewModel::class.java]

        val tabs = findViewById<TabLayout>(R.id.tabs)
        viewpager = findViewById(R.id.viewpager)
        viewpager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 4
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> GravarFragment()
                1 -> NotasFragment()
                2 -> PerguntaRagFragment()
                else -> DefFragment()
            }
        }

        TabLayoutMediator(tabs, viewpager) { tab, pos ->
            tab.text = when (pos) {
                0 -> getString(R.string.tab_gravar)
                1 -> getString(R.string.tab_notas)
                2 -> getString(R.string.tab_perguntar)
                else -> getString(R.string.tab_definicoes)
            }
        }.attach()

        fab = findViewById(R.id.fab_novo)
        fab.setOnClickListener { showNotaDialog(null) }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appbar)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, bars.top, v.paddingRight, v.paddingBottom)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(fab) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.translationY = -bars.bottom.toFloat()
            insets
        }
    }

    fun applyTema(v: Int) {
        val mode = when (v) {
            0 -> androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
            1 -> androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
            else -> androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun confirmApagar(nota: Nota, adapter: androidx.recyclerview.widget.ListAdapter<*, *>) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirmar_apagar)
            .setMessage(nota.titulo)
            .setPositiveButton(R.string.apagar) { _, _ ->
                lifecycleScope.launch { vm.apagar(nota) }
            }
            .setNegativeButton(R.string.cancelar) { _, _ -> adapter.notifyDataSetChanged() }
            .show()
    }

    fun showNotaDialog(nota: Nota?) {
        val view = layoutInflater.inflate(R.layout.dialog_nota, null)
        val tilTitulo = view.findViewById<TextInputLayout>(R.id.til_titulo)
        val tilTexto = view.findViewById<TextInputLayout>(R.id.til_texto)
        val etTitulo = view.findViewById<TextInputEditText>(R.id.et_titulo)
        val etTexto = view.findViewById<TextInputEditText>(R.id.et_texto)
        if (nota != null) {
            etTitulo.setText(nota.titulo)
            etTexto.setText(nota.texto)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (nota == null) getString(R.string.nova_nota) else getString(R.string.editar))
            .setView(view)
            .setPositiveButton(R.string.salvar, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val titulo = etTitulo.text?.toString()?.trim() ?: ""
                    val texto = etTexto.text?.toString()?.trim() ?: ""
                    var ok = true
                    if (titulo.isEmpty()) {
                        tilTitulo.error = getString(R.string.titulo_obrigatorio)
                        ok = false
                    } else tilTitulo.error = null
                    if (texto.isEmpty()) {
                        tilTexto.error = getString(R.string.texto_obrigatorio)
                        ok = false
                    } else tilTexto.error = null
                    if (!ok) return@setOnClickListener
                    lifecycleScope.launch {
                        vm.guardar(nota, titulo, texto)
                        Toast.makeText(this@MainActivity, R.string.guardado, Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
        }
        dialog.show()
    }
}
