package pt.softelabs.personal

import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

object NoteEditDialog {
    fun show(fragment: Fragment, vm: NotesViewModel, note: Note?) {
        val view = fragment.layoutInflater.inflate(R.layout.dialog_note, null)
        val layoutTitle = view.findViewById<TextInputLayout>(R.id.layoutTitle)
        val layoutText = view.findViewById<TextInputLayout>(R.id.layoutText)
        val inputTitle = view.findViewById<TextInputEditText>(R.id.inputTitle)
        val inputText = view.findViewById<TextInputEditText>(R.id.inputText)
        if (note != null) {
            inputTitle.setText(note.title)
            inputText.setText(note.text)
        }
        val dialog = MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(if (note == null) R.string.new_note else R.string.edit_note)
            .setView(view)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val title = inputTitle.text?.toString()?.trim().orEmpty()
                    val body = inputText.text?.toString()?.trim().orEmpty()
                    layoutTitle.error =
                        if (title.isEmpty()) fragment.getString(R.string.err_title) else null
                    layoutText.error =
                        if (body.isEmpty()) fragment.getString(R.string.err_text) else null
                    if (title.isNotEmpty() && body.isNotEmpty()) {
                        vm.save(note?.id ?: 0L, title, body)
                        dialog.dismiss()
                    }
                }
        }
        dialog.show()
    }
}
