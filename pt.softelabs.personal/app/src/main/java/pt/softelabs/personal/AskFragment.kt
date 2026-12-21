package pt.softelabs.personal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.radiobutton.MaterialRadioButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultDiff : DiffUtil.ItemCallback<SearchResult>() {
    override fun areItemsTheSame(a: SearchResult, b: SearchResult) =
        a.noteId == b.noteId && a.excerpt == b.excerpt
    override fun areContentsTheSame(a: SearchResult, b: SearchResult) = a == b
}

class ResultAdapter(
    private val onClick: (SearchResult) -> Unit,
    private val showScore: () -> Boolean
) : ListAdapter<SearchResult, ResultAdapter.Holder>(ResultDiff()) {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val title = v.findViewById<android.widget.TextView>(R.id.resTitle)
        val score = v.findViewById<android.widget.TextView>(R.id.resScore)
        val date = v.findViewById<android.widget.TextView>(R.id.resDate)
        val excerpt = v.findViewById<android.widget.TextView>(R.id.resExcerpt)
    }

    private val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "PT"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context)
            .inflate(R.layout.item_result, parent, false))

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val r = currentList[pos]
        h.title.text = r.title
        h.date.text = fmt.format(r.date)
        h.excerpt.text = "\"" + r.excerpt + "\""
        h.score.text =
            if (showScore()) String.format(Locale("pt", "PT"), "%.2f", r.score) else ""
        h.itemView.setOnClickListener { onClick(r) }
    }
}

class AskFragment : Fragment(R.layout.fragment_ask) {
    private val vm: NotesViewModel by activityViewModels()
    private lateinit var adapter: ResultAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var empty: View
    private var showScore = false
    private var asked = false

    override fun onViewCreated(view: View, savedInstanceState: android.os.Bundle?) {
        recycler = view.findViewById(R.id.recycler)
        empty = view.findViewById(R.id.empty)
        val layoutQ = view.findViewById<TextInputLayout>(R.id.layoutQuestion)
        val inputQ = view.findViewById<TextInputEditText>(R.id.inputQuestion)
        val hybrid = view.findViewById<MaterialRadioButton>(R.id.modeHybrid)
        val sw = view.findViewById<MaterialSwitch>(R.id.switchScore)

        adapter = ResultAdapter({ r ->
            lifecycleScope.launch {
                vm.note(r.noteId)?.let { NoteEditDialog.show(this@AskFragment, vm, it) }
            }
        }, { showScore })
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        sw.setOnCheckedChangeListener { _, c ->
            showScore = c
            adapter.notifyDataSetChanged()
        }

        fun doAsk() {
            val q = inputQ.text?.toString()?.trim().orEmpty()
            if (q.isEmpty()) {
                layoutQ.error = getString(R.string.err_text)
                return
            }
            layoutQ.error = null
            asked = true
            vm.ask(q, hybrid.isChecked)
        }

        view.findViewById<MaterialButton>(R.id.btnAsk).setOnClickListener { doAsk() }
        inputQ.setOnEditorActionListener { _, _, _ ->
            doAsk()
            true
        }

        lifecycleScope.launch {
            vm.results.collect {
                adapter.submitList(it)
                empty.visibility =
                    if (it.isEmpty() && asked) View.VISIBLE else View.GONE
            }
        }
    }
}
