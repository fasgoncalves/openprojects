package pt.softelabs.personal

import android.media.MediaPlayer
import android.view.View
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

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): Holder =
        Holder(android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false))

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val n = currentList[pos]
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "PT"))
        h.title.text = n.title
        h.date.text = fmt.format(n.createdAt)
        h.preview.text = n.text
        h.itemView.setOnClickListener { onClick(n) }
    }
}

class NotesFragment : Fragment(R.layout.fragment_notes) {
    private val vm: NotesViewModel by activityViewModels()
    private lateinit var adapter: NoteAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var btnRecord: MaterialButton
    private var empty: View? = null
    private var recorder: VoiceRecorder? = null
    private var player: MediaPlayer? = null
    private var detailCard: View? = null
    private var detailTitle: TextView? = null
    private var detailText: TextView? = null
    private var detailEmpty: View? = null
    private var btnPlay: MaterialButton? = null
    private var btnEdit: MaterialButton? = null
    private var selected: Note? = null

    override fun onViewCreated(view: View, savedInstanceState: android.os.Bundle?) {
        recycler = view.findViewById(R.id.recycler)
        empty = view.findViewById(R.id.empty)
        btnRecord = view.findViewById(R.id.btnRecord)
        detailCard = view.findViewById(R.id.detailCard)
        detailTitle = view.findViewById(R.id.detailTitle)
        detailText = view.findViewById(R.id.detailText)
        detailEmpty = view.findViewById(R.id.detailEmpty)
        btnPlay = view.findViewById(R.id.btnPlay)
        btnEdit = view.findViewById(R.id.btnEdit)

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
        btnPlay?.setOnClickListener { selected?.let { n -> play(n.id) } }
        btnEdit?.setOnClickListener {
            selected?.let { NoteEditDialog.show(this, vm, it) }
        }
        view.findViewById<View>(R.id.fab).setOnClickListener {
            NoteEditDialog.show(this, vm, null)
        }

        lifecycleScope.launch {
            vm.notes.collect { list ->
                adapter.submitList(list)
                empty?.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                val sel = selected
                if (sel != null) list.firstOrNull { it.id == sel.id }
                    ?.let { selected = it; bindDetail(it) }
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
        if (detailCard != null) {
            selected = n
            bindDetail(n)
        } else {
            val b = MaterialAlertDialogBuilder(requireContext())
                .setTitle(n.title)
                .setPositiveButton(R.string.edit_note) { _, _ ->
                    NoteEditDialog.show(this, vm, n)
                }
                .setNegativeButton(R.string.cancel, null)
            if (vm.audioFile(n.id) != null) {
                b.setNeutralButton(R.string.play_audio) { _, _ -> play(n.id) }
            }
            b.show()
        }
    }

    private fun bindDetail(n: Note) {
        detailTitle?.text = n.title
        detailText?.text = n.text
        detailText?.visibility = View.VISIBLE
        detailEmpty?.visibility = View.GONE
        btnPlay?.visibility =
            if (vm.audioFile(n.id) != null) View.VISIBLE else View.GONE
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
