package pt.softelabs.medicacao

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class PerguntaRagFragment : Fragment() {
    private val vm: AppViewModel by activityViewModels()
    private val player = AudioPlayer()
    private lateinit var til: TextInputLayout
    private lateinit var et: TextInputEditText
    private lateinit var cardResposta: MaterialCardView
    private lateinit var txtResposta: TextView
    private lateinit var txtVazio: TextView
    private val adapter = RagAdapter { nota, excerto -> tocar(nota, excerto) }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_pergunta_rag, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        til = v.findViewById(R.id.til_pergunta_rag)
        et = v.findViewById(R.id.et_pergunta_rag)
        cardResposta = v.findViewById(R.id.card_resposta)
        txtResposta = v.findViewById(R.id.txt_resposta)
        txtVazio = v.findViewById(R.id.txt_vazio_rag)
        v.findViewById<RecyclerView>(R.id.rv_resultados_rag).adapter = adapter
        v.findViewById<MaterialButton>(R.id.btn_perguntar_rag).setOnClickListener { consultar() }
        et.setOnEditorActionListener { _, _, _ -> consultar(); true }
    }

    private fun consultar() {
        val pergunta = et.text?.toString()?.trim().orEmpty()
        if (pergunta.isEmpty()) {
            til.error = getString(R.string.pergunta_obrigatoria)
            return
        }
        til.error = null
        lifecycleScope.launch {
            val r = vm.responder(pergunta)
            if (!isAdded) return@launch
            adapter.submitList(r.resultados)
            if (r.resultados.isEmpty()) {
                cardResposta.visibility = View.GONE
                txtVazio.visibility = View.VISIBLE
            } else {
                txtVazio.visibility = View.GONE
                cardResposta.visibility = View.VISIBLE
                txtResposta.text = r.texto
            }
        }
    }

    private fun tocar(nota: Nota, excerto: String) {
        val ficheiro = vm.ficheiroDe(nota.id)
        if (ficheiro == null || !ficheiro.exists()) {
            Toast.makeText(requireContext(), R.string.sem_audio, Toast.LENGTH_SHORT).show()
            return
        }
        val m = Regex("^\\[(\\d+):(\\d+)\\]").find(excerto)?.groupValues
        val offset = if (m != null)
            (m[1].toInt() * 60 + m[2].toInt()) * 1000 else 0
        player.tocar(ficheiro, offset)
        Toast.makeText(requireContext(), R.string.a_tocar, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        player.parar()
        super.onDestroyView()
    }
}
