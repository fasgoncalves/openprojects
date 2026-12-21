package pt.softelabs.monitora

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.fragment.app.activityViewModels

class SettingsFragment : Fragment() {

    private val vm: MonitorViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, saved: Bundle?) {
        super.onViewCreated(view, saved)
        val theme = vm.getTheme()
        when (theme) {
            0 -> view.findViewById<RadioButton>(R.id.rb_light).isChecked = true
            1 -> view.findViewById<RadioButton>(R.id.rb_dark).isChecked = true
            else -> view.findViewById<RadioButton>(R.id.rb_system).isChecked = true
        }

        view.findViewById<RadioGroup>(R.id.rg_theme).setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.rb_light -> 0
                R.id.rb_dark -> 1
                else -> 2
            }
            vm.setTheme(mode)
            when (mode) {
                0 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                1 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            }
        }

        val l = vm.limits.value
        view.findViewById<TextInputEditText>(R.id.et_cpu_warn).setText(l.cpuWarn.toString())
        view.findViewById<TextInputEditText>(R.id.et_cpu_crit).setText(l.cpuCrit.toString())
        view.findViewById<TextInputEditText>(R.id.et_ram_warn).setText(l.ramWarn.toString())
        view.findViewById<TextInputEditText>(R.id.et_ram_crit).setText(l.ramCrit.toString())
        view.findViewById<TextInputEditText>(R.id.et_disk_warn).setText(l.diskWarn.toString())
        view.findViewById<TextInputEditText>(R.id.et_disk_crit).setText(l.diskCrit.toString())
        view.findViewById<TextInputEditText>(R.id.et_swap_warn).setText(l.swapWarn.toString())
        view.findViewById<TextInputEditText>(R.id.et_swap_crit).setText(l.swapCrit.toString())

        view.findViewById<MaterialButton>(R.id.btn_save_limits).setOnClickListener {
            val cpuWarn = view.findViewById<TextInputEditText>(R.id.et_cpu_warn).text.toString().toIntOrNull() ?: 80
            val cpuCrit = view.findViewById<TextInputEditText>(R.id.et_cpu_crit).text.toString().toIntOrNull() ?: 95
            val ramWarn = view.findViewById<TextInputEditText>(R.id.et_ram_warn).text.toString().toIntOrNull() ?: 80
            val ramCrit = view.findViewById<TextInputEditText>(R.id.et_ram_crit).text.toString().toIntOrNull() ?: 95
            val diskWarn = view.findViewById<TextInputEditText>(R.id.et_disk_warn).text.toString().toIntOrNull() ?: 80
            val diskCrit = view.findViewById<TextInputEditText>(R.id.et_disk_crit).text.toString().toIntOrNull() ?: 90
            val swapWarn = view.findViewById<TextInputEditText>(R.id.et_swap_warn).text.toString().toIntOrNull() ?: 50
            val swapCrit = view.findViewById<TextInputEditText>(R.id.et_swap_crit).text.toString().toIntOrNull() ?: 80
            vm.saveLimits(AlertLimits(cpuWarn, cpuCrit, ramWarn, ramCrit, diskWarn, diskCrit, swapWarn, swapCrit))
            Toast.makeText(requireContext(), R.string.vp_save, Toast.LENGTH_SHORT).show()
        }
    }
}
