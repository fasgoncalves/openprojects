package pt.softelabs.personal

import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteDiff : androidx.recyclerview.widget.DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(a: Note, b: Note) = a.id == b.id
    override fun areContentsTheSame(a: Note, b: Note) = a == b
}

class NoteAdapter(private val onClick: (Note) -> Unit) :
    ListAdapter<Note, NoteAdapter.Holder>(NoteDiff()) {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val title = v.findViewById<TextView>(R.id.noteTitle)
        val date = v.findViewById<TextView>(R.id.noteDate)
        val preview = v.findViewById<TextView>(R.id.notePreview)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false))

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val n = currentList[pos]
        val fmt = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale("pt", "PT"))
        h.title.text = n.title
        h.date.text = fmt.format(n.createdAt)
        h.preview.text = n.text
        h.itemView.setOnClickListener { onClick(n) }
    }
}

class NotesFragment : Fragment(R.layout.fragment_notes) {
    private val vm: NotesViewModel by activityViewModels()
    private val query = MutableStateFlow("")
    private lateinit var adapter: NoteAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var btnRecord: MaterialButton
    private lateinit var empty: TextView
    private var recorder: VoiceRecorder? = null
    private var player: MediaPlayer? = null

    override fun onViewCreated(view: View, savedInstanceState: android.os.Bundle?) {
        recycler = view.findViewById(R.id.recycler)
        empty = view.findViewById(R.id.empty)
        btnRecord = view.findViewById(R.id.btnRecord)

        adapter = NoteAdapter { openNote(it) }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder,
                t: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, dir: Int) {
                val pos = vh.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    vm.delete(adapter.currentList[pos])
                    Toast.makeText(requireContext(), R.string.note_deleted, Toast.LENGTH_SHORT).show()
                }
            }
        }).attachToRecyclerView(recycler)

        btnRecord.setOnClickListener { toggleRecording() }
        view.findViewById<View>(R.id.fab).setOnClickListener {
            NoteEditDialog.show(this, vm, null)
        }

        view.findViewById<TextInputEditText>(R.id.inputSearch)
            .addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: android.text.Editable?) {
                    query.value = s?.toString()?.trim().orEmpty()
                }
            })

        lifecycleScope.launch {
            kotlinx.coroutines.flow.combine(vm.notes, query) { list, q ->
                if (q.isEmpty()) list
                else list.filter {
                    it.title.contains(q, true) || it.text.contains(q, true)
                }
            }.collect { list ->
                adapter.submitList(list)
                empty.text = getString(
                    if (query.value.isEmpty()) R.string.empty_notes
                    else R.string.no_results_filter
                )
                empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun toggleRecording() {
        val r = recorder
        if (r != null && r.isRecording) {
            val (segs, dur) = r.stop()
            btnRecord.setText(R.string.record)
            recorder = null
            if (segs.isEmpty()) {
                r.file?.delete()
                Toast.makeText(requireContext(), R.string.no_speech, Toast.LENGTH_SHORT).show()
            } else {
                vm.saveRecording(segs, dur, r.file)
            }
        } else {
            recorder = VoiceRecorder(requireContext()).also { it.start() }
            btnRecord.setText(R.string.stop_recording)
        }
    }

    private fun openNote(n: Note) {
        val view = layoutInflater.inflate(R.layout.dialog_detail, null)
        val fmt = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale("pt", "PT"))
        view.findViewById<TextView>(R.id.detailTitle).text = n.title
        view.findViewById<TextView>(R.id.detailDate).text = fmt.format(n.createdAt)
        view.findViewById<TextView>(R.id.detailText).text = n.text
        val btnPlay = view.findViewById<MaterialButton>(R.id.btnPlay)
        if (vm.audioFile(n.id) != null) {
            btnPlay.visibility = View.VISIBLE
            btnPlay.setOnClickListener { play(n.id) }
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.detail)
            .setView(view)
            .setPositiveButton(R.string.edit_note) { _, _ ->
                NoteEditDialog.show(this, vm, n)
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun play(id: Long) {
        val f = vm.audioFile(id) ?: return
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(f.absolutePath)
            setOnCompletionListener {
                release()
                player = null
            }
            prepare()
            start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        player?.release()
        player = null
        if (recorder?.isRecording == true) recorder?.stop()
        recorder = null
    }
}
