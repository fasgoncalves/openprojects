package pt.softelabs.personal

import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.io.File
import java.util.Locale

data class Segment(val startMs: Long, val endMs: Long, val text: String)

class VoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var speech: SpeechRecognizer? = null
    private val segments = mutableListOf<Segment>()
    private var startAt = 0L
    private var segStart = 0L
    var file: File? = null
        private set

    val isRecording: Boolean get() = recorder != null

    fun start() {
        if (isRecording) return
        val f = File.createTempFile("rec_", ".m4a", context.filesDir)
        file = f
        val r = if (android.os.Build.VERSION.SDK_INT >= 31) MediaRecorder(context)
                else @Suppress("DEPRECATION") MediaRecorder()
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setOutputFile(f.absolutePath)
        r.prepare()
        r.start()
        recorder = r
        startAt = System.currentTimeMillis()
        segStart = 0
        segments.clear()
        startSpeech()
    }

    private fun startSpeech() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return
        val sr = SpeechRecognizer.createSpeechRecognizer(context)
        speech = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle) {
                val text = results.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )?.firstOrNull()
                addSegment(text)
                if (recorder != null) sr.startListening(intent())
            }

            override fun onError(error: Int) {
                if (recorder != null) sr.startListening(intent())
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        sr.startListening(intent())
    }

    private fun intent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-PT")
    }

    private fun addSegment(text: String?) {
        val t = text?.trim().orEmpty()
        if (t.isEmpty()) return
        val now = System.currentTimeMillis() - startAt
        segments += Segment(segStart, now, t)
        segStart = now
    }

    fun stop(): Pair<List<Segment>, Long> {
        val dur = System.currentTimeMillis() - startAt
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        speech?.let {
            runCatching { it.stopListening() }
            runCatching { it.destroy() }
        }
        speech = null
        return segments.toList() to dur
    }

    companion object {
        fun msToClock(ms: Long): String {
            val s = ms / 1000
            return String.format(Locale("pt", "PT"), "%02d:%02d", s / 60, s % 60)
        }
    }
}
