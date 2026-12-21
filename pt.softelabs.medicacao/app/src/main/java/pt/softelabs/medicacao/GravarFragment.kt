package pt.softelabs.medicacao

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GravarFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()
    private var recorder: AudioRecorder? = null
    private var tempFile: File? = null
    private lateinit var btnGravar: MaterialButton
    private lateinit var txtAoVivo: TextView
    private lateinit var txtTempo: TextView
    private lateinit var card: MaterialCardView

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) iniciar() else Toast.makeText(requireContext(),
            R.string.perm_audio, Toast.LENGTH_LONG).show()
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_gravar, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        btnGravar = v.findViewById(R.id.btn_gravar)
        txtAoVivo = v.findViewById(R.id.txt_aovivo)
        txtTempo = v.findViewById(R.id.txt_tempo)
        card = v.findViewById(R.id.card_aovivo)
        btnGravar.setOnClickListener {
            if (recorder?.aGravar == true) parar() else pedirPermissao()
        }
    }

    private fun pedirPermissao() {
        val p = Manifest.permission.RECORD_AUDIO
        if (ContextCompat.checkSelfPermission(requireContext(), p) ==
            PackageManager.PERMISSION_GRANTED) iniciar()
        else permLauncher.launch(p)
    }

    private fun iniciar() {
        tempFile = File(requireContext().cacheDir, "grav_temp.m4a")
        recorder = AudioRecorder(requireContext(), tempFile!!).also {
            it.aoVivo = { t ->
                if (isAdded) requireActivity().runOnUiThread { txtAoVivo.text = t }
            }
            it.iniciar()
        }
        btnGravar.text = getString(R.string.parar)
        btnGravar.setIconResource(android.R.drawable.ic_media_pause)
        card.visibility = View.VISIBLE
        txtAoVivo.text = ""
        lifecycleScope.launch {
            while (recorder?.aGravar == true) {
                txtTempo.text = mmss(recorder?.decorridoMs() ?: 0)
                delay(500)
            }
        }
    }

    private fun parar() {
        val rec = recorder ?: return
        val durMs = rec.parar()
        val segs = rec.segmentos.toList()
        recorder = null
        btnGravar.text = getString(R.string.gravar)
        btnGravar.setIconResource(android.R.drawable.ic_btn_speak_now)
        if (segs.isEmpty()) {
            card.visibility = View.GONE
            Toast.makeText(requireContext(), R.string.sem_transcricao, Toast.LENGTH_LONG).show()
            return
        }
        val texto = segs.joinToString("\n") { "${mmss(it.inicioMs)} ${it.texto}" }
        val titulo = autoTitulo(segs)
        val tags = autoTags(texto)
        val f = tempFile
        lifecycleScope.launch {
            vm.guardarGravacao(titulo, "Tags: $tags\n$texto", durMs / 1000, f)
            if (isAdded) {
                Toast.makeText(requireContext(), R.string.gravacao_guardada, Toast.LENGTH_SHORT).show()
                card.visibility = View.GONE
                txtTempo.text = ""
            }
        }
    }

    private fun autoTitulo(segs: List<Segmento>): String {
        val palavras = segs.first().texto.split(Regex("\\s+")).take(6)
            .joinToString(" ") { it.trim(' ', '.', ',', ';', ':') }
        val data = SimpleDateFormat("dd/MM", Locale("pt", "PT")).format(Date())
        return if (palavras.isBlank()) "Nota de voz $data" else "$palavras ($data)"
    }

    private fun autoTags(texto: String): String {
        val stop = setOf("sobre", "com", "para", "que", "uma", "não", "mais", "isso", "aqui")
        return Embedding.tokens(texto).filter { it.length > 3 && it !in stop }
            .groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }.take(3)
            .joinToString(", ") { it.key }
    }

    override fun onDestroyView() {
        recorder?.parar()
        recorder = null
        super.onDestroyView()
    }
}
